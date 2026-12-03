-- ==========================================================
-- Datos de prueba de TODO el sistema · 03/12/2026 · INTEGRADORES
-- Se corre sobre la base sistema_judicial ya creada (docs/sistema-judicial-desde-cero.sql + docs/cambios-roles-v7.sql).
-- Se puede correr varias veces: cada registro se busca antes de insertarlo (por correo, RFC, descripción o folio).
-- No borra nada de lo que ya hay en la base.
--
-- Contraseña de TODAS las cuentas nuevas: Prueba2026 (cifrada con PBKDF2, como Contrasena.cifrar).
-- Correos con @example.com, dominio reservado para pruebas.
--
--   admin.mercantil@example.com         OFICIALIA_ADMIN     Oficialía del Juzgado Mercantil (no tenía administrador)
--   personal.civil@example.com          OFICIALIA_PERSONAL  Oficialía del Juzgado Segundo Civil
--   personal.mercantil@example.com      OFICIALIA_PERSONAL  Oficialía del Juzgado Mercantil
--   revisor.familiar@example.com        OFICIALIA_REVISOR   Oficialía del Juzgado Primero Familiar
--   admin.audiencias.civil@example.com  AUDIENCIAS_ADMIN    Juzgado Segundo Civil
--   abogado.civil@example.com           AUDIENCIAS_ABOGADO  Civil (Mesa Civil 1)
--   abogado.mercantil@example.com       AUDIENCIAS_ABOGADO  Mercantil (Mesa Mercantil 1)
--   magistrado.prueba@example.com       SEGUNDA_MAGISTRADO  Sala Tercera Civil y Mercantil (Prueba)
-- Las cuentas que ya existían (admin.general@example.com, admin.peritajes@example.com y los peritos de
-- docs/modulos/peritajes-bd-datos-prueba.sql) siguen con su contraseña (Peritajes2026).
--
-- Qué agrega (las descripciones de las demandas empiezan con "Prueba:"):
--   Oficialía   8 demandas en las oficialías Segundo Civil y Mercantil: pendientes, improcedente y procedentes
--               (expedientes activos y concluidos, públicos y privados).
--   Audiencias  2 mesas, 1 audiencia programada, 1 en proceso (con dictamen entregado, para "Ver dictamen"),
--               3 celebradas con acta y participantes, y 3 resoluciones.
--   Peritajes   2 solicitudes de perito (Civil): Peritajes las asigna solo al abrir su inicio (RF 2.1 y 2.2).
--   Segunda     1 sala con su magistrado, 3 expedientes enviados (2 recibidos y 1 pendiente de aceptar),
--               1 toca en ponencia y 1 toca resuelta.
--   Copias      4 solicitudes: lista para pago, en validación (privada), pagada y entregada (con sus pagos).
--
-- Además corrige errores de datos encontrados el 03/12/2026:
--   * las 6 demandas PER-PRB-... estaban Procedentes sin expediente: se les crea su expediente;
--   * OF-2026-01-00002 y OF-2026-01-00003 no tenían demandado y OF-2026-03-00004 no tenía demandante;
--   * la Oficialía del Juzgado Mercantil no tenía administrador.
-- ==========================================================

-- Las cuentas se buscan en su propia tabla user_*: el trigger que las copia a Login no deja leer Login
-- en la misma sentencia. Los correos de prueba no existen en otras tablas.
SET @clave = 'pbkdf2$600000$I1VZPW3GfGbUeTy6ejpxMg==$ialhhJZhCjn6EMTBtJbjnI8DYqn//aQ7fS9sHgY4jCQ=';
-- Los folios que se comparan con columnas usan YEAR(CURDATE()) directo: con la variable @anio MySQL marca
-- "Illegal mix of collations" porque algunas tablas (Segunda, Copias) usan otra intercalación.
SET @anio = YEAR(CURDATE());

-- ---------- Roles, catálogos y oficialías (se buscan por nombre) ----------
SET @rol_ofi_admin = (SELECT id_rol FROM Rol WHERE rol = 'OFICIALIA_ADMIN');
SET @rol_ofi_personal = (SELECT id_rol FROM Rol WHERE rol = 'OFICIALIA_PERSONAL');
SET @rol_ofi_revisor = (SELECT id_rol FROM Rol WHERE rol = 'OFICIALIA_REVISOR');
SET @rol_aud_admin = (SELECT id_rol FROM Rol WHERE rol = 'AUDIENCIAS_ADMIN');
SET @rol_aud_abogado = (SELECT id_rol FROM Rol WHERE rol = 'AUDIENCIAS_ABOGADO');
SET @rol_magistrado = (SELECT id_rol FROM Rol WHERE rol = 'SEGUNDA_MAGISTRADO');

