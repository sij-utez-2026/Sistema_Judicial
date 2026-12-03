# PR: Conectar Copias Certificadas a MySQL real (JDBC) y sesión del núcleo

> **Nota (01/12/2026):** este PR ya se integró. Desde entonces Copias es una **sección de Oficialía de Partes**: ya no existen los roles `COPIAS_*` (se usan `OFICIALIA_ADMIN` y `OFICIALIA_PERSONAL`) y `FiltroNucleo` ya deja entrar a `/copias/**` a los roles de Oficialía. Lo vigente está en `copias-certificadas.md`.

**Rama origen:** `equipo-5-copias-jdbc` → **Rama destino:** `equipo-5`
**Módulo:** Copias Certificadas (Equipo 5)

---

## 1. Resumen

Conecta el módulo de **Copias Certificadas** a la base de datos compartida MySQL (`sistema_judicial`) usando JDBC con `PreparedStatement` y el pool del núcleo (`ConexionBD`), integrando la sesión real (`usuarioSesion`) y retirando los componentes de administración, historial, colores dinámicos y registros de correo/entrega que el equipo decidió eliminar.

Cambios principales:
- **Traductor de estados** (`TraductorEstadoSolicitud`): convierte en ambos sentidos entre `EstadoSolicitud` (Java) y `solicitud_copia_Cop.estado_solicitud` (MySQL) apoyándose en `expediente_Ofc.clasificacion`.
- **DAOs JDBC** en `mx.edu.utez.sij.copias.dao`:
  - `SolicitudCopiaDaoJdbc`: inserción con INE en `MEDIUMBLOB`, búsqueda paginada (`buscar(texto, estado, pagina, tamano)`), `totalesPorEstado()` en un solo `GROUP BY`, bandejas de validación/entregas, lectura de INE bajo demanda (`findIneById`), cambio de estado y entrega atómica (`id_usuario_entrega`, `fecha_entrega`, `estado_solicitud = 'ENTREGADA'`).
  - `RevisionSolicitudDaoJdbc`: aprobar y rechazar ejecutan `UPDATE solicitud_copia_Cop` + `INSERT INTO revision_solicitud_Cop` dentro de la **misma transacción** (`setAutoCommit(false)`).
  - `TarifaDaoJdbc`: consulta de tarifa vigente (`vigente_desde <= hoy`) y registro de nuevas tarifas.
  - Se conservan los `*DaoMemoria` exclusivamente para pruebas unitarias (sin tocar la base compartida).
- **Expedientes reales en solo lectura** (`ExpedienteApiJdbc`): lee `expediente_Ofc`, `demanda_Ofc`, `materia_Ofc`, `oficialia_Ofc`, `juzgado_Ofc` y `persona_Ofc` (partes y RFC para `partesQueCoinciden`). No escribe en ninguna tabla `*_Ofc`.
- **INE en `MEDIUMBLOB`** (`ArchivoIne`): valida PDF/JPG/PNG hasta 5 MB por extensión y firma binaria (`%PDF`, `\x89PNG`, `FF D8`); sirve y descarga la INE con nombre `INE-<folio>.<ext>`. Solo aplica a solicitudes privadas y nunca aparece en el comprobante.
- **Sesión del núcleo y restricción `user_Ofc`**:
  - `SesionCopias.delNucleo` lee `usuarioSesion` (`nucleo.acceso.UsuarioSesion`) y resuelve el rol con `RolesCopias.rolEnCopias`.
  - Si la cuenta en sesión pertenece a una tabla distinta de `user_Ofc` (FK requerida por las tablas `_Cop`), se niega con **403** y un mensaje claro.
  - Tanto `COPIAS_PERSONAL`/`OFICIALIA_PERSONAL` como `COPIAS_ADMIN`/`OFICIALIA_ADMIN` (y `SISTEMA_ADMIN` si vive en `user_Ofc`) pueden operar el módulo al retirarse las pantallas de administración.
  - El **Modo de prueba** (`ModoPruebaServlet`, selector en `menu.jsp`) queda oculto y deshabilitado cuando existe `usuarioSesion`.
- **Cableado y documentación**: `Copias.java` usa los DAOs JDBC y `ExpedienteApiJdbc`; se retiraron `ArranqueCopias` y `DatosInicialesCopias` para no sembrar datos en la BD compartida. Se actualizaron `bd/50_copias.sql` (DDL real de `SHOW CREATE TABLE`, marcado como ya aplicado), `docs/modulos/copias-diccionario-datos.md` y la §10 de `docs/modulos/copias-certificadas.md`.
- **Pagos sin tocar**: no se creó ni modificó `pago_Cop`; el botón "Ir al pago (pendiente)" en `solicitudes/detalle.jsp` sigue deshabilitado con su `TODO pagos` para el PR de Sergio.

---

## 2. Tablas usadas

