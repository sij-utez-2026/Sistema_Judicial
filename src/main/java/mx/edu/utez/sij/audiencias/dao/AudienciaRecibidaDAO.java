package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AudienciaRecibidaDAO {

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
            """;

    public List<AudienciaRecibida> listar()
            throws SQLException {

        List<AudienciaRecibida> audiencias =
                new ArrayList<>();

        String sql = CONSULTA +
                " ORDER BY d.fecha_recepcion DESC";

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                audiencias.add(mapearAudiencia(rs));
            }
        }

        return audiencias;
    }

    public List<AudienciaRecibida> listarPorJuzgado(
            int claveJuzgado)
            throws SQLException {

        List<AudienciaRecibida> audiencias =
                new ArrayList<>();

        String sql = CONSULTA +
                " WHERE m.clave_juzgado = ?" +
                " ORDER BY d.fecha_recepcion DESC";

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, claveJuzgado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    audiencias.add(mapearAudiencia(rs));
                }
            }
        }

        return audiencias;
    }

    public AudienciaRecibida buscarPorExpediente(
            String numExpediente)
            throws SQLException {

        String sql = CONSULTA +
                " WHERE e.num_expediente = ?";

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, numExpediente);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapearAudiencia(rs);
                }
            }
        }

        return null;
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