SET @mat_civil = (SELECT id_materia FROM materia_Ofc WHERE nombre = 'Civil');
SET @mat_mercantil = (SELECT id_materia FROM materia_Ofc WHERE nombre = 'Mercantil');
SET @distrito = (SELECT id_distrito FROM distrito_Ofc WHERE nombre = 'Primer Distrito Judicial');
SET @juz_civil = (SELECT id_juzgado FROM juzgado_Ofc WHERE nombre = 'Juzgado Segundo Civil de Cuernavaca');
SET @juz_mercantil = (SELECT id_juzgado FROM juzgado_Ofc WHERE nombre = 'Juzgado Mercantil de Cuernavaca');
SET @of_familiar = (SELECT id_oficialia FROM oficialia_Ofc WHERE nombre = 'Oficialía del Juzgado Primero Familiar');
SET @of_civil = (SELECT id_oficialia FROM oficialia_Ofc WHERE nombre = 'Oficialía del Juzgado Segundo Civil');
SET @of_mercantil = (SELECT id_oficialia FROM oficialia_Ofc WHERE nombre = 'Oficialía del Juzgado Mercantil');

-- ---------- Usuarios de Oficialía (el trigger de user_Ofc los copia a Login) ----------
INSERT INTO user_Ofc (nombre, apellido_paterno, apellido_materno, correo, contrasena, id_rol, Status)
SELECT x.nombre, x.paterno, x.materno, x.correo, @clave, x.rol, TRUE
FROM (SELECT 'Rosa María' nombre, 'Herrera' paterno, 'Campos' materno, 'admin.mercantil@example.com' correo, @rol_ofi_admin rol
      UNION ALL SELECT 'Tomás', 'Aguilar', 'Reyes', 'personal.civil@example.com', @rol_ofi_personal
      UNION ALL SELECT 'Mónica', 'Estrada', 'Silva', 'personal.mercantil@example.com', @rol_ofi_personal
      UNION ALL SELECT 'Héctor', 'Lozano', 'Díaz', 'revisor.familiar@example.com', @rol_ofi_revisor) x
WHERE NOT EXISTS (SELECT 1 FROM user_Ofc u WHERE u.correo = x.correo);

INSERT INTO oficialia_personal_Ofc (id_usuario, id_oficialia)
SELECT u.id_usuario, x.oficialia
FROM (SELECT 'admin.mercantil@example.com' correo, @of_mercantil oficialia
      UNION ALL SELECT 'personal.civil@example.com', @of_civil
      UNION ALL SELECT 'personal.mercantil@example.com', @of_mercantil
      UNION ALL SELECT 'revisor.familiar@example.com', @of_familiar) x
JOIN user_Ofc u ON u.correo = x.correo
WHERE NOT EXISTS (SELECT 1 FROM oficialia_personal_Ofc op WHERE op.id_usuario = u.id_usuario);

SET @personal_civil = (SELECT id_usuario FROM user_Ofc WHERE correo = 'personal.civil@example.com');
SET @personal_mercantil = (SELECT id_usuario FROM user_Ofc WHERE correo = 'personal.mercantil@example.com');

-- ---------- Usuarios de Audiencias y sus mesas ----------
INSERT INTO user_Aud (nombre, apellido_paterno, apellido_materno, correo, contrasena, id_rol, cedula_profesional,
                      fecha_nombramiento, Status, telefono, clave_materia, clave_juzgado)
SELECT x.nombre, x.paterno, x.materno, x.correo, @clave, x.rol, x.cedula, x.nombramiento, TRUE, x.telefono, x.materia, x.juzgado
FROM (SELECT 'Claudia' nombre, 'Benítez' paterno, 'Morales' materno, 'admin.audiencias.civil@example.com' correo, @rol_aud_admin rol,
             NULL cedula, NULL nombramiento, '7771000001' telefono, NULL materia, @juz_civil juzgado
      UNION ALL SELECT 'Arturo', 'Navarro', 'Peña', 'abogado.civil@example.com', @rol_aud_abogado, '12345678', '2020-03-15', '7771000002', @mat_civil, NULL
      UNION ALL SELECT 'Isabel', 'Fuentes', 'Ochoa', 'abogado.mercantil@example.com', @rol_aud_abogado, '87654321', '2019-08-01', '7771000003', @mat_mercantil, NULL) x
WHERE NOT EXISTS (SELECT 1 FROM user_Aud u WHERE u.correo = x.correo);

SET @abogado_civil = (SELECT id_usuario FROM user_Aud WHERE correo = 'abogado.civil@example.com');
SET @abogado_mercantil = (SELECT id_usuario FROM user_Aud WHERE correo = 'abogado.mercantil@example.com');

INSERT INTO mesa_audiencia_Aud (nombre_mesa, clave_juzgado, clave_materia, id_abogado_asignado, estado)
SELECT x.nombre, x.juzgado, x.materia, x.abogado, 'ACTIVO'
FROM (SELECT 'Mesa Civil 1' nombre, @juz_civil juzgado, @mat_civil materia, @abogado_civil abogado
      UNION ALL SELECT 'Mesa Mercantil 1', @juz_mercantil, @mat_mercantil, @abogado_mercantil) x
WHERE NOT EXISTS (SELECT 1 FROM mesa_audiencia_Aud m WHERE m.nombre_mesa = x.nombre AND m.clave_juzgado = x.juzgado);

