package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.audiencias.model.DesarrolloAudiencia;
import mx.edu.utez.sij.audiencias.model.HistorialAudiencia;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HistorialAudienciasDAO {

    private final DesarrolloAudienciaDAO desarrolloDAO =
            new DesarrolloAudienciaDAO();

    public List<HistorialAudiencia> listarHistorial(
            int idAbogado) throws SQLException {

        List<HistorialAudiencia> historial =
                new ArrayList<>();

        String sql = """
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
                    a.estado_audiencia AS estado,
                    a.fecha_hora_inicio_real,
                    a.fecha_hora_fin_real,
                    a.motivo_reprogramacion,

                    e.estado AS estado_expediente,

                    CASE
                        WHEN e.estado = 'CONCLUIDA'
                            AND r.id_abogado = a.id_abogado_audiencia
                            AND a.estado_audiencia = 'CELEBRADA'

                            AND NOT EXISTS (
                                SELECT 1

                                FROM audiencia_Aud a2

                                WHERE a2.folio = a.folio
                                    AND a2.id_audiencia > a.id_audiencia
                            )

                        THEN TRUE
                        ELSE FALSE

                    END AS puede_consultar_pdf

                FROM audiencia_Aud a

                INNER JOIN demanda_Ofc d
                    ON a.folio = d.folio

                INNER JOIN expediente_Ofc e
                    ON d.folio = e.folio

                INNER JOIN materia_Ofc ma
                    ON d.id_materia = ma.id_materia

                INNER JOIN mesa_audiencia_Aud m
                    ON e.id_mesa = m.id_mesa

                INNER JOIN juzgado_Ofc j
                    ON m.clave_juzgado = j.id_juzgado

                INNER JOIN distrito_Ofc di
                    ON j.id_distrito = di.id_distrito

                INNER JOIN user_Aud u
                    ON a.id_abogado_audiencia = u.id_usuario

                LEFT JOIN persona_Ofc pd
                    ON d.id_demandante = pd.id_persona

                LEFT JOIN persona_Ofc pr
                    ON d.id_demandado = pr.id_persona

                LEFT JOIN resolucion_demanda_Aud r
                    ON a.folio = r.folio

                WHERE a.id_abogado_audiencia = ?

                    AND a.estado_audiencia IN (
                        'CELEBRADA',
                        'SUSPENDIDA_POR_INASISTENCIA',
                        'REPROGRAMADA'
                    )

                ORDER BY
                    COALESCE(
                        a.fecha_hora_fin_real,
                        a.fecha_hora_inicio
                    ) DESC,

                    a.id_audiencia DESC
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    historial.add(
                            mapearHistorial(rs)
                    );
                }
            }
        }

        return historial;
    }

    public DesarrolloAudiencia buscarDetalles(
            int idAudiencia,
            int idAbogado) throws SQLException {

        String sql = """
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
                    a.estado_audiencia AS estado,
                    a.fecha_hora_inicio_real,
                    a.fecha_hora_fin_real,
                    a.declaracion_demandante,
                    a.declaracion_demandado,
                    a.declaracion_rep_legales,
                    a.acta_audiencia,
                    a.motivo_reprogramacion

                FROM audiencia_Aud a

                INNER JOIN demanda_Ofc d
                    ON a.folio = d.folio

                INNER JOIN expediente_Ofc e
                    ON d.folio = e.folio

                INNER JOIN materia_Ofc ma
                    ON d.id_materia = ma.id_materia

                INNER JOIN mesa_audiencia_Aud m
                    ON e.id_mesa = m.id_mesa

                INNER JOIN juzgado_Ofc j
                    ON m.clave_juzgado = j.id_juzgado

                INNER JOIN distrito_Ofc di
                    ON j.id_distrito = di.id_distrito

                INNER JOIN user_Aud u
                    ON a.id_abogado_audiencia = u.id_usuario

                LEFT JOIN persona_Ofc pd
                    ON d.id_demandante = pd.id_persona

                LEFT JOIN persona_Ofc pr
                    ON d.id_demandado = pr.id_persona

                WHERE a.id_audiencia = ?
                    AND a.id_abogado_audiencia = ?

                    AND a.estado_audiencia IN (
                        'CELEBRADA',
                        'SUSPENDIDA_POR_INASISTENCIA',
                        'REPROGRAMADA'
                    )
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);
            ps.setInt(2, idAbogado);

            DesarrolloAudiencia desarrollo;

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                desarrollo = mapearDesarrollo(rs);
            }

            desarrollo.setParticipantes(
                    desarrolloDAO.listarParticipantes(
                            con,
                            idAudiencia
                    )
            );

            return desarrollo;
        }
    }

    private HistorialAudiencia mapearHistorial(
            ResultSet rs) throws SQLException {

        HistorialAudiencia historial =
                new HistorialAudiencia();

        historial.setAudiencia(
                mapearAudiencia(rs)
        );

        historial.setEstadoExpediente(
                rs.getString("estado_expediente")
        );

        historial.setFechaHoraInicioReal(
                rs.getObject(
                        "fecha_hora_inicio_real",
                        LocalDateTime.class
                )
        );

        historial.setFechaHoraFinReal(
                rs.getObject(
                        "fecha_hora_fin_real",
                        LocalDateTime.class
                )
        );

        historial.setMotivoReprogramacion(
                rs.getString("motivo_reprogramacion")
        );

        historial.setPuedeConsultarPdf(
                rs.getBoolean("puede_consultar_pdf")
        );

        return historial;
    }

    private AudienciaRecibida mapearAudiencia(
            ResultSet rs) throws SQLException {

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

    private DesarrolloAudiencia mapearDesarrollo(
            ResultSet rs) throws SQLException {

        DesarrolloAudiencia desarrollo =
                new DesarrolloAudiencia();

        desarrollo.setAudiencia(
                mapearAudiencia(rs)
        );

        desarrollo.setFechaHoraInicioReal(
                rs.getObject(
                        "fecha_hora_inicio_real",
                        LocalDateTime.class
                )
        );

        desarrollo.setFechaHoraFinReal(
                rs.getObject(
                        "fecha_hora_fin_real",
                        LocalDateTime.class
                )
        );

        desarrollo.setDeclaracionDemandante(
                rs.getString("declaracion_demandante")
        );

        desarrollo.setDeclaracionDemandado(
                rs.getString("declaracion_demandado")
        );

        desarrollo.setDeclaracionRepresentantes(
                rs.getString("declaracion_rep_legales")
        );

        desarrollo.setActaAudiencia(
                rs.getString("acta_audiencia")
        );

        desarrollo.setMotivoReprogramacion(
                rs.getString("motivo_reprogramacion")
        );

        return desarrollo;
    }
}