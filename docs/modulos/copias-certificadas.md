# Copias Certificadas (sección de Oficialía de Partes) — SGCC

| Dato | Valor |
| :---- | :---- |
| Equipo | **Equipo 5** · rama `equipo-5` |
| Lugar en el sistema | **Sección de Oficialía de Partes, no es un módulo.** Sus pantallas usan el menú de Oficialía (`<t:layout modulo="oficialia" seccion="copias-...">`) y `FiltroNucleo` trata `/copias/**` como ruta de Oficialía |
| Prefijo | Paquete `mx.edu.utez.sij.copias` · URLs `/copias/...` · vistas `src/main/webapp/WEB-INF/jsp/copias/` · tablas con sufijo `_Cop` · roles de Oficialía (`OFICIALIA_ADMIN`, `OFICIALIA_PERSONAL`) |
| Fuente | DFR SGCC v1.0 (23/10/2026) + decisiones del equipo (06/11/2026) |
| Líder | Sánchez Muñoz Emilio |
| Integrantes (DFR) | Corona Hernández Sergio Ethan · Martínez Reyes Rodrigo · Ramírez Jirón Erisbel Sarahí · Soto Valladares Andrés Manuel |
| Cliente | Narváez Figueroa José Christian |

> Sigue las reglas de `docs/ARQUITECTURA.md` y los contratos de `docs/CONTRATOS.md`.
> Tablas y columnas: **`docs/modulos/copias-diccionario-datos.md`**.

---

## 1. Propósito

Digitaliza la captura, validación, cobro y entrega de copias certificadas de demandas.

**Decisiones del equipo (06/11/2026):**

- **No hay portal ciudadano.** El solicitante no usa el sistema: le da sus datos al **trabajador de Copias**, que los captura, valida, cobra y entrega.
- **Quién entra:** el personal de Oficialía de Partes (`OFICIALIA_ADMIN`, `OFICIALIA_PERSONAL`) y, **solo para consultar**, el administrador general. Copias es una sección de Oficialía y **no tiene roles propios**: `COPIAS_PERSONAL` y `COPIAS_JUEZ` ya no existen. Todos usan las mismas pantallas.
- **La administración no es de Copias:** dar de alta usuarios y configurar el sistema lo hace el administrador general. Copias usa los mismos colores que todo el sistema (los de Apariencia del sistema).
- **Siempre se registra quién solicitó**, sea el expediente público o privado.
- **Demanda pública:** se capturan los datos del solicitante y pasa directo al pago.
- **Demanda privada:** se capturan los datos y la INE; el trabajador valida que el solicitante sea parte del expediente y aprueba o rechaza. Solo con visto bueno se puede pagar (RN-01).
- **Comprobante:** se envía por correo al solicitante y también se puede imprimir. Lleva solo datos esenciales, **nunca la INE**.
- **Entrega:** si la copia está disponible, se imprime y se entrega al momento ("Entregado"). Si no, queda pendiente; cuando esté lista se le avisa por correo y se entrega cuando llegue.
- El **pago es simulado** y la copia se entrega **solo de forma física** (RN-04).
- Los trabajadores atienden solicitudes de **cualquier juzgado** (pendiente 18, por ahora abierto).

---

## 2. Requerimientos y quién los implementa

| RF | Requerimiento | Implementación |
| :---- | :---- | :---- |
| 1.1 – 1.3 | Iniciar sesión, cerrar sesión, recuperar contraseña | **Núcleo** (login común) |
| 2.1 | Solicitud de copia de demanda pública | Copias: el trabajador captura (`/copias/solicitudes/nueva`) |
| 2.2 | Solicitud de copia de demanda privada | Copias: el trabajador captura con la INE |
| 2.3 | Consultar estado de la solicitud | Copias: registro y detalle (`/copias/solicitudes`) |
| 3.1 | Validar solicitud privada (visto bueno) | Copias: bandeja de validación (`/copias/validacion`) |
| 4.1 | Efectuar pago | Copias, pago **simulado**; comprobante imprimible y por correo (`PagoService`, autor original Sergio) |
| 5.1 | Registrar entrega | Copias (`/copias/entregas`), con aviso por correo si la copia no está lista |
| 6.1 | Gestión de usuarios y roles | **Fuera de Copias:** la administración general da de alta las cuentas en `user_Ofc` con su rol |

