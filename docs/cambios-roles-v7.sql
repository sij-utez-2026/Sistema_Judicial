-- ==========================================================
-- Cambios de roles (versión 7 de la base) · 02/12/2026 · INTEGRADORES
-- Para las bases que YA están creadas. Se corre una sola vez; se puede repetir sin problema.
--
-- 1. Ya no existe el Perito Administrador (PERITAJES_PERITO_ADMIN): Peritajes solo tiene PERITAJES_ADMIN
--    y PERITAJES_PERITO. Sus cuentas pasan a ser peritos normales (conservan casos y dictámenes).
-- 2. Copias Certificadas es una sección de Oficialía y no tiene roles propios: las cuentas con
--    COPIAS_PERSONAL o COPIAS_JUEZ (en user_Ofc) pasan a OFICIALIA_PERSONAL.
-- 3. Se asegura que existan los roles que usa el sistema (OFICIALIA_ADMIN incluido).
-- Ver docs/ARQUITECTURA.md 7.2 y 7.3.
-- ==========================================================

INSERT IGNORE INTO Rol (rol) VALUES
    ('SISTEMA_ADMIN'),
    ('OFICIALIA_ADMIN'), ('OFICIALIA_PERSONAL'), ('OFICIALIA_REVISOR'),
    ('AUDIENCIAS_ADMIN'), ('AUDIENCIAS_ABOGADO'),
    ('PERITAJES_ADMIN'), ('PERITAJES_PERITO'),
    ('SEGUNDA_ADMIN'), ('SEGUNDA_MAGISTRADO');

-- 1. Perito Administrador → Perito
UPDATE user_Per
SET id_rol = (SELECT id_rol FROM Rol WHERE rol = 'PERITAJES_PERITO')
WHERE id_rol = (SELECT id_rol FROM (SELECT id_rol FROM Rol WHERE rol = 'PERITAJES_PERITO_ADMIN') AS r);

-- 2. COPIAS_PERSONAL / COPIAS_JUEZ → OFICIALIA_PERSONAL
UPDATE user_Ofc
SET id_rol = (SELECT id_rol FROM Rol WHERE rol = 'OFICIALIA_PERSONAL')
WHERE id_rol IN (SELECT id_rol FROM (SELECT id_rol FROM Rol WHERE rol IN ('COPIAS_PERSONAL', 'COPIAS_JUEZ')) AS r);

-- Los roles que ya nadie usa
DELETE FROM Rol WHERE rol IN ('PERITAJES_PERITO_ADMIN', 'COPIAS_PERSONAL', 'COPIAS_JUEZ');
