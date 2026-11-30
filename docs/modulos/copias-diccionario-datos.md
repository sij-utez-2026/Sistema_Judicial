# Diccionario de datos — Copias Certificadas (Equipo 5)

Versión 2.0 · Esquema real verificado en MySQL (`sistema_judicial`, convención `_Cop`).
Script de documentación: [`bd/50_copias.sql`](../../bd/50_copias.sql).

**Convenciones**
- Motor MySQL 8, esquema **`sistema_judicial`**, cotejamiento `utf8mb4_unicode_ci`.
- Tablas propias con sufijo **`_Cop`** (`solicitud_copia_Cop`, `revision_solicitud_Cop`, `tarifa_Cop`; y `pago_Cop` reservada para la parte de pagos).
- Todas las columnas de usuario (`id_usuario_solicitante`, `id_usuario_revisor`, `id_usuario_entrega`, `id_usuario`) son `INT` con FK a **`user_Ofc(id_usuario)`**.
- Fechas en zona `America/Mexico_City`. Dinero en `DECIMAL(10,2)`.
- **Tablas retiradas por decisión del equipo:** ya no existen tablas aparte para entrega (`cop_entrega`, ahora columnas en `solicitud_copia_Cop`), historial (`cop_solicitud_historial`), registro de correos (`cop_correo`) ni colores (`cop_color`, paleta fija en `copias.css`).

## Resumen de tablas del módulo

| Tabla | Clase / DAO JDBC | Uso |
| :---- | :---- | :---- |
| `solicitud_copia_Cop` | `SolicitudCopia` · `SolicitudCopiaDaoJdbc` | Solicitudes de copia certificada, INE (`MEDIUMBLOB`) y datos de entrega física |
| `revision_solicitud_Cop` | `RevisionSolicitud` · `RevisionSolicitudDaoJdbc` | Dictamen de validación (solo solicitudes privadas; aprobar/rechazar en transacción) |
| `tarifa_Cop` | `Tarifa` · `TarifaDaoJdbc` | Tarifas con fecha de vigencia (`vigente_desde`) |
| `pago_Cop` | *(Parte de pagos — Sergio)* | Pagos simulados y comprobante (no se modifica aquí) |

---

## `tarifa_Cop` — tarifas vigentes

| Columna | Tipo | Nulo | Clave / Restricción | Descripción |
| :-- | :-- | :-- | :-- | :-- |
| `id_tarifa` | `INT AI` | No | PK | Identificador de la tarifa |
| `monto` | `DECIMAL(10,2)` | No | `CHECK (monto > 0)` | Costo unitario de la copia certificada (inicial: `$320.00`) |
| `vigente_desde` | `DATE` | No | | Fecha a partir de la cual aplica; la vigente es la más reciente `<= hoy` |
| `id_usuario` | `INT` | Sí | FK `user_Ofc(id_usuario)` | Usuario que registró la tarifa (`NULL` en la tarifa inicial) |

---

## `solicitud_copia_Cop` — solicitud de copia certificada y entrega

| Columna | Tipo | Nulo | Clave / Restricción | Descripción |
| :-- | :-- | :-- | :-- | :-- |
| `id_solicitud` | `INT AI` | No | PK | Identificador |
| `folio_solicitud` | `VARCHAR(50)` | No | UK | Folio aleatorio `CC-AAAA-XXXXXX` |
| `num_expediente` | `VARCHAR(20)` | No | FK `expediente_Ofc(num_expediente)` | Expediente de Oficialía al que pertenece la copia |
| `id_usuario_solicitante` | `INT` | No | FK `user_Ofc(id_usuario)` | Trabajador que **capturó** la solicitud (no hay portal ciudadano) |
| `fecha_solicitud` | `DATETIME` | No | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de captura |
| `estado_solicitud` | `ENUM` | No | `'REGISTRADA','EN_REVISION','APROBADA','RECHAZADA','PAGADA','LISTA_PARA_RECOGER','ENTREGADA'` | Estado en BD (ver traductor abajo; `REGISTRADA` no se escribe al crear) |
| `solicitante_nombre` | `VARCHAR(150)` | No | | Nombre completo del solicitante |
| `solicitante_rfc` | `VARCHAR(13)` | No | `CHECK (CHAR_LENGTH(solicitante_rfc) IN (12,13))` | RFC normalizado en mayúsculas (12 moral / 13 física) |
| `solicitante_correo` | `VARCHAR(150)` | No | | Correo en minúsculas para comprobante y aviso de entrega |
| `solicitante_ine` | `MEDIUMBLOB` | Sí | | Identificación oficial (solo privadas; PDF/JPG/PNG hasta 5 MB) |
| `id_tarifa` | `INT` | No | FK `tarifa_Cop(id_tarifa)` | Tarifa aplicada al crear |
| `costo` | `DECIMAL(10,2)` | No | `CHECK (costo > 0)` | Costo congelado al capturar |
| `id_usuario_entrega` | `INT` | Sí | FK `user_Ofc(id_usuario)` | Trabajador que registró la entrega física (`NOT NULL` si `ENTREGADA`) |
| `fecha_entrega` | `DATETIME` | Sí | `CHECK` con `estado_solicitud` | Fecha y hora de entrega (`NOT NULL` si `ENTREGADA`) |

**Restricción de entrega (`ck_solicitud_copia_Cop_entrega`):** si `estado_solicitud = 'ENTREGADA'`, tanto `id_usuario_entrega` como `fecha_entrega` deben ser `NOT NULL`.