---

## 3. Usuarios y roles

| Usuario | Cómo entra | Puede |
| :---- | :---- | :---- |
| Solicitante (ciudadano, parte, abogado) | **No entra al sistema** | Da sus datos en ventanilla y recibe el comprobante y el aviso por correo |
| `OFICIALIA_PERSONAL` (personal de Oficialía de Partes) | Login, desde el grupo "Copias certificadas" del menú de Oficialía | Capturar solicitudes, validar privadas (ve la INE), registrar el pago, imprimir o enviar el comprobante, avisar y registrar la entrega. Entra como **Trabajador** |
| `OFICIALIA_ADMIN` (administrador de Oficialía) | Login, desde el grupo "Copias certificadas" del menú de Oficialía | Lo mismo; entra como **Administrador** (solo cambia el texto del rol) |
| `SISTEMA_ADMIN` (administrador general) | Login, si su cuenta está en `user_Ofc` | **Solo consulta** (perfil `CONSULTA`): ve solicitudes, validaciones, entregas y comprobantes. No captura, valida, cobra, avisa ni entrega, y no ve la INE (`AccesoTemporal.exigirOperacion` responde 403) |

**Copias funciona como una sección más de Oficialía de Partes** (sección 14). La equivalencia de roles está en un solo lugar: `RolesCopias.rolEnCopias(...)`.

**Todos usan las mismas pantallas.** Copias ya no tiene pantallas de administración (trabajadores y colores se retiraron por decisión del equipo).

**Cuentas de `user_Ofc`:** cada acción guarda el id del usuario en sesión (`id_usuario_solicitante`, `id_usuario_revisor`, `id_usuario_entrega`), que son llaves foráneas a `user_Ofc`. Por eso Copias solo acepta cuentas de esa tabla; las de otras tablas reciben 403 con un mensaje claro.

**Modo de prueba (solo pruebas):** si no hay sesión del núcleo, `SesionCopias` usa usuarios simulados (`UsuarioServiceTemporal`). Con el login obligatorio del núcleo no se ve en la aplicación; lo usan las pruebas unitarias.

---

## 4. Modelo de datos

Detalle de cada columna en `docs/modulos/copias-diccionario-datos.md`.

Tablas en la base compartida `sistema_judicial` (script `docs/sistema-judicial-desde-cero.sql`, versión 6):

```mermaid
erDiagram
    tarifa_Cop ||--o{ solicitud_copia_Cop : "precio congelado"
    expediente_Ofc ||--o{ solicitud_copia_Cop : "se pide copia"
    user_Ofc ||--o{ solicitud_copia_Cop : "captura / entrega"
    solicitud_copia_Cop ||--o{ revision_solicitud_Cop : "visto bueno (privadas)"
    solicitud_copia_Cop ||--o{ pago_Cop : "se paga"

    solicitud_copia_Cop {
        int id_solicitud PK
        varchar folio_solicitud UK "CC-AAAA-XXXXXX"
        varchar num_expediente FK
        int id_usuario_solicitante FK "trabajador que capturó"
        datetime fecha_solicitud
        enum estado_solicitud
        varchar solicitante_nombre
        varchar solicitante_rfc
        varchar solicitante_correo
        mediumblob solicitante_ine "solo privadas"
        int id_tarifa FK
        decimal costo "congelado"
        int id_usuario_entrega FK
        datetime fecha_entrega
    }
    revision_solicitud_Cop {
        int id_revision PK
        int id_solicitud FK
        int id_usuario_revisor FK
        enum resultado "APROBADA | RECHAZADA"
        text motivo_rechazo
    }
    pago_Cop {
        int id_pago PK
        varchar folio_pago UK
        int id_solicitud FK
        decimal monto
        enum estado_pago "CONFIRMADO | FALLIDO"
    }
    tarifa_Cop {
        int id_tarifa PK
        decimal monto
        date vigente_desde
    }
```

Notas:
- **No se guardan copias del expediente:** número, tipo (`expediente_Ofc.clasificacion`), juzgado, materia y partes se leen de las tablas de Oficialía (`ExpedienteApiJdbc`, solo lectura). Las partes y los documentos **no se guardan**.
- El **tipo** no lo elige nadie: lo dice Oficialía con `expediente_Ofc.clasificacion` (`PUBLICO` / `PRIVADO`).
- Los usuarios son cuentas de `user_Ofc`: Copias no tiene tabla de usuarios.
- Ya **no existen** tablas de entrega, historial, correos ni colores: la entrega son dos columnas de la solicitud.

