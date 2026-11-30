-- =====================================================================================
-- Ya aplicado por el encargado de la BD; no volver a correr.
--
-- Documentación del esquema real de Copias Certificadas (EQUIPO 5) en la base compartida
-- `sistema_judicial` (convención de sufijo `_Cop`).
--
-- Obtenido directamente mediante `SHOW CREATE TABLE` sobre `sistema_judicial`
-- (el servidor opera con sql_mode que incluye ANSI_QUOTES).
--
-- Notas:
--   - `pago_Cop` ya existe en la base compartida (parte de pagos de Sergio); la usa `PagoDaoJdbc`
--     y no se modifica en este script.
--   - Se retiraron las tablas propuestas anteriormente: `cop_entrega` (ahora columnas
--     `id_usuario_entrega` y `fecha_entrega` en `solicitud_copia_Cop`), `cop_solicitud_historial`,
--     `cop_correo` y `cop_color`.
--   - La INE se guarda directamente en `solicitud_copia_Cop.solicitante_ine` (MEDIUMBLOB).
--   - Todas las llaves foráneas de usuarios apuntan a `user_Ofc(id_usuario)`.
-- =====================================================================================

USE sistema_judicial;

-- -------------------------------------------------------------------------------------
-- Tarifa vigente de copias certificadas (ya contiene registro inicial: id=1, 320.00, 2026-01-01)
-- -------------------------------------------------------------------------------------
CREATE TABLE "tarifa_Cop" (
  "id_tarifa" int NOT NULL AUTO_INCREMENT,
  "monto" decimal(10,2) NOT NULL,
  "vigente_desde" date NOT NULL,
  "id_usuario" int DEFAULT NULL,
  PRIMARY KEY ("id_tarifa"),
  KEY "fk_tarifa_Cop_id_usuario" ("id_usuario"),
  CONSTRAINT "fk_tarifa_Cop_id_usuario" FOREIGN KEY ("id_usuario") REFERENCES "user_Ofc" ("id_usuario"),
  CONSTRAINT "ck_tarifa_Cop_monto" CHECK ((`monto` > 0))
);

-- -------------------------------------------------------------------------------------
-- Solicitud de copia certificada (incluye INE en MEDIUMBLOB y datos de entrega física)
-- -------------------------------------------------------------------------------------
CREATE TABLE "solicitud_copia_Cop" (
  "id_solicitud" int NOT NULL AUTO_INCREMENT,
  "folio_solicitud" varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  "num_expediente" varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  "id_usuario_solicitante" int NOT NULL,
  "fecha_solicitud" datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  "estado_solicitud" enum('REGISTRADA','EN_REVISION','APROBADA','RECHAZADA','PAGADA','LISTA_PARA_RECOGER','ENTREGADA') COLLATE utf8mb4_unicode_ci NOT NULL,
  "solicitante_nombre" varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  "solicitante_rfc" varchar(13) COLLATE utf8mb4_unicode_ci NOT NULL,
  "solicitante_correo" varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  "solicitante_ine" mediumblob,
  "id_tarifa" int NOT NULL,
  "costo" decimal(10,2) NOT NULL,
  "id_usuario_entrega" int DEFAULT NULL,
  "fecha_entrega" datetime DEFAULT NULL,
  PRIMARY KEY ("id_solicitud"),
  UNIQUE KEY "uq_solicitud_copia_Cop_folio_solicitud" ("folio_solicitud"),
  KEY "fk_solicitud_copia_Cop_num_expediente" ("num_expediente"),
  KEY "fk_solicitud_copia_Cop_id_usuario_solicitante" ("id_usuario_solicitante"),
  KEY "fk_solicitud_copia_Cop_id_tarifa" ("id_tarifa"),
  KEY "fk_solicitud_copia_Cop_id_usuario_entrega" ("id_usuario_entrega"),
  CONSTRAINT "fk_solicitud_copia_Cop_id_tarifa" FOREIGN KEY ("id_tarifa") REFERENCES "tarifa_Cop" ("id_tarifa"),
  CONSTRAINT "fk_solicitud_copia_Cop_id_usuario_entrega" FOREIGN KEY ("id_usuario_entrega") REFERENCES "user_Ofc" ("id_usuario"),
  CONSTRAINT "fk_solicitud_copia_Cop_id_usuario_solicitante" FOREIGN KEY ("id_usuario_solicitante") REFERENCES "user_Ofc" ("id_usuario"),
  CONSTRAINT "fk_solicitud_copia_Cop_num_expediente" FOREIGN KEY ("num_expediente") REFERENCES "expediente_Ofc" ("num_expediente"),
  CONSTRAINT "ck_solicitud_copia_Cop_costo" CHECK ((`costo` > 0)),
  CONSTRAINT "ck_solicitud_copia_Cop_entrega" CHECK (((`estado_solicitud` <> _utf8mb4'ENTREGADA') or ((`id_usuario_entrega` is not null) and (`fecha_entrega` is not null)))),
  CONSTRAINT "ck_solicitud_copia_Cop_rfc" CHECK ((char_length(`solicitante_rfc`) in (12,13)))
);

-- -------------------------------------------------------------------------------------
-- Dictamen de revisión para solicitudes privadas (las públicas no generan fila aquí)
-- -------------------------------------------------------------------------------------
CREATE TABLE "revision_solicitud_Cop" (
  "id_revision" int NOT NULL AUTO_INCREMENT,
  "id_solicitud" int NOT NULL,
  "id_usuario_revisor" int NOT NULL,
  "fecha_revision" datetime NOT NULL,
  "resultado" enum('APROBADA','RECHAZADA') COLLATE utf8mb4_unicode_ci NOT NULL,
  "motivo_rechazo" text COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY ("id_revision"),
  KEY "fk_revision_solicitud_Cop_id_solicitud" ("id_solicitud"),
  KEY "fk_revision_solicitud_Cop_id_usuario_revisor" ("id_usuario_revisor"),
  CONSTRAINT "fk_revision_solicitud_Cop_id_solicitud" FOREIGN KEY ("id_solicitud") REFERENCES "solicitud_copia_Cop" ("id_solicitud"),
  CONSTRAINT "fk_revision_solicitud_Cop_id_usuario_revisor" FOREIGN KEY ("id_usuario_revisor") REFERENCES "user_Ofc" ("id_usuario"),
  CONSTRAINT "ck_revision_motivo" CHECK (((`resultado` <> _utf8mb4'RECHAZADA') or (`motivo_rechazo` is not null)))
);

-- Dato inicial ya presente en la base compartida (solo referencia, no volver a ejecutar):
-- INSERT INTO tarifa_Cop (monto, vigente_desde, id_usuario) VALUES (320.00, '2026-01-01', NULL);