-- ---------- Personas (demandantes y demandados), por RFC ----------
INSERT INTO persona_Ofc (tipo_persona, nombre, apellido_paterno, apellido_materno, rfc, curp)
SELECT x.tipo, x.nombre, x.paterno, x.materno, x.rfc, x.curp
FROM (SELECT 'FISICA' tipo, 'Laura' nombre, 'Méndez' paterno, 'Ortiz' materno, 'MEOL850312AB1' rfc, 'MEOL850312MMSNRR04' curp
      UNION ALL SELECT 'MORAL', 'Inmobiliaria Cuernavaca S.A. de C.V.', NULL, NULL, 'ICU990101AA1', NULL
      UNION ALL SELECT 'FISICA', 'Ricardo', 'Salazar', 'Núñez', 'SANR780920CD2', 'SANR780920HMSLXC07'
      UNION ALL SELECT 'FISICA', 'Patricia', 'Vega', 'Luna', 'VELP900415EF3', 'VELP900415MMSGNT02'
      UNION ALL SELECT 'MORAL', 'Comercializadora Morelos S.A. de C.V.', NULL, NULL, 'CMO050505GH4', NULL
      UNION ALL SELECT 'FISICA', 'Jorge', 'Ibarra', 'Campos', 'IACJ820101IJ5', 'IACJ820101HMSBMR08'
      UNION ALL SELECT 'FISICA', 'Ana Sofía', 'Paredes', 'Rivas', 'PARA950707KL6', 'PARA950707MMSRVN03'
      UNION ALL SELECT 'MORAL', 'Distribuidora del Sur S.A. de C.V.', NULL, NULL, 'DSU101010MN7', NULL
      UNION ALL SELECT 'FISICA', 'Ernesto', 'Juárez', 'Pineda', 'JUPE880808OP8', 'JUPE880808HMSRNR01'
      UNION ALL SELECT 'MORAL', 'Constructora del Valle S.A. de C.V.', NULL, NULL, 'CVA120202QR9', NULL
      UNION ALL SELECT 'FISICA', 'Gabriela', 'Ríos', 'Montes', 'RIMG910303ST1', 'RIMG910303MMSSNB05') x
WHERE NOT EXISTS (SELECT 1 FROM persona_Ofc p WHERE p.rfc = x.rfc);

SET @p_laura = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'MEOL850312AB1');
SET @p_inmobiliaria = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'ICU990101AA1');
SET @p_ricardo = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'SANR780920CD2');
SET @p_patricia = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'VELP900415EF3');
SET @p_comercializadora = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'CMO050505GH4');
SET @p_jorge = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'IACJ820101IJ5');
SET @p_ana = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'PARA950707KL6');
SET @p_distribuidora = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'DSU101010MN7');
SET @p_ernesto = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'JUPE880808OP8');
SET @p_constructora = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'CVA120202QR9');
SET @p_gabriela = (SELECT id_persona FROM persona_Ofc WHERE rfc = 'RIMG910303ST1');

-- ---------- Corrección: demandas sin demandante o sin demandado ----------
UPDATE demanda_Ofc SET id_demandado = @p_ernesto WHERE folio = 'OF-2026-01-00002' AND id_demandado IS NULL;
UPDATE demanda_Ofc SET id_demandado = @p_constructora WHERE folio = 'OF-2026-01-00003' AND id_demandado IS NULL;
UPDATE demanda_Ofc SET id_demandante = @p_gabriela WHERE folio = 'OF-2026-03-00004' AND id_demandante IS NULL;

-- ---------- Demandas nuevas: folio OF-<año>-<núm. de juzgado>-<consecutivo de la oficialía> (igual que DemandaDao) ----------
INSERT INTO demanda_Ofc (folio, anio, consecutivo, id_materia, id_demandante, id_demandado, descripcion, id_oficialia,
                         fecha_recepcion, estado, tipo, motivo_no_procedencia)
SELECT CONCAT('OF-', @anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(c.siguiente, 5, '0')), @anio, c.siguiente,
       @mat_civil, @p_laura, @p_inmobiliaria, 'Prueba: pago de rentas vencidas de un local comercial', o.id_oficialia,
       NOW() - INTERVAL 2 DAY, 'PENDIENTE', 'PUBLICA', NULL
FROM oficialia_Ofc o JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
CROSS JOIN (SELECT COALESCE(MAX(consecutivo), 0) + 1 siguiente FROM demanda_Ofc WHERE anio = @anio AND id_oficialia = @of_civil) c
WHERE o.id_oficialia = @of_civil
  AND NOT EXISTS (SELECT 1 FROM demanda_Ofc d WHERE d.descripcion = 'Prueba: pago de rentas vencidas de un local comercial');

INSERT INTO demanda_Ofc (folio, anio, consecutivo, id_materia, id_demandante, id_demandado, descripcion, id_oficialia,
                         fecha_recepcion, estado, tipo, motivo_no_procedencia)
SELECT CONCAT('OF-', @anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(c.siguiente, 5, '0')), @anio, c.siguiente,
       @mat_civil, @p_ricardo, @p_patricia, 'Prueba: nulidad de contrato de arrendamiento', o.id_oficialia,
       NOW() - INTERVAL 15 DAY, 'IMPROCEDENTE', 'PUBLICA', 'La demanda no acompaña el contrato que se pide anular, documento base de la acción.'