---

## 5. Estados de la solicitud

```mermaid
stateDiagram-v2
    [*] --> LISTO_PARA_PAGO: 2.1 pública
    [*] --> EN_ESPERA_VALIDACION: 2.2 privada
    EN_ESPERA_VALIDACION --> APROBADO: 3.1 visto bueno
    EN_ESPERA_VALIDACION --> CANCELADO: 3.1 rechazo (con motivo)
    LISTO_PARA_PAGO --> PAGADO_EN_PREPARACION: 4.1 pago simulado
    APROBADO --> PAGADO_EN_PREPARACION: 4.1 pago simulado
    PAGADO_EN_PREPARACION --> ENTREGADO: 5.1 copia disponible (se imprime y entrega)
    PAGADO_EN_PREPARACION --> LISTO_PARA_RECOGER: aviso por correo
    LISTO_PARA_RECOGER --> ENTREGADO: 5.1
    ENTREGADO --> [*]
    CANCELADO --> [*]
```

| Valor | Texto en pantalla (DFR 2.3) | Se puede pagar | Pendiente de entrega |
| :---- | :---- | :---- | :---- |
| `EN_ESPERA_VALIDACION` | En espera de validación | No | No |
| `APROBADO` | Aprobado | Sí | No |
| `LISTO_PARA_PAGO` | Listo para pago | Sí | No |
| `CANCELADO` | Cancelado | Nunca | No |
| `PAGADO_EN_PREPARACION` | Pagado y en preparación | Ya pagada | Sí |
| `LISTO_PARA_RECOGER` | Lista para recoger [Propuesta] | Ya pagada | Sí |
| `ENTREGADO` | Entregado | Folio inhabilitado | No |

---

## 6. Reglas de negocio en el código

### 6.1 Captura (2.1 y 2.2) — `SolicitudCopiaService`
1. El trabajador busca el expediente con `expedienteApi.buscar(numeroExpediente)`. Si no existe: "El expediente no fue encontrado".
2. Captura los datos del solicitante, **los mismos en público y privado**:
   - nombre completo*, RFC* (12 o 13 caracteres) y correo* (para el comprobante y el aviso);
   - el juzgado y la materia salen del expediente.
3. **Privado:** además la INE* (PDF, JPG o PNG hasta 5 MB), que se guarda en `solicitud_copia_Cop.solicitante_ine`. Si falta: "El expediente es privado: adjunte la identificación oficial (INE) del solicitante". Queda `EN_ESPERA_VALIDACION`.
4. **Público:** no pide INE. Queda `LISTO_PARA_PAGO` y se abre el pago.
5. En los dos casos: folio `CC-AAAA-XXXXXX` aleatorio y costo congelado con la tarifa vigente.

### 6.2 Registro y consulta (2.3)
- `/copias/solicitudes` muestra todas las solicitudes con su estado, con búsqueda por folio, expediente o nombre y filtro por estado. 10 por página (10, 25 o 50).
- El detalle muestra los datos, el estado actual, el siguiente paso según el estado, la revisión (si es privada) y la entrega.

### 6.3 Visto bueno (3.1) — `ValidacionService`
- **Bandeja:** privadas `EN_ESPERA_VALIDACION`, las más antiguas primero.
- **Apoyo para validar:** junto a los datos y la INE se muestran las partes del expediente; se marca la parte cuyo RFC coincide con el del solicitante.
- **Aprobar** → `APROBADO` (se habilita el pago). **Rechazar** → `CANCELADO` con **motivo obligatorio** (máx. 500) [Propuesta]; bloquea el pago para siempre.

### 6.4 Pago simulado (4.1) — `PagoService`

> Parte de pagos de Sergio (rama `equipo-5-feat-pago-stripe`), integrada y adaptada a la base real: se guarda en `pago_Cop` con `PagoDaoJdbc`, cambia el estado con `SolicitudCopiaDao.actualizarEstado(id, PAGADO_EN_PREPARACION)` (en la base queda `PAGADA`) y manda el comprobante en HTML con `CorreoCopiasService`, escapando los datos con `CorreoCopiasService.html(...)`. **Pago simulado** y **sin portal ciudadano**: lo registra el trabajador en sesión. La pantalla es una confirmación de cobro en ventanilla: muestra el resumen (concepto, expediente, solicitante, total) y el botón "Confirmar pago". No se capturan datos de tarjeta y en pantalla no aparecen textos de prueba.