### Escritura y lectura (propias de Copias)
| Tabla | Operaciones | Notas |
| :---- | :---- | :---- |
| `solicitud_copia_Cop` | `SELECT`, `INSERT`, `UPDATE` | Incluye `solicitante_ine` (`MEDIUMBLOB`) y columnas de entrega (`id_usuario_entrega`, `fecha_entrega`). `CHECK` exige `id_usuario_entrega` y `fecha_entrega` no nulos cuando `estado_solicitud = 'ENTREGADA'`. |
| `revision_solicitud_Cop` | `SELECT`, `INSERT` | Solo solicitudes privadas. `INSERT` + `UPDATE` de `solicitud_copia_Cop` en una sola transacción. `CHECK` exige `motivo_rechazo` cuando `resultado = 'RECHAZADA'`. |
| `tarifa_Cop` | `SELECT`, `INSERT` | Tarifa vigente: la de `vigente_desde <= hoy` más reciente (`ORDER BY vigente_desde DESC, id_tarifa DESC LIMIT 1`). Ya contiene tarifa inicial `$320.00` desde `2026-01-01`. |

### Solo lectura (Oficialía de Partes — sin escrituras)
Relación verificada directamente con `SHOW CREATE TABLE` en `sistema_judicial`:
```sql
FROM expediente_Ofc e
JOIN demanda_Ofc d       ON d.folio = e.folio
JOIN materia_Ofc m       ON m.id_materia = d.id_materia
JOIN oficialia_Ofc o     ON o.id_oficialia = d.id_oficialia
JOIN juzgado_Ofc j       ON j.id_juzgado = o.id_juzgado
LEFT JOIN persona_Ofc dte ON dte.id_persona = d.id_demandante
LEFT JOIN persona_Ofc ddo ON ddo.id_persona = d.id_demandado
```
- `expediente_Ofc.clasificacion` (`PUBLICO`/`PRIVADO`) determina si el expediente es público o privado.
- `user_Ofc` se lee en `LEFT JOIN` para mostrar nombres de captura, revisión y entrega, y es el destino de las FK de usuario.
- Nota del esquema real: en la BD compartida `materia_Ofc`, `oficialia_Ofc` y `juzgado_Ofc` usan llaves `INT` (`id_materia`, `id_oficialia`, `id_juzgado`), no `clave_* VARCHAR(10)`.

---

## 3. Traductor de estados (`TraductorEstadoSolicitud`)

| `EstadoSolicitud` (Java) | `solicitud_copia_Cop.estado_solicitud` (BD) | `expediente_Ofc.clasificacion` |
| :---- | :---- | :---- |
| `EN_ESPERA_VALIDACION` | `EN_REVISION` | `PRIVADO` |
| `APROBADO` | `APROBADA` | `PRIVADO` (con fila en `revision_solicitud_Cop`) |
| `LISTO_PARA_PAGO` | `APROBADA` | `PUBLICO` (sin fila en `revision_solicitud_Cop`) |
| `CANCELADO` | `RECHAZADA` | `PRIVADO` |
| `PAGADO_EN_PREPARACION` | `PAGADA` | `PUBLICO` o `PRIVADO` |
| `LISTO_PARA_RECOGER` | `LISTA_PARA_RECOGER` | `PUBLICO` o `PRIVADO` |
| `ENTREGADO` | `ENTREGADA` | `PUBLICO` o `PRIVADO` |

`REGISTRADA` nunca se escribe al crear solicitudes.

---

## 4. Lo eliminado y por qué

Por decisión del equipo (la administración la gestiona otra persona y se simplificó el esquema real de BD):
- **Administración de personal y colores:** `controller/admin/*`, `PersonalCopiasService`, `ColoresCopiasService`, `ColorArea`, `ColorAreaDao*`, `PersonalForm`, `ColoresForm`, `jsp/copias/admin/*`, `AdminCopiasServiceTest`, CSS/JS del selector de colores y `<style>` dinámico de `estilos.tag`. La paleta institucional queda fija en `recursos/copias/css/copias.css` (Bosque `#35483B`, Tierra `#76513D`, Bugambilia `#651747`, Dorado `#B49A5A`, Piedra `#B8B0A1`, Caña `#D8C39A`).
- **Historial de cambios de estado:** `HistorialSolicitud`, `HistorialSolicitudDao*`, `HistorialService` y la línea de tiempo en `solicitudes/detalle.jsp` (ahora muestra estado actual, revisión y entrega).
- **Registro de correos en BD:** `CorreoEnviado`, `CorreoEnviadoDao*` y la tarjeta de correos en `solicitudes/detalle.jsp`. Los avisos por correo se siguen enviando mediante `CorreoCopiasService`, ahora con el correo del núcleo (`CorreoNucleo`), sin guardarse en BD. `CorreoTemporal` se eliminó.
- **Entrega como entidad aparte:** `Entrega`, `EntregaDao*` (ahora la entrega vive en `solicitud_copia_Cop.id_usuario_entrega` y `fecha_entrega`).
- **Almacenamiento temporal de archivos:** `ArchivoServiceTemporal` (reemplazado por `ArchivoIne` + `solicitud_copia_Cop.solicitante_ine`).
- **Sembrado al arranque:** `ArranqueCopias` y `DatosInicialesCopias` (para nunca escribir datos ficticios en la BD compartida al iniciar Tomcat).