FROM oficialia_Ofc o JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
CROSS JOIN (SELECT COALESCE(MAX(consecutivo), 0) + 1 siguiente FROM demanda_Ofc WHERE anio = @anio AND id_oficialia = @of_civil) c
WHERE o.id_oficialia = @of_civil
  AND NOT EXISTS (SELECT 1 FROM demanda_Ofc d WHERE d.descripcion = 'Prueba: nulidad de contrato de arrendamiento');

INSERT INTO demanda_Ofc (folio, anio, consecutivo, id_materia, id_demandante, id_demandado, descripcion, id_oficialia,
                         fecha_recepcion, estado, tipo, motivo_no_procedencia)
SELECT CONCAT('OF-', @anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(c.siguiente, 5, '0')), @anio, c.siguiente,
       @mat_civil, @p_ricardo, @p_inmobiliaria, 'Prueba: rescisión de contrato de compraventa de inmueble', o.id_oficialia,
       NOW() - INTERVAL 30 DAY, 'PROCEDENTE', 'PUBLICA', NULL
FROM oficialia_Ofc o JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
CROSS JOIN (SELECT COALESCE(MAX(consecutivo), 0) + 1 siguiente FROM demanda_Ofc WHERE anio = @anio AND id_oficialia = @of_civil) c
WHERE o.id_oficialia = @of_civil
  AND NOT EXISTS (SELECT 1 FROM demanda_Ofc d WHERE d.descripcion = 'Prueba: rescisión de contrato de compraventa de inmueble');

INSERT INTO demanda_Ofc (folio, anio, consecutivo, id_materia, id_demandante, id_demandado, descripcion, id_oficialia,
                         fecha_recepcion, estado, tipo, motivo_no_procedencia)
SELECT CONCAT('OF-', @anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(c.siguiente, 5, '0')), @anio, c.siguiente,
       @mat_civil, @p_ana, @p_jorge, 'Prueba: reparación del daño por accidente vial (expediente reservado)', o.id_oficialia,
       NOW() - INTERVAL 25 DAY, 'PROCEDENTE', 'PRIVADA', NULL
FROM oficialia_Ofc o JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
CROSS JOIN (SELECT COALESCE(MAX(consecutivo), 0) + 1 siguiente FROM demanda_Ofc WHERE anio = @anio AND id_oficialia = @of_civil) c
WHERE o.id_oficialia = @of_civil
  AND NOT EXISTS (SELECT 1 FROM demanda_Ofc d WHERE d.descripcion = 'Prueba: reparación del daño por accidente vial (expediente reservado)');

INSERT INTO demanda_Ofc (folio, anio, consecutivo, id_materia, id_demandante, id_demandado, descripcion, id_oficialia,
                         fecha_recepcion, estado, tipo, motivo_no_procedencia)
SELECT CONCAT('OF-', @anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(c.siguiente, 5, '0')), @anio, c.siguiente,
       @mat_mercantil, @p_comercializadora, @p_jorge, 'Prueba: pago de pagarés vencidos', o.id_oficialia,
       NOW() - INTERVAL 1 DAY, 'PENDIENTE', 'PRIVADA', NULL
FROM oficialia_Ofc o JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
CROSS JOIN (SELECT COALESCE(MAX(consecutivo), 0) + 1 siguiente FROM demanda_Ofc WHERE anio = @anio AND id_oficialia = @of_mercantil) c
WHERE o.id_oficialia = @of_mercantil
  AND NOT EXISTS (SELECT 1 FROM demanda_Ofc d WHERE d.descripcion = 'Prueba: pago de pagarés vencidos');

INSERT INTO demanda_Ofc (folio, anio, consecutivo, id_materia, id_demandante, id_demandado, descripcion, id_oficialia,
                         fecha_recepcion, estado, tipo, motivo_no_procedencia)
SELECT CONCAT('OF-', @anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(c.siguiente, 5, '0')), @anio, c.siguiente,
       @mat_mercantil, @p_comercializadora, @p_distribuidora, 'Prueba: incumplimiento de contrato de suministro', o.id_oficialia,
       NOW() - INTERVAL 90 DAY, 'PROCEDENTE', 'PUBLICA', NULL
FROM oficialia_Ofc o JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
CROSS JOIN (SELECT COALESCE(MAX(consecutivo), 0) + 1 siguiente FROM demanda_Ofc WHERE anio = @anio AND id_oficialia = @of_mercantil) c
WHERE o.id_oficialia = @of_mercantil
  AND NOT EXISTS (SELECT 1 FROM demanda_Ofc d WHERE d.descripcion = 'Prueba: incumplimiento de contrato de suministro');

INSERT INTO demanda_Ofc (folio, anio, consecutivo, id_materia, id_demandante, id_demandado, descripcion, id_oficialia,
                         fecha_recepcion, estado, tipo, motivo_no_procedencia)
SELECT CONCAT('OF-', @anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(c.siguiente, 5, '0')), @anio, c.siguiente,
       @mat_mercantil, @p_ana, @p_distribuidora, 'Prueba: cobro de factura de servicios profesionales', o.id_oficialia,
       NOW() - INTERVAL 80 DAY, 'PROCEDENTE', 'PUBLICA', NULL