1. Solo `LISTO_PARA_PAGO` o `APROBADO`. Si está en espera: "Debe esperar la aprobación antes de pagar". Si está cancelada: "La solicitud fue cancelada y no se puede pagar".
2. Resumen del cobro (concepto, expediente, solicitante, correo para el comprobante y total) y botón "Confirmar pago".
3. Al confirmar se crea un registro en `pago_Cop` (`estado_pago = 'CONFIRMADO'`, `monto` = `costo` de la solicitud, `folio_pago` del comprobante), el estado pasa a `PAGADO_EN_PREPARACION` y **el comprobante se envía por correo**. Si el correo falla, el pago queda registrado igual y se avisa para reenviarlo.
4. **Sin pagos dobles:** antes de registrar, revisar que la solicitud no tenga ya un pago `CONFIRMADO`.

### 6.5 Comprobante — `PagoService`
- Se imprime (al imprimir solo sale el comprobante) y se puede **reenviar por correo**.
- **Datos esenciales:** folio del comprobante y de la solicitud, expediente, juzgado, materia, nombre, RFC y correo del solicitante, fecha, importe, estado e indicaciones para la entrega física.
- **Nunca** la INE, las partes ni los documentos del expediente.

### 6.6 Entrega (5.1) — `EntregaService`
- **Pendientes:** `PAGADO_EN_PREPARACION` y `LISTO_PARA_RECOGER`.
- **Copia disponible:** "Imprimir y entregar" → `ENTREGADO` con quién y cuándo. Puede ser justo después del pago.
- **Copia no disponible:** se deja pendiente. Cuando esté lista, "Avisar que está lista" envía el correo y pasa a `LISTO_PARA_RECOGER` (el aviso se puede reenviar). Si el correo falla, no cambia el estado.
- Antes de entregar se pide "Verifique la identificación del solicitante en ventanilla".
- Al entregar, el folio queda **inhabilitado** (RN-03): ya no se puede pagar, avisar ni entregar.

### 6.7 Administración (fuera de Copias)
- Copias **no administra usuarios**: las cuentas y sus roles los da de alta la administración general en `user_Ofc`.
- **Colores:** los del núcleo (variables `--sij-*` de `estilos.css`, que el administrador general cambia en Apariencia del sistema). `recursos/copias/css/copias.css` solo tiene clases `cop-` y no redefine botones, títulos ni enlaces.

### 6.8 Seguridad
- No hay rutas públicas: todo `/copias/**` pide sesión (`FiltroNucleo` manda al login).
- La INE solo se ve en `/copias/validacion/ine?id=` y se sirve con su tipo detectado por los primeros bytes del archivo (`ArchivoIne`). Tamaño máximo 5 MB (`@MultipartConfig`); si se pasa, `FiltroNucleo` muestra la página 413.
- Todo dato en las JSP con `<c:out>`; formularios `POST` con `<n:csrf/>` o `<n:confirmar>` (`FiltroNucleo` rechaza con 403 los POST sin token). En los correos, los datos capturados se escapan con `CorreoCopiasService.html(...)`.
- `FiltroNucleo` revisa el permiso por módulo; además cada servlet obtiene al inicio quién hace la acción: `UsuarioCopias usuario = acceso.exigirRol(...); if (usuario == null) return;`. Los services reciben `usuario.getId()` (no leen la sesión).
- Quién usa Copias lo decide **solo** `sesion/SesionCopias` (lee `usuarioSesion` del núcleo). Copias nunca escribe ni borra atributos de sesión de otros módulos: los suyos empiezan con `copias.`.
- TODO núcleo: bitácora en cada cambio de estado (`BitacoraService`, cuando exista).

---

## 7. Contratos

**Ofrece:** ninguno.

**Necesita:**

