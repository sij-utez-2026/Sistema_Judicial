package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.DashboardAbogado;
import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DashboardAbogadoDAO {

    public DashboardAbogado obtenerResumen(int idAbogado)
            throws SQLException {

        DashboardAbogado dashboard = new DashboardAbogado();

        String sql = """
                SELECT
                    COUNT(*) AS audiencias_recibidas,

                    COUNT(CASE
                        WHEN a.id_audiencia IS NULL
                        AND e.estado = 'ACTIVA'
                        THEN 1
                    END) AS audiencias_pendientes,

                    COUNT(CASE
                        WHEN a.estado_audiencia = 'PROGRAMADA'
                        AND a.id_abogado_audiencia = ?
                        THEN 1
                    END) AS audiencias_programadas,

                    COUNT(CASE
                        WHEN a.estado_audiencia = 'CELEBRADA'
                        AND a.id_abogado_audiencia = ?
                        THEN 1
                    END) AS audiencias_celebradas

                FROM expediente_Ofc e

                INNER JOIN mesa_audiencia_Aud m
                    ON e.id_mesa = m.id_mesa

                LEFT JOIN audiencia_Aud a
                    ON a.id_audiencia = (
                        SELECT MAX(a2.id_audiencia)
                        FROM audiencia_Aud a2
                        WHERE a2.folio = e.folio
                    )

                WHERE m.id_abogado_asignado = ?
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAbogado);
            ps.setInt(2, idAbogado);
            ps.setInt(3, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    dashboard.setAudienciasRecibidas(
                            rs.getLong("audiencias_recibidas")
                    );

                    dashboard.setAudienciasPendientes(
                            rs.getLong("audiencias_pendientes")
                    );

                    dashboard.setAudienciasProgramadas(
                            rs.getLong("audiencias_programadas")
                    );

                    dashboard.setAudienciasCelebradas(
                            rs.getLong("audiencias_celebradas")
                    );
                }
            }
        }

        return dashboard;
    }

    public List<AudienciaRecibida> listarProximasAudiencias(
            int idAbogado)
            throws SQLException {

        List<AudienciaRecibida> audiencias =
                new ArrayList<>();

        String sql = """
                SELECT
                    a.id_audiencia,
                    d.folio,
                    e.num_expediente,
                    ma.nombre AS materia,
                    m.nombre_mesa AS mesa,
                    j.nombre AS juzgado,
                    di.nombre AS distrito,
                    a.fecha_hora_inicio,
                    a.estado_audiencia AS estado

                FROM audiencia_Aud a

                INNER JOIN demanda_Ofc d
                    ON a.folio = d.folio

                INNER JOIN expediente_Ofc e
                    ON d.folio = e.folio

                INNER JOIN mesa_audiencia_Aud m
                    ON e.id_mesa = m.id_mesa

                INNER JOIN materia_Ofc ma
                    ON d.id_materia = ma.id_materia

                INNER JOIN juzgado_Ofc j
                    ON m.clave_juzgado = j.id_juzgado

                INNER JOIN distrito_Ofc di
                    ON j.id_distrito = di.id_distrito

                WHERE a.id_abogado_audiencia = ?
                    AND m.id_abogado_asignado = ?
                    AND a.estado_audiencia = 'PROGRAMADA'
                    AND e.estado = 'ACTIVA'
                    AND a.fecha_hora_inicio >= CURRENT_TIMESTAMP
                    AND a.id_audiencia = (
                        SELECT MAX(a2.id_audiencia)
                        FROM audiencia_Aud a2
                        WHERE a2.folio = a.folio
                    )

                ORDER BY a.fecha_hora_inicio ASC

                LIMIT 5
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

    private AudienciaRecibida mapearAudiencia(ResultSet rs)
            throws SQLException {

        AudienciaRecibida audiencia =
                new AudienciaRecibida();

        audiencia.setIdAudiencia(
                rs.getInt("id_audiencia")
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

        audiencia.setJuzgado(
                rs.getString("juzgado")
        );

        audiencia.setDistrito(
                rs.getString("distrito")
        );

        audiencia.setFechaHoraInicio(
                rs.getObject(
                        "fecha_hora_inicio",
                        LocalDateTime.class
                )
        );

        audiencia.setEstado(
                rs.getString("estado")
        );

        return audiencia;
    }
}