FROM oficialia_Ofc o JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
CROSS JOIN (SELECT COALESCE(MAX(consecutivo), 0) + 1 siguiente FROM demanda_Ofc WHERE anio = @anio AND id_oficialia = @of_mercantil) c
WHERE o.id_oficialia = @of_mercantil
  AND NOT EXISTS (SELECT 1 FROM demanda_Ofc d WHERE d.descripcion = 'Prueba: cobro de factura de servicios profesionales');

INSERT INTO demanda_Ofc (folio, anio, consecutivo, id_materia, id_demandante, id_demandado, descripcion, id_oficialia,
                         fecha_recepcion, estado, tipo, motivo_no_procedencia)
SELECT CONCAT('OF-', @anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(c.siguiente, 5, '0')), @anio, c.siguiente,
       @mat_mercantil, @p_laura, @p_distribuidora, 'Prueba: devolución de anticipo por mercancía no entregada', o.id_oficialia,
       NOW() - INTERVAL 70 DAY, 'PROCEDENTE', 'PUBLICA', NULL
FROM oficialia_Ofc o JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
CROSS JOIN (SELECT COALESCE(MAX(consecutivo), 0) + 1 siguiente FROM demanda_Ofc WHERE anio = @anio AND id_oficialia = @of_mercantil) c
WHERE o.id_oficialia = @of_mercantil
  AND NOT EXISTS (SELECT 1 FROM demanda_Ofc d WHERE d.descripcion = 'Prueba: devolución de anticipo por mercancía no entregada');

SET @f_rescision = (SELECT folio FROM demanda_Ofc WHERE descripcion = 'Prueba: rescisión de contrato de compraventa de inmueble');
SET @f_reservada = (SELECT folio FROM demanda_Ofc WHERE descripcion = 'Prueba: reparación del daño por accidente vial (expediente reservado)');
SET @f_suministro = (SELECT folio FROM demanda_Ofc WHERE descripcion = 'Prueba: incumplimiento de contrato de suministro');
SET @f_factura = (SELECT folio FROM demanda_Ofc WHERE descripcion = 'Prueba: cobro de factura de servicios profesionales');
SET @f_anticipo = (SELECT folio FROM demanda_Ofc WHERE descripcion = 'Prueba: devolución de anticipo por mercancía no entregada');

-- ---------- Expedientes: DE-<año>-<núm. de juzgado>-<consecutivo> (igual que DemandaDao) ----------
-- Uno por cada demanda procedente sin expediente: las nuevas y las 6 PER-PRB-... que lo tenían pendiente.
-- La mesa es una activa de la misma materia, de preferencia del juzgado de la oficialía.
-- Cada INSERT crea a lo más uno, para que el consecutivo no se repita.
INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'ACTIVA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = 'PER-PRB-0365' AND d.estado = 'PROCEDENTE' AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'ACTIVA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = 'PER-PRB-0391' AND d.estado = 'PROCEDENTE' AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'ACTIVA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = 'PER-PRB-0184' AND d.estado = 'PROCEDENTE' AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'ACTIVA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = 'PER-PRB-0207' AND d.estado = 'PROCEDENTE' AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'ACTIVA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = 'PER-PRB-0438' AND d.estado = 'PROCEDENTE' AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'ACTIVA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = 'PER-PRB-0512' AND d.estado = 'PROCEDENTE' AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'ACTIVA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = @f_rescision AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'ACTIVA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = @f_reservada AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'CONCLUIDA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = @f_suministro AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'CONCLUIDA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = @f_factura AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa)
SELECT CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-', LPAD(COALESCE((SELECT MAX(CAST(SUBSTRING_INDEX(e2.num_expediente, '-', -1) AS UNSIGNED))
              FROM expediente_Ofc e2 WHERE e2.num_expediente LIKE CONCAT('DE-', d.anio, '-', LPAD(j.num_juzgado, 2, '0'), '-%')), 0) + 1, 5, '0')),
       d.folio, d.fecha_recepcion + INTERVAL 1 DAY, 'CONCLUIDA', IF(d.tipo = 'PUBLICA', 'PUBLICO', 'PRIVADO'),
       (SELECT m.id_mesa FROM mesa_audiencia_Aud m WHERE m.clave_materia = d.id_materia AND m.estado = 'ACTIVO'
        ORDER BY (m.clave_juzgado = o.id_juzgado) DESC, m.id_mesa LIMIT 1)
FROM demanda_Ofc d JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado
WHERE d.folio = @f_anticipo AND NOT EXISTS (SELECT 1 FROM expediente_Ofc e WHERE e.folio = d.folio);

SET @e_rescision = (SELECT num_expediente FROM expediente_Ofc WHERE folio = @f_rescision);
SET @e_reservada = (SELECT num_expediente FROM expediente_Ofc WHERE folio = @f_reservada);
SET @e_suministro = (SELECT num_expediente FROM expediente_Ofc WHERE folio = @f_suministro);
SET @e_factura = (SELECT num_expediente FROM expediente_Ofc WHERE folio = @f_factura);
SET @e_anticipo = (SELECT num_expediente FROM expediente_Ofc WHERE folio = @f_anticipo);