| De | Contrato | Para qué |
| :---- | :---- | :---- |
| Oficialía | Tablas `expediente_Ofc`, `demanda_Ofc`, `persona_Ofc`, `materia_Ofc`, `oficialia_Ofc`, `juzgado_Ofc` (solo lectura, `ExpedienteApiJdbc`) | Existencia, tipo pública/privada, juzgado, materia y partes del expediente |
| Núcleo | Sesión `usuarioSesion` (`nucleo.acceso.UsuarioSesion`) | Usuario en sesión ✅ |
| Núcleo | `ConexionBD` | Conexión a MySQL ✅ |
| Núcleo | `nucleo.correo.Correo` (con `CorreoNucleo`) | Comprobante y aviso al solicitante, que no tiene cuenta ✅ |
| Núcleo | `PdfService` | Comprobante en PDF adjunto al correo (después) |
| Núcleo | `BitacoraService` | Registro de cada acción (cuando exista) |

Ya no se necesita `CatalogoJudicialApi`: el juzgado y la materia vienen del expediente.

---

## 8. Rutas (`/copias`, todas con sesión)

| Método | URL | Rol | Vista / acción |
| :---- | :---- | :---- | :---- |
Todas las rutas son para cualquier usuario que pueda entrar a Copias (sección 3).

| Método | URL | Vista / acción |
| :---- | :---- | :---- |
| GET | `/copias` | Inicio: por validar, sin pagar, por entregar y últimas solicitudes |
| GET | `/copias/solicitudes` | Registro con búsqueda, filtro por estado y paginación |
| GET | `/copias/solicitudes/nueva?expediente=` | Buscar expediente y capturar al solicitante |
| POST | `/copias/solicitudes/nueva` | Registrar la solicitud (multipart, con INE si es privado) |
| GET | `/copias/solicitudes/detalle?id=` | Detalle, estado, siguiente paso, revisión y entrega |
| GET | `/copias/validacion` | Bandeja de privadas en espera |
| GET | `/copias/validacion/detalle?id=` | Datos, INE y partes del expediente |
| GET | `/copias/validacion/ine?id=` | La INE (inline) |
| POST | `/copias/validacion/aprobar` · `/copias/validacion/rechazar` | Visto bueno (`id`; rechazar con `motivo`) |
| GET | `/copias/pagos/registrar?id=` | Pantalla del pago simulado (solo si se puede pagar) |
| POST | `/copias/pagos/registrar` | Registrar el pago en `pago_Cop` y enviar el comprobante (`id`) |
| GET | `/copias/pagos/comprobante?id=` | Comprobante imprimible (no disponible si ya se entregó) |
| POST | `/copias/pagos/reenviar` | Reenviar el comprobante por correo (`id`) |
| GET | `/copias/entregas` | Pagadas pendientes de entrega |
| POST | `/copias/entregas/avisar` | Correo "lista para recoger" (`id`, `volver`) |
| POST | `/copias/entregas/entregar` | Registrar la entrega (`id`, `volver`) |
| POST | `/copias/modo-prueba` | Solo sin sesión del núcleo (pruebas): entrar como otro usuario simulado (`usuarioId`) |

---

## 9. Estructura de carpetas

```text
src/main/java/mx/edu/utez/sij/copias/
├── Copias.java          arma los DAO JDBC y los services (una sola instancia de cada uno)
├── RolesCopias.java     roles que entran a Copias y su equivalencia con Oficialía
├── controller/   un servlet por pantalla o acción (Inicio, Solicitud*, Validacion*, Entrega*)
│                 FiltroCopias (@WebFilter: usuario y menú en todas las vistas)
├── service/      SolicitudCopiaService, ValidacionService, EntregaService, CorreoCopiasService,
│                 EnvioCorreo + CorreoNucleo (correo del núcleo), FolioService, TarifaService
├── dao/          interfaces ...Dao, ...DaoJdbc (MySQL), JdbcCopias, ExpedienteApiJdbc (solo lectura de
│                 Oficialía) y ...DaoMemoria (solo pruebas)
├── model/        SolicitudCopia, RevisionSolicitud, Tarifa, ArchivoIne, EstadoSolicitud,
│                 TraductorEstadoSolicitud, TipoCorreo, Formatos
├── dto/          SolicitudForm, ArchivoSubido
├── temporal/     ExpedienteApi (contrato), ExpedienteApiTemporal y UsuarioServiceTemporal (solo pruebas),
│                 AccesoTemporal, ModoPruebaServlet, ReglaNegocioException
└── sesion/       SesionCopias (quién usa Copias) y UsuarioCopias (id, nombre, rol, si viene de Oficialía)

src/main/webapp/WEB-INF/jsp/copias/   inicio, menu.jsp, solicitudes/, validacion/, entregas/
src/main/webapp/WEB-INF/tags/copias/  estilos.tag (CSS de Copias)
src/main/webapp/recursos/copias/      css/copias.css (solo clases cop-), js/copias.js
bd/50_copias.sql                      documentación del DDL de Copias ya aplicado (no volver a correr)
src/test/java/mx/edu/utez/sij/copias/ pruebas de services, traductor de estados, INE y sesión (con DAOs en memoria)
```