---

## 5. Cómo probar

### Pruebas unitarias (sin conectarse a MySQL)
```bash
./mvnw verify
```
Ejecuta 47 pruebas (31 de Copias + 16 de núcleo/peritajes), incluyendo:
- `TraductorEstadoSolicitudTest`: traducción en ambos sentidos, distinción `PUBLICO`/`PRIVADO` en `APROBADA` y no uso de `REGISTRADA`.
- `ArchivoIneTest`: detección por primeros bytes (`%PDF`, `\x89PNG`, `FF D8`), nombre `INE-<folio>.<ext>`, rechazo de firmas falsas y archivos > 5 MB.
- `SolicitudCopiaServiceTest` y `FlujoCopiasTest`: pública directo a pago, privada exige INE, aprobación/rechazo con motivo obligatorio, no entregar sin pagar, folio inhabilitado tras entregar.
- `SesionCopiasTest`: lectura de `usuarioSesion`, negación con 403 y mensaje claro para cuentas fuera de `user_Ofc`, ocultamiento/bloqueo del Modo de prueba con sesión real y acceso para `COPIAS_PERSONAL`/`OFICIALIA_PERSONAL` y `COPIAS_ADMIN`/`OFICIALIA_ADMIN`.

### Pruebas en Tomcat 11 (con `src/main/resources/bd.properties`)
1. Configurar `src/main/resources/bd.properties` (ignorado por Git) apuntando a `sistema_judicial`.
2. Desplegar `sij:war exploded` en Tomcat 11 con contexto `/sij`.
3. Iniciar sesión en `/sij/login` con un usuario activo de `user_Ofc` autorizado y abrir `/sij/copias`.
4. Verificar que el menú no muestra opciones de administración ni "Modo de prueba".
5. Probar búsqueda de expediente real en `/sij/copias/solicitudes/nueva`, listado paginado en `/sij/copias/solicitudes`, validación e INE en `/sij/copias/validacion` y entregas en `/sij/copias/entregas`.
6. Verificar que iniciar sesión con un usuario de otra tabla (`user_Per`, `user_Aud`, `user_Seg`) y entrar a `/sij/copias` devuelve `403`.

### Verificación de conflictos en Git
- `git merge-tree --write-tree origin/equipo-3 HEAD`: **sin conflictos** (código de salida `0`).
- `git merge-tree --write-tree origin/develop HEAD`: **sin conflictos** (código de salida `0`).

---

## 6. Cambios externos necesarios (fuera de las carpetas del Equipo 5)

No se tocó ningún archivo del núcleo ni de otros equipos; se requieren estas acciones en issues/PRs aparte:

1. **`FiltroNucleo` / `UsuarioSesion` (Integradores):** `UsuarioSesion.puedeEntrar(ModuloSistema.COPIAS)` actualmente solo deja entrar a `/copias/**` a roles con prefijo `COPIAS_` y a `SISTEMA_ADMIN`. Los usuarios con roles `OFICIALIA_ADMIN` o `OFICIALIA_PERSONAL` de Oficialía recibirán `403` antes de llegar a los servlets de Copias hasta que `UsuarioSesion` permita esos roles en `COPIAS`.
2. **Cuentas en `user_Ofc` (Encargado de BD / Equipo 1):** los roles `OFICIALIA_ADMIN` y `OFICIALIA_PERSONAL` ya existen en la tabla `Rol` de la base nueva; falta dar de alta cuentas de Oficialía con esos roles y expedientes de prueba para probar Copias de punta a punta.
3. **`ENUM demanda_Ofc.tipo` sin acento (Equipo 1 / Encargado de BD):** En la BD real la columna es `ENUM('PUBLICA','PRIVADA')` (sin acento), mientras que el script/documentación 3.1 menciona `'Pública','Privada'`. Copias determina público/privado mediante `expediente_Ofc.clasificacion` (`ENUM('PUBLICO','PRIVADO')`), pero conviene alinear el script de Oficialía.
4. **Datos de prueba en `expediente_Ofc` y `persona_Ofc.rfc` (Equipo 1 / Encargado de BD):** Actualmente `expediente_Ofc` tiene `0` registros (hay 6 demandas en `demanda_Ofc` aún sin expediente generado) y los registros actuales en `persona_Ofc` tienen `rfc = NULL`. Para pruebas integrales en Tomcat con la BD compartida se necesitarán expedientes en `expediente_Ofc` (público y privado) y RFC en `persona_Ofc`.
5. **Pagos (`pago_Cop`):** Lo integrará Sergio en su PR aparte (conectando el botón "Ir al pago" en `solicitudes/detalle.jsp`).