-- ---------- Audiencias: el abogado es el de la mesa del expediente ----------
INSERT INTO audiencia_Aud (folio, fecha_hora_inicio, estado_audiencia, id_abogado_audiencia)
SELECT e.folio, TIMESTAMP(CURDATE() + INTERVAL 7 DAY, '10:00:00'), 'PROGRAMADA', m.id_abogado_asignado
FROM expediente_Ofc e JOIN mesa_audiencia_Aud m ON m.id_mesa = e.id_mesa
WHERE e.folio = @f_rescision AND NOT EXISTS (SELECT 1 FROM audiencia_Aud a WHERE a.folio = e.folio);

INSERT INTO audiencia_Aud (folio, fecha_hora_inicio, estado_audiencia, declaracion_demandante, declaracion_demandado,
                           declaracion_rep_legales, id_abogado_audiencia, fecha_hora_inicio_real, fecha_hora_fin_real, acta_audiencia)
SELECT e.folio, TIMESTAMP(CURDATE() - INTERVAL x.dias DAY, '10:00:00'), 'CELEBRADA',
       'La parte actora ratifica su demanda y exhibe las pruebas documentales ofrecidas.',
       'La parte demandada contesta la demanda y niega los hechos que se le atribuyen.',
       'Los representantes legales formulan sus alegatos.',
       m.id_abogado_asignado,
       TIMESTAMP(CURDATE() - INTERVAL x.dias DAY, '10:05:00'), TIMESTAMP(CURDATE() - INTERVAL x.dias DAY, '11:20:00'),
       CONCAT('<p>Acta de la audiencia del expediente ', e.num_expediente, '. Comparecen las partes, se desahogan las pruebas ',
              'y se cierra la instrucción. Se cita a las partes para oír resolución.</p>')
FROM (SELECT @f_suministro folio, 45 dias UNION ALL SELECT @f_factura, 40 UNION ALL SELECT @f_anticipo, 35) x
JOIN expediente_Ofc e ON e.folio = x.folio
JOIN mesa_audiencia_Aud m ON m.id_mesa = e.id_mesa
WHERE NOT EXISTS (SELECT 1 FROM audiencia_Aud a WHERE a.folio = e.folio);

-- Audiencia EN PROCESO del expediente de PER-PRB-0438, que ya tiene un dictamen entregado:
-- sirve para probar "Ver dictamen" en el desarrollo de la audiencia (abogado de su mesa, por ejemplo abogado.civil@example.com)
INSERT INTO audiencia_Aud (folio, fecha_hora_inicio, estado_audiencia, id_abogado_audiencia, fecha_hora_inicio_real)
SELECT e.folio, NOW() - INTERVAL 30 MINUTE, 'EN_PROCESO', m.id_abogado_asignado, NOW() - INTERVAL 30 MINUTE
FROM expediente_Ofc e JOIN mesa_audiencia_Aud m ON m.id_mesa = e.id_mesa
WHERE e.folio = 'PER-PRB-0438' AND NOT EXISTS (SELECT 1 FROM audiencia_Aud a WHERE a.folio = e.folio);

-- Participantes: demandante y demandado de cada audiencia nueva (las morales se registran por su razón social)
INSERT INTO participante_audiencia_Aud (id_audiencia, nombre, apellido_paterno, apellido_materno, rol_participante, asistencia, es_obligatorio)
SELECT a.id_audiencia, LEFT(p.nombre, 50), COALESCE(p.apellido_paterno, '(persona moral)'), p.apellido_materno, 'DEMANDANTE',
       IF(a.estado_audiencia = 'CELEBRADA', TRUE, NULL), TRUE
FROM audiencia_Aud a JOIN demanda_Ofc d ON d.folio = a.folio JOIN persona_Ofc p ON p.id_persona = d.id_demandante
WHERE a.folio IN (@f_rescision, @f_suministro, @f_factura, @f_anticipo)
  AND NOT EXISTS (SELECT 1 FROM participante_audiencia_Aud x WHERE x.id_audiencia = a.id_audiencia AND x.rol_participante = 'DEMANDANTE');

INSERT INTO participante_audiencia_Aud (id_audiencia, nombre, apellido_paterno, apellido_materno, rol_participante, asistencia, es_obligatorio)
SELECT a.id_audiencia, LEFT(p.nombre, 50), COALESCE(p.apellido_paterno, '(persona moral)'), p.apellido_materno, 'DEMANDADO',
       IF(a.estado_audiencia = 'CELEBRADA', TRUE, NULL), TRUE
FROM audiencia_Aud a JOIN demanda_Ofc d ON d.folio = a.folio JOIN persona_Ofc p ON p.id_persona = d.id_demandado
WHERE a.folio IN (@f_rescision, @f_suministro, @f_factura, @f_anticipo)
  AND NOT EXISTS (SELECT 1 FROM participante_audiencia_Aud x WHERE x.id_audiencia = a.id_audiencia AND x.rol_participante = 'DEMANDADO');