---

## 10. Estado de integración con la base de datos y el núcleo

Copias Certificadas ya está conectado a la base de datos real **`sistema_judicial`** (MySQL 8 vía `ConexionBD` del núcleo) y lee la sesión real del núcleo:

| Pieza | Estado actual | Detalle |
| :---- | :---- | :---- |
| MySQL (`ConexionBD`) | **Conectado (JDBC)** | `SolicitudCopiaDaoJdbc` (`solicitud_copia_Cop`), `RevisionSolicitudDaoJdbc` (`revision_solicitud_Cop`) y `TarifaDaoJdbc` (`tarifa_Cop`) cableados en `Copias.java`. Los `*DaoMemoria` se conservan exclusivamente para pruebas unitarias (sin tocar la BD compartida). `bd/50_copias.sql` documenta el DDL ya aplicado. |
| Traductor de estados | **Implementado** | `TraductorEstadoSolicitud` convierte entre `EstadoSolicitud` y `solicitud_copia_Cop.estado_solicitud` usando `expediente_Ofc.clasificacion` para distinguir `APROBADO` (privada) de `LISTO_PARA_PAGO` (pública). No se escribe `REGISTRADA`. |
| Transacciones | **Implementado** | `RevisionSolicitudDaoJdbc` ejecuta `UPDATE solicitud_copia_Cop` + `INSERT INTO revision_solicitud_Cop` en una sola `Connection` con `setAutoCommit(false)`. La entrega actualiza `estado_solicitud`, `id_usuario_entrega` y `fecha_entrega` en un único `UPDATE` atómico. |
| Expedientes (`ExpedienteApi`) | **Conectado (solo lectura)** | `ExpedienteApiJdbc` consulta `expediente_Ofc` + `demanda_Ofc` + `materia_Ofc` + `oficialia_Ofc` + `juzgado_Ofc` + `persona_Ofc` sin escribir en tablas `*_Ofc`. `ExpedienteApiTemporal` queda solo para pruebas unitarias. |
| INE | **Implementado en BD** | Se guarda en `solicitud_copia_Cop.solicitante_ine` (`MEDIUMBLOB`, solo privadas, PDF/JPG/PNG hasta 5 MB). `ArchivoIne` detecta el tipo por primeros bytes (`%PDF`, `\x89PNG`, `FF D8`) y sirve la descarga como `INE-<folio>.<ext>`. |
| Sesión del núcleo | **Conectado** | `SesionCopias.delNucleo` lee el atributo de sesión `usuarioSesion` (`nucleo.acceso.UsuarioSesion`) y exige cuentas de `user_Ofc` (FK); si la cuenta proviene de otra tabla responde `403` con mensaje claro. El "Modo de prueba" se oculta y deshabilita cuando existe `usuarioSesion`. |
| Roles de Oficialía | **Conectado** | `RolesCopias` reconoce solo `OFICIALIA_ADMIN`, `OFICIALIA_PERSONAL` y `SISTEMA_ADMIN` (este como `CONSULTA`). `FiltroNucleo` ya los deja entrar a `/copias/**` (cuenta como Oficialía). |
| Administración, historial, correos en BD y colores | **Retirados por decisión del equipo** | Se eliminaron `/copias/admin/**`, `ColoresCopiasService`, `PersonalCopiasService`, `HistorialService`, `CorreoEnviado` y `Entrega` como entidad aparte. Los colores son los del núcleo. |
| Pagos (`pago_Cop`) | **Conectado** | `PagoDaoJdbc` inserta en `pago_Cop` (`CONFIRMADO`, folio `CP-AAAA-XXXXXX`, `id_usuario_pago` = trabajador). El detalle de la solicitud muestra "Ir al pago" y "Ver comprobante". Sin pagos dobles: se revisa que no exista un pago `CONFIRMADO` (la tabla no tiene `UNIQUE` en `id_solicitud`). |
| Correo y `PdfService` del núcleo | **Correo: conectado. PDF: pendiente del núcleo** | Los avisos se envían en HTML con el correo del núcleo (`CorreoNucleo` → `nucleo.correo.Correo`; con `correo.activo=false` se escriben en la consola), sin guardar registro en BD. El comprobante en PDF espera el `PdfService` del núcleo. |