**Almacenamiento de la INE (`ArchivoIne`):**
- Se valida extensión (`.pdf`, `.jpg`/`.jpeg`, `.png`), tamaño máximo **5 MB** y firma binaria en los primeros bytes: `%PDF`, `\x89PNG` o `FF D8`.
- En listados y detalle solo se consulta `(s.solicitante_ine IS NOT NULL) AS tiene_ine` para no transferir el BLOB; los bytes completos se cargan bajo demanda en `/copias/validacion/ine?id=...` con nombre de descarga `INE-<folio>.<ext>`.
- Solo aplica a expedientes privados y **nunca** se incluye en el comprobante.

---

## `revision_solicitud_Cop` — dictamen de validación (solo privadas)

| Columna | Tipo | Nulo | Clave / Restricción | Descripción |
| :-- | :-- | :-- | :-- | :-- |
| `id_revision` | `INT AI` | No | PK | Identificador de la revisión |
| `id_solicitud` | `INT` | No | FK `solicitud_copia_Cop(id_solicitud)` | Solicitud privada revisada |
| `id_usuario_revisor` | `INT` | No | FK `user_Ofc(id_usuario)` | Personal que aprobó o rechazó |
| `fecha_revision` | `DATETIME` | No | | Fecha y hora del dictamen |
| `resultado` | `ENUM('APROBADA','RECHAZADA')` | No | | Resultado de la revisión |
| `motivo_rechazo` | `TEXT` | Sí | `CHECK (resultado <> 'RECHAZADA' OR motivo_rechazo IS NOT NULL)` | Obligatorio si se rechaza (máx. 500 caracteres en aplicación) |

Aprobar o rechazar ejecuta `UPDATE solicitud_copia_Cop` + `INSERT INTO revision_solicitud_Cop` en la **misma transacción** (`RevisionSolicitudDaoJdbc`). Las solicitudes públicas no generan fila en esta tabla.

---

## Traductor de estados (`TraductorEstadoSolicitud`)

| `EstadoSolicitud` (Java) | Texto en pantalla | `estado_solicitud` (BD) | `expediente_Ofc.clasificacion` | Notas |
| :-- | :-- | :-- | :-- | :-- |
| `EN_ESPERA_VALIDACION` | En espera de validación | `EN_REVISION` | `PRIVADO` | Privada recién capturada |
| `APROBADO` | Aprobado | `APROBADA` | `PRIVADO` | Privada con visto bueno en `revision_solicitud_Cop` |
| `LISTO_PARA_PAGO` | Listo para pago | `APROBADA` | `PUBLICO` | Pública recién capturada (sin fila de revisión) |
| `CANCELADO` | Cancelado | `RECHAZADA` | `PRIVADO` | Rechazada con motivo obligatorio |
| `PAGADO_EN_PREPARACION` | Pagado y en preparación | `PAGADA` | Cualquiera | Pagada, pendiente de impresión/entrega |
| `LISTO_PARA_RECOGER` | Lista para recoger | `LISTA_PARA_RECOGER` | Cualquiera | Se envió aviso por correo al solicitante |
| `ENTREGADO` | Entregado | `ENTREGADA` | Cualquiera | Folio inhabilitado; `id_usuario_entrega` y `fecha_entrega` informados |

`REGISTRADA` existe en el `ENUM` de MySQL pero **no se utiliza** al crear solicitudes; si existiera una fila heredada en ese estado, el traductor la lee defensivamente como `EN_ESPERA_VALIDACION` (privada) o `LISTO_PARA_PAGO` (pública).

---

## Tablas de Oficialía de Partes consultadas en solo lectura (`ExpedienteApiJdbc` y `SolicitudCopiaDaoJdbc`)

Copias **nunca** escribe en tablas `*_Ofc`. Relación verificada en `sistema_judicial`:

```sql
FROM expediente_Ofc e
JOIN demanda_Ofc d     ON d.folio = e.folio
JOIN materia_Ofc m     ON m.id_materia = d.id_materia
JOIN oficialia_Ofc o   ON o.id_oficialia = d.id_oficialia
JOIN juzgado_Ofc j     ON j.id_juzgado = o.id_juzgado
LEFT JOIN persona_Ofc dte ON dte.id_persona = d.id_demandante
LEFT JOIN persona_Ofc ddo ON ddo.id_persona = d.id_demandado
```

| Tabla | Columnas leídas por Copias | Para qué |
| :-- | :-- | :-- |
| `expediente_Ofc` | `num_expediente`, `folio`, `clasificacion` (`PUBLICO`/`PRIVADO`), `fecha_creacion` | Validar existencia del expediente y determinar si es público o privado |
| `demanda_Ofc` | `folio`, `id_materia`, `id_oficialia`, `id_demandante`, `id_demandado` | Enlazar el expediente con su materia, oficialía y partes |
| `materia_Ofc` | `id_materia`, `nombre` | Mostrar el nombre de la materia |
| `oficialia_Ofc` | `id_oficialia`, `id_juzgado` | Relacionar la demanda con su juzgado |
| `juzgado_Ofc` | `id_juzgado`, `nombre` | Mostrar el nombre del juzgado |
| `persona_Ofc` | `id_persona`, `nombre`, `apellido_paterno`, `apellido_materno`, `rfc` | Mostrar partes y calcular `partesQueCoinciden` en validación (no se guardan en Copias) |
| `user_Ofc` | `id_usuario`, `nombre`, `apellido_paterno`, `apellido_materno` | FK de captura, revisión, entrega y tarifa; mostrar nombres del personal en detalle |
| `Rol` | `id_rol`, `rol` | Consultada por el núcleo (`AccesoDao`) para construir `UsuarioSesion` |