-- Resoluciones de primera instancia (sus expedientes quedaron CONCLUIDOS)
INSERT INTO resolucion_demanda_Aud (folio, id_abogado, resolucion, sentido, fecha_resolucion)
SELECT a.folio, a.id_abogado_audiencia, x.texto, x.sentido, a.fecha_hora_fin_real + INTERVAL 5 DAY
FROM (SELECT @f_suministro folio, 'Se condena a la demandada al pago de las mercancías no suministradas y de los intereses pactados.' texto, 'FAVOR_DEMANDANTE' sentido
      UNION ALL SELECT @f_factura, 'Se absuelve a la demandada: la actora no acreditó la prestación de los servicios facturados.', 'FAVOR_DEMANDADO'
      UNION ALL SELECT @f_anticipo, 'Las partes celebran convenio para la devolución del anticipo en tres pagos mensuales.', 'ACUERDO_PARTES') x
JOIN audiencia_Aud a ON a.folio = x.folio AND a.estado_audiencia = 'CELEBRADA'
WHERE NOT EXISTS (SELECT 1 FROM resolucion_demanda_Aud r WHERE r.folio = a.folio);

-- ---------- Peritajes: solicitudes de perito (Peritajes las asigna al abrir su inicio) ----------
INSERT INTO solicitud_perito_Aud (folio, clave_materia)
SELECT x.folio, @mat_civil
FROM (SELECT @f_rescision folio UNION ALL SELECT @f_reservada) x
WHERE x.folio IS NOT NULL AND NOT EXISTS (SELECT 1 FROM solicitud_perito_Aud s WHERE s.folio = x.folio);

-- ---------- Segunda instancia: sala y magistrado de prueba ----------
INSERT INTO sala_Seg (clave_distrito, nombre, direccion, estatus)
SELECT @distrito, 'Sala Tercera Civil y Mercantil (Prueba)', 'Av. Morelos 200, Centro, Cuernavaca, Morelos', TRUE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sala_Seg WHERE nombre = 'Sala Tercera Civil y Mercantil (Prueba)');
SET @sala = (SELECT id_sala FROM sala_Seg WHERE nombre = 'Sala Tercera Civil y Mercantil (Prueba)');

INSERT INTO user_Seg (nombre, apellido_paterno, apellido_materno, telefono, correo, contrasena, id_rol, Status)
SELECT 'Leticia', 'Montoya', 'Garza', '7771000004', 'magistrado.prueba@example.com', @clave, @rol_magistrado, TRUE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM user_Seg WHERE correo = 'magistrado.prueba@example.com');

INSERT INTO magistrado_Seg (id_usuario, id_sala, estatus)
SELECT u.id_usuario, @sala, TRUE FROM user_Seg u
WHERE u.correo = 'magistrado.prueba@example.com' AND NOT EXISTS (SELECT 1 FROM magistrado_Seg m WHERE m.id_usuario = u.id_usuario);
SET @magistrado = (SELECT m.id_magistrado FROM magistrado_Seg m JOIN user_Seg u ON u.id_usuario = m.id_usuario WHERE u.correo = 'magistrado.prueba@example.com');

-- Expedientes concluidos enviados a la sala: 2 ya recibidos (con toca) y 1 pendiente de que el magistrado lo acepte
INSERT INTO segunda_instancia_Ofc (num_expediente, id_sala, fecha_registro, estado)
SELECT x.expediente, @sala, NOW() - INTERVAL x.dias DAY, x.estado
FROM (SELECT @e_suministro expediente, 20 dias, 'RECIBIDA' estado UNION ALL SELECT @e_factura, 18, 'RECIBIDA'
      UNION ALL SELECT @e_anticipo, 2, 'ENVIADA') x
WHERE x.expediente IS NOT NULL AND NOT EXISTS (SELECT 1 FROM segunda_instancia_Ofc s WHERE s.num_expediente = x.expediente);

-- Tocas: TOCA-<año>-<número> (como TocaService)
INSERT INTO toca_Seg (numero_toca, id_segunda_instancia, apelante, id_sala, id_magistrado, estado, fecha_recepcion)
SELECT CONCAT('TOCA-', YEAR(CURDATE()), '-', x.numero), s.id_segunda_instancia, x.apelante, @sala, @magistrado, x.estado, CURDATE() - INTERVAL x.dias DAY
FROM (SELECT @e_suministro expediente, '90001' numero, 'Distribuidora del Sur S.A. de C.V. (demandada)' apelante, 'En ponencia' estado, 15 dias
      UNION ALL SELECT @e_factura, '90002', 'Ana Sofía Paredes Rivas (actora)', 'Resuelto', 14) x
JOIN segunda_instancia_Ofc s ON s.num_expediente = x.expediente
WHERE NOT EXISTS (SELECT 1 FROM toca_Seg t WHERE t.id_segunda_instancia = s.id_segunda_instancia);

SET @toca_ponencia = (SELECT id_toca FROM toca_Seg WHERE numero_toca = CONCAT('TOCA-', YEAR(CURDATE()), '-90001'));
SET @toca_resuelta = (SELECT id_toca FROM toca_Seg WHERE numero_toca = CONCAT('TOCA-', YEAR(CURDATE()), '-90002'));

INSERT INTO ponencia_Seg (id_toca, id_magistrado, fecha_sesion, hora_inicio, hora_fin, tipo_sesion)
SELECT x.toca, @magistrado, x.fecha, '10:00:00', '11:00:00', 'Ordinaria'
FROM (SELECT @toca_ponencia toca, CURDATE() + INTERVAL 3 DAY fecha UNION ALL SELECT @toca_resuelta, CURDATE() - INTERVAL 7 DAY) x
WHERE x.toca IS NOT NULL AND NOT EXISTS (SELECT 1 FROM ponencia_Seg p WHERE p.id_toca = x.toca);