---

## 11. Cambios que se piden a los integradores

No son de nuestras carpetas; se piden con un issue `contrato`.

1. ~~Quitar el portal público `/copias/publico/**` de `FiltroNucleo` y de `docs/ARQUITECTURA.md`.~~ Hecho.
2. ~~Quitar `COPIAS_JUEZ` de ARQUITECTURA (7.2 y 7.3).~~ Hecho: también se quitó `COPIAS_PERSONAL`; Copias usa los roles de Oficialía.
3. ~~Que cada área tenga un administrador que cambie los colores de su módulo.~~ Retirado.
4. ~~Paleta propia de Copias.~~ Retirado: Copias usa los colores del núcleo, como todo el sistema.
5. ~~Un servicio de correo para destinatarios sin cuenta.~~ Resuelto: `nucleo.correo.Correo`. Falta el adjunto PDF del comprobante (`PdfService`) y configurar el SMTP en el servidor (`correo.properties`).
6. El formato de ramas `equipo-N/<tarea>` de `AGENTS.md` no funciona en Git porque ya existe la rama `equipo-N`; se usa `equipo-N-<tarea>`.
7. ~~**Copias como sección de Oficialía:** dejar entrar a `/copias/**` a `OFICIALIA_ADMIN` y `OFICIALIA_PERSONAL`.~~ Hecho: `ModuloSistema.OFICIALIA` incluye `/copias` y `OFICIALIA_ADMIN` está en la tabla de roles (7.2).

---

## 12. Correcciones sugeridas al DFR

| Sección | Hoy dice | Sugerencia |
| :---- | :---- | :---- |
| 2.1 Perspectiva | Base de datos de expedientes, pasarela de pagos y base de copias como sistemas externos | Los expedientes vienen del módulo de Oficialía; el pago es **simulado**; la copia física se entrega en ventanilla |
| 2.2 Inicio de sesión | Para ciudadano, abogado, personal y juez | Solo el personal de Oficialía (y cuentas de Copias), con el login común |
| 2.3 Usuarios | Ciudadano como usuario registrado | "Solicitante: no usa el sistema; el trabajador captura sus datos" |
| 2.4 Restricción operativa | "Credenciales activas dentro del sistema del solicitante" | "La entrega la registra el trabajador con su cuenta activa" |
| RF 1.1 – 1.3 | Todos los roles | Solo el personal que usa Copias. "Se implementan con el control de acceso común" |
| RF 1.3 | "Correo no fue encontrado" | Mensaje genérico (pendiente 3) |
| RF 2.1 y 2.2 | El solicitante hace la solicitud | El trabajador la captura con los datos del solicitante (nombre, RFC, correo; INE si es privada) |
| RF 2.2 | "Tamaño máximo permitido" sin valor | 5 MB; PDF, JPG o PNG |
| RF 2.3 | "Cualquier usuario que cuente con un folio" | El trabajador consulta el estado en el registro de solicitudes |
| RF 3.1 | Rechazo sin motivo | Motivo obligatorio |
| RF 4.1 | Pasarela de pago | "Pago simulado: se registra el pago y se genera el comprobante (imprimible y por correo) sin cargo real" |
| RF 5.1 | Solo registrar la entrega | Agregar: si la copia no está lista, avisar por correo ("Lista para recoger") |
| RF 6.1 | Administrador asigna roles a ciudadanos y abogados | La gestión de usuarios y roles la hace la administración general del sistema, fuera de Copias |
| 3.1 Interfaces de usuario | "Panel de configuración de tarifas" | Agregar el RF correspondiente o quitarlo (pendiente 17) |
| 3.3.1 | Paleta "Material Design" | Los colores institucionales del sistema (los mismos de todos los módulos) |
| 3.3.2 | Caché si se cae el módulo de expedientes | No aplica: es la misma aplicación |
| 3.3.3 | "Aprobado en menos de 1 semana" | Es un tiempo del proceso del juzgado, no del software; moverlo a reglas de negocio o quitarlo |
| 3.3.6 | REST/JSON con Expedientes | Interfaz interna `ExpedienteApi` |
| 3.3.8 | "Tecnologías web vistas en la materia" | Java 21, Jakarta EE 11 (Servlets y JSP + JSTL) en Tomcat 11, Bootstrap 5, JDBC con DAO y MySQL 8 |
| Firmas | Nombre del cliente vacío | Narváez Figueroa José Christian |

