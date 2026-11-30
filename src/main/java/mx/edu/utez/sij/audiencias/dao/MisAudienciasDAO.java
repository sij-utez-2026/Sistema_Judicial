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
                a.id_audiencia,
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
                a.fecha_hora_inicio,
                COALESCE(
                    a.estado_audiencia,
                    'PENDIENTE'
                ) AS estado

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

                AND (
                    a.id_audiencia IS NULL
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

        String sql = """
                SELECT 1
                FROM audiencia_Aud

                WHERE id_abogado_audiencia = ?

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
            ps.setObject(2, fechaHoraFin);
            ps.setObject(3, fechaHoraInicio);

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