INSERT INTO resolucion_Seg (id_toca, id_magistrado, sentido, cuerpo, observaciones, fecha_emision)
SELECT @toca_resuelta, @magistrado, 'Confirma',
       'Se confirma la sentencia de primera instancia: los agravios de la apelante no desvirtúan la valoración de las pruebas.',
       'Resolución de prueba.', NOW() - INTERVAL 5 DAY FROM DUAL
WHERE @toca_resuelta IS NOT NULL AND NOT EXISTS (SELECT 1 FROM resolucion_Seg r WHERE r.id_toca = @toca_resuelta);

INSERT INTO historial_toca_Seg (id_toca, descripcion, fecha_hora)
SELECT x.toca, x.texto, x.cuando
FROM (SELECT @toca_ponencia toca, 'Recepción de la toca: aceptada por el magistrado de la sala' texto, NOW() - INTERVAL 15 DAY cuando
      UNION ALL SELECT @toca_ponencia, 'Ponencia programada (sesión ordinaria)', NOW() - INTERVAL 10 DAY
      UNION ALL SELECT @toca_resuelta, 'Recepción de la toca: aceptada por el magistrado de la sala', NOW() - INTERVAL 14 DAY
      UNION ALL SELECT @toca_resuelta, 'Ponencia celebrada', NOW() - INTERVAL 7 DAY
      UNION ALL SELECT @toca_resuelta, 'Resolución emitida: Confirma', NOW() - INTERVAL 5 DAY) x
WHERE x.toca IS NOT NULL AND NOT EXISTS (SELECT 1 FROM historial_toca_Seg h WHERE h.id_toca = x.toca AND h.descripcion = x.texto);

-- ---------- Copias certificadas: folios CC-<año>-XXXXXX y pagos CP-<año>-XXXXXX (como FolioService y PagoService) ----------
SET @tarifa = (SELECT id_tarifa FROM tarifa_Cop ORDER BY vigente_desde DESC, id_tarifa DESC LIMIT 1);
SET @costo = (SELECT monto FROM tarifa_Cop WHERE id_tarifa = @tarifa);

INSERT INTO solicitud_copia_Cop (folio_solicitud, num_expediente, id_usuario_solicitante, fecha_solicitud, estado_solicitud,
                                 solicitante_nombre, solicitante_rfc, solicitante_correo, id_tarifa, costo, id_usuario_entrega, fecha_entrega)
SELECT CONCAT('CC-', YEAR(CURDATE()), '-', x.parte), x.expediente, x.usuario, NOW() - INTERVAL x.dias DAY, x.estado,
       x.nombre, x.rfc, x.correo, @tarifa, @costo, x.entrega_por, x.entrega
FROM (SELECT 'PRBA2C' parte, @e_rescision expediente, @personal_civil usuario, 3 dias, 'APROBADA' estado,
             'Miguel Ángel Torres Ruiz' nombre, 'TORM800101AB2' rfc, 'miguel.torres@example.com' correo, NULL entrega_por, NULL entrega
      UNION ALL SELECT 'PRBA3D', @e_reservada, @personal_civil, 1, 'EN_REVISION',
             'Ana Sofía Paredes Rivas', 'PARA950707KL6', 'ana.paredes@example.com', NULL, NULL
      UNION ALL SELECT 'PRBA4E', @e_suministro, @personal_mercantil, 6, 'PAGADA',
             'Comercializadora Morelos S.A. de C.V.', 'CMO050505GH4', 'contacto.comercializadora@example.com', NULL, NULL
      UNION ALL SELECT 'PRBA5F', @e_factura, @personal_mercantil, 12, 'ENTREGADA',
             'Distribuidora del Sur S.A. de C.V.', 'DSU101010MN7', 'juridico.distribuidora@example.com', @personal_mercantil, NOW() - INTERVAL 8 DAY) x
WHERE x.expediente IS NOT NULL AND x.usuario IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM solicitud_copia_Cop s WHERE s.folio_solicitud = CONCAT('CC-', YEAR(CURDATE()), '-', x.parte));

INSERT INTO pago_Cop (folio_pago, id_solicitud, id_usuario_pago, monto, fecha_pago, estado_pago)
SELECT CONCAT('CP-', YEAR(CURDATE()), '-', x.parte), s.id_solicitud, s.id_usuario_solicitante, s.costo, s.fecha_solicitud + INTERVAL 1 DAY, 'CONFIRMADO'
FROM (SELECT 'PRBA4E' solicitud, 'PRBP4E' parte UNION ALL SELECT 'PRBA5F', 'PRBP5F') x
JOIN solicitud_copia_Cop s ON s.folio_solicitud = CONCAT('CC-', YEAR(CURDATE()), '-', x.solicitud)
WHERE NOT EXISTS (SELECT 1 FROM pago_Cop p WHERE p.id_solicitud = s.id_solicitud AND p.estado_pago = 'CONFIRMADO');