## 13. Pendientes

- Quién configura la tarifa y si hay un precio por copia o por página (pendiente 17). Hoy: $320 fijos.
- Si el trabajador atiende solo su juzgado (pendiente 18). Hoy: cualquier juzgado; si se decide que no, se pide a la base una tabla de adscripción (`adscripcion_Cop`).
- El formato del número de expediente lo define Oficialía. Hoy: el que tenga `expediente_Ofc.num_expediente`.
- Que Oficialía capture la clasificación del expediente y el RFC de las partes, porque la validación depende de eso (pendiente 5).

---

## 14. Integración con Oficialía de Partes (guía para el Equipo 1)

Copias es **una sección más de Oficialía de Partes**. Su código sigue en su propia carpeta (`/copias`, paquete `copias`), pero en pantalla es parte de Oficialía: mismo menú lateral, mismo encabezado y misma sesión. **Ya está conectado.**

### 14.1 El grupo en el menú de Oficialía

`src/main/webapp/WEB-INF/jsp/oficialia/menu.jsp` muestra el grupo **"Copias certificadas"** (a todos los roles de Oficialía menos `OFICIALIA_REVISOR`) e incluye las opciones de `jsp/copias/menu.jsp`:

```jsp
<div class="sij-etiqueta-menu">Copias certificadas</div>
<jsp:include page="/WEB-INF/jsp/copias/menu.jsp"/>
```

Las pantallas de Copias usan `<t:layout modulo="oficialia" seccion="copias-...">`, así que el menú de Oficialía queda abierto y se marca la opción de Copias. Son enlaces dentro de la misma aplicación (`/sij`): **la sesión se conserva**.

### 14.2 Quién entra y como qué

| Rol en Oficialía | Entra a Copias como | Ve |
| :---- | :---- | :---- |
| `OFICIALIA_PERSONAL` | Trabajador (`RolesCopias.PERSONAL`) | Nueva solicitud, registro, validación y entregas |
| `OFICIALIA_ADMIN` | Administrador (`RolesCopias.ADMIN`) | Lo mismo (Copias no tiene pantallas de administración) |
| `SISTEMA_ADMIN` | Consulta (`RolesCopias.CONSULTA`) | Solicitudes, validaciones y entregas, sin la INE ni botones de acción |
| `OFICIALIA_REVISOR` | No entra (403) | — |

Ya no hay enlace "← Volver a Oficialía": Copias está dentro del menú de Oficialía.

### 14.3 La sesión

- Copias reconoce al usuario con el **login del núcleo** (`usuarioSesion`: id, nombre y roles, ARQUITECTURA sección 10). Oficialía no tiene que guardar nada extra para Copias.
- Cada acción queda a nombre de la cuenta de `user_Ofc` que inició sesión.
- Copias **no lee ni modifica** el atributo `"usuario"` que hoy usa Oficialía, ni ningún otro atributo de sesión que no empiece con `copias.`.
- `FiltroNucleo` deja pasar a `/copias/**` a quien puede entrar a Oficialía (`ModuloSistema.OFICIALIA.esRutaDelModulo`); después `AccesoTemporal` deja fuera a `OFICIALIA_REVISOR` y a las cuentas que no son de `user_Ofc`.

### 14.4 Cómo probarlo

1. Tener en `user_Ofc` una cuenta con rol `OFICIALIA_PERSONAL` y al menos un expediente en `expediente_Ofc`.
2. Abrir `http://localhost:8080/sij/login` e iniciar sesión con esa cuenta.
3. En el menú de Oficialía, abrir **Copias certificadas** (o ir a `http://localhost:8080/sij/copias`).
4. Las acciones (capturar, validar, entregar) quedan a nombre de esa cuenta.
