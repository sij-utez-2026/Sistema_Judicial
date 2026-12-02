
package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MisAudienciasDAO {

    private static final String CONSULTA = """
            SELECT
                CASE
                    WHEN a.estado_audiencia = 'CELEBRADA'
                        THEN NULL
                    ELSE a.id_audiencia
                END AS id_audiencia,
                d.folio,
                e.num_expediente,
                ma.nombre AS materia,
                m.nombre_mesa AS mesa,
                di.nombre AS distrito,
                j.nombre AS juzgado,
                CONCAT_WS(' ',
                    u.nombre,
                    u.apellido_paterno,
                    u.apellido_materno
                ) AS abogado,
                CONCAT_WS(' ',
                    pd.nombre,
                    pd.apellido_paterno,
                    pd.apellido_materno
                ) AS demandante,
                CONCAT_WS(' ',
                    pr.nombre,
                    pr.apellido_paterno,
                    pr.apellido_materno
                ) AS demandado,
                d.descripcion,
                d.fecha_recepcion,
                CASE
                    WHEN a.estado_audiencia = 'CELEBRADA'
                        THEN NULL
                    ELSE a.fecha_hora_inicio
                END AS fecha_hora_inicio,
                CASE
                    WHEN a.id_audiencia IS NULL
                        OR a.estado_audiencia = 'CELEBRADA'
                        THEN 'PENDIENTE'
                    ELSE a.estado_audiencia
                END AS estado

            FROM expediente_Ofc e

            INNER JOIN demanda_Ofc d
                ON e.folio = d.folio

            INNER JOIN materia_Ofc ma
                ON d.id_materia = ma.id_materia

            INNER JOIN mesa_audiencia_Aud m
                ON e.id_mesa = m.id_mesa

            INNER JOIN juzgado_Ofc j
                ON m.clave_juzgado = j.id_juzgado

            INNER JOIN distrito_Ofc di
                ON j.id_distrito = di.id_distrito

            INNER JOIN user_Aud u
                ON m.id_abogado_asignado = u.id_usuario

            LEFT JOIN persona_Ofc pd
                ON d.id_demandante = pd.id_persona

            LEFT JOIN persona_Ofc pr
                ON d.id_demandado = pr.id_persona

            LEFT JOIN audiencia_Aud a
                ON a.id_audiencia = (
                    SELECT MAX(a2.id_audiencia)
                    FROM audiencia_Aud a2
                    WHERE a2.folio = d.folio
                )

            WHERE m.id_abogado_asignado = ?

                AND e.estado = 'ACTIVA'

                AND m.estado = 'ACTIVO'

                AND (
                    a.id_audiencia IS NULL
                    OR a.estado_audiencia = 'CELEBRADA'
                    OR (
                        a.id_abogado_audiencia = ?
                        AND a.estado_audiencia IN (
                            'PROGRAMADA',
                            'EN_PROCESO',
                            'SUSPENDIDA_POR_INASISTENCIA'
                        )
                    )
                )
            """;

    public List<AudienciaRecibida> listar(int idAbogado)
            throws SQLException {

        List<AudienciaRecibida> audiencias =
                new ArrayList<>();

        String sql = CONSULTA + """
                ORDER BY
                    CASE
                        WHEN a.estado_audiencia = 'EN_PROCESO'
                            THEN 1
                        WHEN a.estado_audiencia = 'PROGRAMADA'
                            THEN 2
                        WHEN a.estado_audiencia = 'SUSPENDIDA_POR_INASISTENCIA'
                            THEN 3
                        ELSE 4
                    END,
                    a.fecha_hora_inicio ASC,
                    d.fecha_recepcion ASC
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAbogado);
            ps.setInt(2, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    audiencias.add(mapearAudiencia(rs));
                }
            }
        }

        return audiencias;
    }

    public AudienciaRecibida buscarPorExpediente(
            String numExpediente,
            int idAbogado)
            throws SQLException {

        String sql = CONSULTA +
                " AND e.num_expediente = ?";

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAbogado);
            ps.setInt(2, idAbogado);
            ps.setString(3, numExpediente);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapearAudiencia(rs);
                }
            }
        }

        return null;
    }

    public boolean bloquearAbogado(
            Connection con,
            int idAbogado)
            throws SQLException {

        String sql = """
                SELECT u.id_usuario
                FROM user_Aud u
                INNER JOIN Rol r
                    ON u.id_rol = r.id_rol
                WHERE u.id_usuario = ?
                    AND u.Status = 1
                    AND r.rol = 'AUDIENCIAS_ABOGADO'
                FOR UPDATE
                """;

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public String obtenerFolioPendiente(
            Connection con,
            String numExpediente,
            int idAbogado)
            throws SQLException {

        String sql = """
                SELECT e.folio
                FROM expediente_Ofc e

                INNER JOIN mesa_audiencia_Aud m
                    ON e.id_mesa = m.id_mesa

                WHERE e.num_expediente = ?
                    AND m.id_abogado_asignado = ?
                    AND e.estado = 'ACTIVA'
                    AND m.estado = 'ACTIVO'

                    AND NOT EXISTS (
                        SELECT 1
                        FROM audiencia_Aud a
                        WHERE a.folio = e.folio

                            AND a.id_audiencia = (
                                SELECT MAX(a2.id_audiencia)
                                FROM audiencia_Aud a2
                                WHERE a2.folio = e.folio
                            )

                            AND a.estado_audiencia <> 'CELEBRADA'
                    )

                FOR UPDATE
                """;

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, numExpediente);
            ps.setInt(2, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return rs.getString("folio");
                }
            }
        }

        return null;
    }

    public boolean existeEmpalme(
            Connection con,
            int idAbogado,
            LocalDateTime fechaHoraInicio)
            throws SQLException {

        return existeEmpalme(
                con,
                idAbogado,
                fechaHoraInicio,
                0
        );
    }

    public boolean existeEmpalme(
            Connection con,
            int idAbogado,
            LocalDateTime fechaHoraInicio,
            int idAudienciaExcluir)
            throws SQLException {

        String sql = """
            SELECT 1
            FROM audiencia_Aud

            WHERE id_abogado_audiencia = ?

                AND id_audiencia <> ?

                AND estado_audiencia IN (
                    'PROGRAMADA',
                    'EN_PROCESO'
                )

                AND fecha_hora_inicio < ?

                AND DATE_ADD(
                    fecha_hora_inicio,
                    INTERVAL 1 HOUR
                ) > ?

            LIMIT 1
            FOR UPDATE
            """;

        LocalDateTime fechaHoraFin =
                fechaHoraInicio.plusHours(1);

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, idAbogado);
            ps.setInt(2, idAudienciaExcluir);
            ps.setObject(3, fechaHoraFin);
            ps.setObject(4, fechaHoraInicio);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public int programarAudiencia(
            Connection con,
            String folio,
            LocalDateTime fechaHoraInicio,
            int idAbogado)
            throws SQLException {

        String sql = """
                INSERT INTO audiencia_Aud (
                    folio,
                    fecha_hora_inicio,
                    estado_audiencia,
                    id_abogado_audiencia
                )
                VALUES (?, ?, 'PROGRAMADA', ?)
                """;

        try (PreparedStatement ps =
                     con.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            ps.setString(1, folio);
            ps.setObject(2, fechaHoraInicio);
            ps.setInt(3, idAbogado);

            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas == 0) {

                throw new SQLException(
                        "No se pudo programar la audiencia."
                );
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {

                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException(
                "No se obtuvo el identificador de la audiencia."
        );
    }

    public boolean iniciarAudiencia(
            Connection con,
            int idAudiencia,
            int idAbogado,
            LocalDateTime fechaHoraInicioReal)
            throws SQLException {

        String sql = """
                UPDATE audiencia_Aud a

                INNER JOIN expediente_Ofc e
                    ON a.folio = e.folio

                INNER JOIN mesa_audiencia_Aud m
                    ON e.id_mesa = m.id_mesa

                SET a.estado_audiencia = 'EN_PROCESO',
                    a.fecha_hora_inicio_real = ?

                WHERE a.id_audiencia = ?
                    AND a.id_abogado_audiencia = ?
                    AND m.id_abogado_asignado = ?
                    AND a.estado_audiencia = 'PROGRAMADA'
                    AND e.estado = 'ACTIVA'
                    AND m.estado = 'ACTIVO'
                    AND a.fecha_hora_inicio <= ?
                """;

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setObject(1, fechaHoraInicioReal);
            ps.setInt(2, idAudiencia);
            ps.setInt(3, idAbogado);
            ps.setInt(4, idAbogado);
            ps.setObject(5, fechaHoraInicioReal);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean tieneAudienciaEnProceso(
            Connection con,
            int idAbogado)
            throws SQLException {

        String sql = """
                SELECT 1
                FROM audiencia_Aud

                WHERE id_abogado_audiencia = ?
                    AND estado_audiencia = 'EN_PROCESO'

                LIMIT 1
                FOR UPDATE
                """;

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public String obtenerFolioReprogramable(
            Connection con,
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        String sql = """
            SELECT a.folio
            FROM audiencia_Aud a

            INNER JOIN expediente_Ofc e
                ON a.folio = e.folio

            INNER JOIN mesa_audiencia_Aud m
                ON e.id_mesa = m.id_mesa

            WHERE a.id_audiencia = ?
                AND a.id_abogado_audiencia = ?
                AND m.id_abogado_asignado = ?
                AND a.estado_audiencia IN (
                    'PROGRAMADA',
                    'SUSPENDIDA_POR_INASISTENCIA'
                )
                AND e.estado = 'ACTIVA'
                AND m.estado = 'ACTIVO'

                AND NOT EXISTS (
                    SELECT 1
                    FROM audiencia_Aud a2
                    WHERE a2.folio = a.folio
                        AND a2.id_audiencia >
                            a.id_audiencia
                )

            FOR UPDATE
            """;

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);
            ps.setInt(2, idAbogado);
            ps.setInt(3, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return rs.getString("folio");
                }
            }
        }

        return null;
    }

    public boolean marcarComoReprogramada(
            Connection con,
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        String sql = """
            UPDATE audiencia_Aud

            SET estado_audiencia = 'REPROGRAMADA'

            WHERE id_audiencia = ?
                AND id_abogado_audiencia = ?
                AND estado_audiencia IN (
                    'PROGRAMADA',
                    'SUSPENDIDA_POR_INASISTENCIA'
                )
            """;

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);
            ps.setInt(2, idAbogado);

            return ps.executeUpdate() > 0;
        }
    }

    public int reprogramarAudiencia(
            Connection con,
            String folio,
            LocalDateTime nuevaFechaHora,
            int idAbogado,
            int idAudienciaAnterior)
            throws SQLException {

        String sql = """
                INSERT INTO audiencia_Aud (
                    folio,
                    fecha_hora_inicio,
                    estado_audiencia,
                    id_abogado_audiencia,
                    id_audiencia_anterior
                )
                VALUES (?, ?, 'PROGRAMADA', ?, ?)
                """;

        try (PreparedStatement ps =
                     con.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            ps.setString(1, folio);
            ps.setObject(2, nuevaFechaHora);
            ps.setInt(3, idAbogado);
            ps.setInt(4, idAudienciaAnterior);

            if (ps.executeUpdate() == 0) {

                throw new SQLException(
                        "No fue posible reprogramar la audiencia."
                );
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {

                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException(
                "No se obtuvo el identificador de la nueva audiencia."
        );
    }

    private AudienciaRecibida mapearAudiencia(
            ResultSet rs)
            throws SQLException {

        AudienciaRecibida audiencia =
                new AudienciaRecibida();

        audiencia.setIdAudiencia(
                rs.getObject("id_audiencia", Integer.class)
        );

        audiencia.setFolio(
                rs.getString("folio")
        );

        audiencia.setNumExpediente(
                rs.getString("num_expediente")
        );

        audiencia.setMateria(
                rs.getString("materia")
        );

        audiencia.setMesa(
                rs.getString("mesa")
        );

        audiencia.setDistrito(
                rs.getString("distrito")
        );

        audiencia.setJuzgado(
                rs.getString("juzgado")
        );

        audiencia.setAbogado(
                rs.getString("abogado")
        );

        audiencia.setDemandante(
                rs.getString("demandante")
        );

        audiencia.setDemandado(
                rs.getString("demandado")
        );

        audiencia.setDescripcion(
                rs.getString("descripcion")
        );

        audiencia.setEstado(
                rs.getString("estado")
        );

        audiencia.setFechaRecepcion(
                rs.getObject(
                        "fecha_recepcion",
                        LocalDateTime.class
                )
        );

        audiencia.setFechaHoraInicio(
                rs.getObject(
                        "fecha_hora_inicio",
                        LocalDateTime.class
                )
        );

        return audiencia;
    }
}
