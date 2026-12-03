package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.audiencias.model.DesarrolloAudiencia;
import mx.edu.utez.sij.audiencias.model.ParticipanteAudiencia;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DesarrolloAudienciaDAO {

    public DesarrolloAudiencia buscarPorId(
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
                    AND m.id_abogado_asignado = ?
                    AND a.estado_audiencia = 'EN_PROCESO'
                    AND e.estado = 'ACTIVA'
                    AND m.estado = 'ACTIVO'
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);
            ps.setInt(2, idAbogado);
            ps.setInt(3, idAbogado);

            DesarrolloAudiencia desarrollo;

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                desarrollo = mapearDesarrollo(rs);
            }

            desarrollo.setParticipantes(
                    listarParticipantes(con, idAudiencia)
            );

            return desarrollo;
        }
    }

    public boolean bloquearAudiencia(
            Connection con,
            int idAudiencia,
            int idAbogado) throws SQLException {

        String sql = """
                SELECT a.id_audiencia

                FROM audiencia_Aud a

                INNER JOIN expediente_Ofc e
                    ON a.folio = e.folio

                INNER JOIN mesa_audiencia_Aud m
                    ON e.id_mesa = m.id_mesa

                WHERE a.id_audiencia = ?
                    AND a.id_abogado_audiencia = ?
                    AND m.id_abogado_asignado = ?
                    AND a.estado_audiencia = 'EN_PROCESO'
                    AND e.estado = 'ACTIVA'
                    AND m.estado = 'ACTIVO'

                FOR UPDATE
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);
            ps.setInt(2, idAbogado);
            ps.setInt(3, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public List<ParticipanteAudiencia> listarParticipantes(
            Connection con,
            int idAudiencia) throws SQLException {

        List<ParticipanteAudiencia> participantes =
                new ArrayList<>();

        String sql = """
                SELECT
                    id_participante,
                    id_audiencia,
                    nombre,
                    apellido_paterno,
                    apellido_materno,
                    rol_participante,
                    asistencia,
                    motivo_ausencia,
                    es_obligatorio

                FROM participante_audiencia_Aud

                WHERE id_audiencia = ?

                ORDER BY
                    CASE rol_participante
                        WHEN 'DEMANDANTE' THEN 1
                        WHEN 'DEMANDADO' THEN 2
                        WHEN 'REP_LEGAL' THEN 3
                        WHEN 'PERITO' THEN 4
                        WHEN 'TESTIGO' THEN 5
                        ELSE 6
                    END,
                    id_participante
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    participantes.add(
                            mapearParticipante(rs)
                    );
                }
            }
        }

        return participantes;
    }

    public void registrarParticipantesIniciales(
            Connection con,
            int idAudiencia) throws SQLException {

        String sqlDemandante = """
                INSERT INTO participante_audiencia_Aud (
                    id_audiencia,
                    nombre,
                    apellido_paterno,
                    apellido_materno,
                    rol_participante,
                    asistencia,
                    motivo_ausencia,
                    es_obligatorio
                )

                SELECT
                    a.id_audiencia,
                    p.nombre,
                    COALESCE(p.apellido_paterno, ''),
                    p.apellido_materno,
                    'DEMANDANTE',
                    NULL,
                    NULL,
                    TRUE

                FROM audiencia_Aud a

                INNER JOIN demanda_Ofc d
                    ON a.folio = d.folio

                INNER JOIN persona_Ofc p
                    ON d.id_demandante = p.id_persona

                WHERE a.id_audiencia = ?

                    AND NOT EXISTS (
                        SELECT 1

                        FROM participante_audiencia_Aud pa

                        WHERE pa.id_audiencia = a.id_audiencia
                            AND pa.rol_participante = 'DEMANDANTE'
                    )
                """;

        String sqlDemandado = """
                INSERT INTO participante_audiencia_Aud (
                    id_audiencia,
                    nombre,
                    apellido_paterno,
                    apellido_materno,
                    rol_participante,
                    asistencia,
                    motivo_ausencia,
                    es_obligatorio
                )

                SELECT
                    a.id_audiencia,
                    p.nombre,
                    COALESCE(p.apellido_paterno, ''),
                    p.apellido_materno,
                    'DEMANDADO',
                    NULL,
                    NULL,
                    TRUE

                FROM audiencia_Aud a

                INNER JOIN demanda_Ofc d
                    ON a.folio = d.folio

                INNER JOIN persona_Ofc p
                    ON d.id_demandado = p.id_persona

                WHERE a.id_audiencia = ?

                    AND NOT EXISTS (
                        SELECT 1

                        FROM participante_audiencia_Aud pa

                        WHERE pa.id_audiencia = a.id_audiencia
                            AND pa.rol_participante = 'DEMANDADO'
                    )
                """;

        try (PreparedStatement ps =
                     con.prepareStatement(sqlDemandante)) {

            ps.setInt(1, idAudiencia);
            ps.executeUpdate();
        }

        try (PreparedStatement ps =
                     con.prepareStatement(sqlDemandado)) {

            ps.setInt(1, idAudiencia);
            ps.executeUpdate();
        }
    }

    public int registrarParticipante(
            Connection con,
            ParticipanteAudiencia participante)
            throws SQLException {

        String sql = """
                INSERT INTO participante_audiencia_Aud (
                    id_audiencia,
                    nombre,
                    apellido_paterno,
                    apellido_materno,
                    rol_participante,
                    asistencia,
                    motivo_ausencia,
                    es_obligatorio
                )

                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(
                    1,
                    participante.getIdAudiencia()
            );

            ps.setString(
                    2,
                    participante.getNombre()
            );

            ps.setString(
                    3,
                    participante.getApellidoPaterno()
            );

            ps.setString(
                    4,
                    participante.getApellidoMaterno()
            );

            ps.setString(
                    5,
                    participante.getRolParticipante()
            );

            if (participante.getAsistencia() == null) {

                ps.setNull(6, Types.BOOLEAN);

            } else {

                ps.setBoolean(
                        6,
                        participante.getAsistencia()
                );
            }

            ps.setString(
                    7,
                    participante.getMotivoAusencia()
            );

            ps.setBoolean(
                    8,
                    participante.isObligatorio()
            );

            if (ps.executeUpdate() == 0) {

                throw new SQLException(
                        "No fue posible registrar al participante."
                );
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {

                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException(
                "No se obtuvo el identificador del participante."
        );
    }

    public boolean actualizarAsistencia(
            Connection con,
            int idParticipante,
            int idAudiencia,
            Boolean asistencia,
            String motivoAusencia) throws SQLException {

        String sql = """
                UPDATE participante_audiencia_Aud

                SET asistencia = ?,
                    motivo_ausencia = ?

                WHERE id_participante = ?
                    AND id_audiencia = ?
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            if (asistencia == null) {

                ps.setNull(1, Types.BOOLEAN);

            } else {

                ps.setBoolean(1, asistencia);
            }

            ps.setString(2, motivoAusencia);
            ps.setInt(3, idParticipante);
            ps.setInt(4, idAudiencia);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean guardarActa(
            Connection con,
            int idAudiencia,
            int idAbogado,
            String declaracionDemandante,
            String declaracionDemandado,
            String declaracionRepresentantes,
            String actaAudiencia) throws SQLException {

        String sql = """
                UPDATE audiencia_Aud

                SET acta_audiencia = ?

                WHERE id_audiencia = ?
                    AND id_abogado_audiencia = ?
                    AND estado_audiencia = 'EN_PROCESO'
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, actaAudiencia);
            ps.setInt(2, idAudiencia);
            ps.setInt(3, idAbogado);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean tieneParticipantesObligatoriosAusentes(
            Connection con,
            int idAudiencia) throws SQLException {

        String sql = """
                SELECT 1

                FROM participante_audiencia_Aud

                WHERE id_audiencia = ?
                    AND es_obligatorio = TRUE
                    AND asistencia = FALSE

                LIMIT 1
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public boolean tieneAsistenciasPendientes(
            Connection con,
            int idAudiencia) throws SQLException {

        String sql = """
                SELECT 1

                FROM participante_audiencia_Aud

                WHERE id_audiencia = ?
                    AND asistencia IS NULL

                LIMIT 1
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    private DesarrolloAudiencia mapearDesarrollo(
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

        DesarrolloAudiencia desarrollo =
                new DesarrolloAudiencia();

        desarrollo.setAudiencia(audiencia);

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

    private ParticipanteAudiencia mapearParticipante(
            ResultSet rs) throws SQLException {

        ParticipanteAudiencia participante =
                new ParticipanteAudiencia();

        participante.setIdParticipante(
                rs.getInt("id_participante")
        );

        participante.setIdAudiencia(
                rs.getInt("id_audiencia")
        );

        participante.setNombre(
                rs.getString("nombre")
        );

        participante.setApellidoPaterno(
                rs.getString("apellido_paterno")
        );

        participante.setApellidoMaterno(
                rs.getString("apellido_materno")
        );

        participante.setRolParticipante(
                rs.getString("rol_participante")
        );

        boolean asistencia =
                rs.getBoolean("asistencia");

        participante.setAsistencia(
                rs.wasNull() ? null : asistencia
        );

        participante.setMotivoAusencia(
                rs.getString("motivo_ausencia")
        );

        participante.setObligatorio(
                rs.getBoolean("es_obligatorio")
        );

        return participante;
    }

    public boolean suspenderAudiencia(
            Connection con,
            int idAudiencia,
            int idAbogado,
            String motivo,
            LocalDateTime fechaHoraFinReal)
            throws SQLException {

        String sql = """
                UPDATE audiencia_Aud

                SET estado_audiencia =
                        'SUSPENDIDA_POR_INASISTENCIA',
                    motivo_reprogramacion = ?,
                    fecha_hora_fin_real = ?

                WHERE id_audiencia = ?
                    AND id_abogado_audiencia = ?
                    AND estado_audiencia = 'EN_PROCESO'
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, motivo);

            ps.setTimestamp(
                    2,
                    Timestamp.valueOf(fechaHoraFinReal)
            );

            ps.setInt(3, idAudiencia);
            ps.setInt(4, idAbogado);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean existeSolicitudPerito(
            Connection con,
            int idAudiencia) throws SQLException {

        String sql = """
                SELECT 1

                FROM solicitud_perito_Aud s

                INNER JOIN audiencia_Aud a
                    ON s.folio = a.folio

                INNER JOIN demanda_Ofc d
                    ON a.folio = d.folio

                LEFT JOIN peritaje_Per p
                    ON s.id_solicitud_perito =
                        p.id_solicitud_perito

                WHERE a.id_audiencia = ?
                    AND s.clave_materia = d.id_materia

                    AND (
                        p.id_peritaje IS NULL

                        OR p.estado_peritaje IN (
                            'Pendiente de Asignación',
                            'Asignado',
                            'En Proceso'
                        )
                    )

                LIMIT 1
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public int solicitarPerito(
            Connection con,
            int idAudiencia,
            int idAbogado) throws SQLException {

        String sql = """
                INSERT INTO solicitud_perito_Aud (
                    folio,
                    clave_materia
                )

                SELECT
                    a.folio,
                    d.id_materia

                FROM audiencia_Aud a

                INNER JOIN demanda_Ofc d
                    ON a.folio = d.folio

                WHERE a.id_audiencia = ?
                    AND a.id_abogado_audiencia = ?
                    AND a.estado_audiencia = 'EN_PROCESO'
                """;

        try (PreparedStatement ps = con.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, idAudiencia);
            ps.setInt(2, idAbogado);

            if (ps.executeUpdate() == 0) {

                throw new SQLException(
                        "No fue posible registrar la solicitud."
                );
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {

                    return rs.getInt(1);
                }

                throw new SQLException(
                        "No se obtuvo el ID de la solicitud."
                );
            }
        }
    }

    public String consultarEstadoSolicitudPerito(
            Connection con,
            int idAudiencia) throws SQLException {

        String sql = """
                SELECT
                    COALESCE(
                        p.estado_peritaje,
                        'Solicitud enviada'
                    ) AS estado

                FROM solicitud_perito_Aud s

                INNER JOIN audiencia_Aud a
                    ON s.folio = a.folio

                INNER JOIN demanda_Ofc d
                    ON a.folio = d.folio

                LEFT JOIN peritaje_Per p
                    ON s.id_solicitud_perito =
                        p.id_solicitud_perito

                WHERE a.id_audiencia = ?
                    AND s.clave_materia = d.id_materia

                ORDER BY s.id_solicitud_perito DESC

                LIMIT 1
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? rs.getString("estado")
                        : null;
            }
        }
    }

    public boolean tieneActaGuardada(
            Connection con,
            int idAudiencia) throws SQLException {

        String sql = """
                SELECT acta_audiencia

                FROM audiencia_Aud

                WHERE id_audiencia = ?
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String acta =
                            rs.getString("acta_audiencia");

                    return acta != null
                            && !acta.replace("<!--ACTA_HTML_V1-->", "")
                            .replaceAll("<[^<>]*>", "")
                            .replace("&nbsp;", " ")
                            .replace('\u00a0', ' ').isBlank();
                }

                return false;
            }
        }
    }

    public boolean finalizarAudiencia(
            Connection con,
            int idAudiencia,
            int idAbogado,
            LocalDateTime fechaHoraFinReal)
            throws SQLException {

        String sql = """
                UPDATE audiencia_Aud

                SET estado_audiencia = 'CELEBRADA',
                    fecha_hora_fin_real = ?

                WHERE id_audiencia = ?
                    AND id_abogado_audiencia = ?
                    AND estado_audiencia = 'EN_PROCESO'
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(
                    1,
                    Timestamp.valueOf(fechaHoraFinReal)
            );

            ps.setInt(2, idAudiencia);
            ps.setInt(3, idAbogado);

            return ps.executeUpdate() > 0;
        }
    }

    public String obtenerFolioAudiencia(
            Connection con,
            int idAudiencia,
            int idAbogado) throws SQLException {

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
                    AND a.estado_audiencia = 'EN_PROCESO'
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

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);
            ps.setInt(2, idAbogado);
            ps.setInt(3, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? rs.getString("folio")
                        : null;
            }
        }
    }

    public boolean registrarResolucion(
            Connection con,
            String folio,
            int idAbogado,
            String resolucion,
            String sentido) throws SQLException {

        String sql = """
                INSERT INTO resolucion_demanda_Aud (
                    folio,
                    id_abogado,
                    resolucion,
                    sentido
                )

                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, folio);
            ps.setInt(2, idAbogado);
            ps.setString(3, resolucion);
            ps.setString(4, sentido);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean concluirExpediente(
            Connection con,
            String folio) throws SQLException {

        String sql = """
                UPDATE expediente_Ofc

                SET estado = 'CONCLUIDA'

                WHERE folio = ?
                    AND estado = 'ACTIVA'
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, folio);

            return ps.executeUpdate() > 0;
        }
    }

    public String obtenerFolioParaPdf(
            Connection con,
            int idAudiencia,
            int idAbogado) throws SQLException {

        String sql = """
            SELECT a.folio

            FROM audiencia_Aud a

            INNER JOIN expediente_Ofc e
                ON a.folio = e.folio

            INNER JOIN resolucion_demanda_Aud r
                ON a.folio = r.folio

            WHERE a.id_audiencia = ?
                AND r.id_abogado = ?
                AND e.estado = 'CONCLUIDA'
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAudiencia);
            ps.setInt(2, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? rs.getString("folio")
                        : null;
            }
        }
    }

    public List<DesarrolloAudiencia> listarAudienciasExpediente(
            Connection con,
            String folio,
            int idAbogado) throws SQLException {

        List<DesarrolloAudiencia> audiencias = new ArrayList<>();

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

            INNER JOIN resolucion_demanda_Aud r
                ON a.folio = r.folio

            LEFT JOIN persona_Ofc pd
                ON d.id_demandante = pd.id_persona

            LEFT JOIN persona_Ofc pr
                ON d.id_demandado = pr.id_persona

            WHERE a.folio = ?
                AND r.id_abogado = ?
                AND e.estado = 'CONCLUIDA'

            ORDER BY a.fecha_hora_inicio ASC,
                     a.id_audiencia ASC
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, folio);
            ps.setInt(2, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    audiencias.add(
                            mapearDesarrollo(rs)
                    );
                }
            }
        }

        for (DesarrolloAudiencia desarrollo : audiencias) {

            desarrollo.setParticipantes(
                    listarParticipantes(
                            con,
                            desarrollo.getAudiencia().getIdAudiencia()
                    )
            );
        }

        return audiencias;
    }

    public java.util.Map<String, String> obtenerResolucionExpediente(
            Connection con,
            String folio,
            int idAbogado) throws SQLException {

        java.util.Map<String, String> resolucion =
                new java.util.LinkedHashMap<>();

        String sql = """
            SELECT
                r.id_resolucion,
                r.folio,
                r.resolucion,
                r.sentido,
                r.fecha_resolucion,

                CONCAT_WS(' ',
                    u.nombre,
                    u.apellido_paterno,
                    u.apellido_materno
                ) AS abogado

            FROM resolucion_demanda_Aud r

            INNER JOIN user_Aud u
                ON r.id_abogado = u.id_usuario

            INNER JOIN expediente_Ofc e
                ON r.folio = e.folio

            WHERE r.folio = ?
                AND r.id_abogado = ?
                AND e.estado = 'CONCLUIDA'
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, folio);
            ps.setInt(2, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    resolucion.put(
                            "idResolucion",
                            rs.getString("id_resolucion")
                    );

                    resolucion.put(
                            "folio",
                            rs.getString("folio")
                    );

                    resolucion.put(
                            "resolucion",
                            rs.getString("resolucion")
                    );

                    resolucion.put(
                            "sentido",
                            rs.getString("sentido")
                    );

                    resolucion.put(
                            "fechaResolucion",
                            rs.getString("fecha_resolucion")
                    );

                    resolucion.put(
                            "abogado",
                            rs.getString("abogado")
                    );
                }
            }
        }

        return resolucion;
    }

    public List<java.util.Map<String, String>> listarPeritajesExpediente(
            Connection con,
            String folio,
            int idAbogado) throws SQLException {

        List<java.util.Map<String, String>> solicitudes =
                new ArrayList<>();

        String sql = """
            SELECT
                s.id_solicitud_perito,
                s.folio,
                ma.nombre AS materia,

                COALESCE(
                    p.estado_peritaje,
                    'Solicitud enviada'
                ) AS estado,

                p.fecha_creacion,
                p.fecha_apertura,
                p.fecha_entrega,
                p.fecha_cancelacion,
                d.contenido_texto AS dictamen

            FROM solicitud_perito_Aud s

            INNER JOIN materia_Ofc ma
                ON s.clave_materia = ma.id_materia

            INNER JOIN resolucion_demanda_Aud r
                ON s.folio = r.folio

            INNER JOIN expediente_Ofc e
                ON s.folio = e.folio

            LEFT JOIN peritaje_Per p
                ON s.id_solicitud_perito =
                    p.id_solicitud_perito

            LEFT JOIN dictamen_Per d
                ON p.id_peritaje = d.id_peritaje
                AND d.es_finalizado = TRUE
                AND p.estado_peritaje = 'Dictamen Entregado'

            WHERE s.folio = ?
                AND r.id_abogado = ?
                AND e.estado = 'CONCLUIDA'

            ORDER BY s.id_solicitud_perito ASC
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, folio);
            ps.setInt(2, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    java.util.Map<String, String> solicitud =
                            new java.util.LinkedHashMap<>();

                    solicitud.put(
                            "idSolicitud",
                            rs.getString("id_solicitud_perito")
                    );

                    solicitud.put(
                            "folio",
                            rs.getString("folio")
                    );

                    solicitud.put(
                            "materia",
                            rs.getString("materia")
                    );

                    solicitud.put(
                            "estado",
                            rs.getString("estado")
                    );

                    solicitud.put(
                            "fechaCreacion",
                            rs.getString("fecha_creacion")
                    );

                    solicitud.put(
                            "fechaApertura",
                            rs.getString("fecha_apertura")
                    );

                    solicitud.put(
                            "fechaEntrega",
                            rs.getString("fecha_entrega")
                    );

                    solicitud.put(
                            "fechaCancelacion",
                            rs.getString("fecha_cancelacion")
                    );

                    solicitud.put("dictamen", rs.getString("dictamen"));
                    solicitudes.add(solicitud);
                }
            }
        }

        return solicitudes;
    }

    public List<DesarrolloAudiencia> listarAudienciasVistaPrevia(
            Connection con,
            String folio,
            int idAbogado) throws SQLException {

        List<DesarrolloAudiencia> audiencias = new ArrayList<>();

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

            WHERE a.folio = ?
                AND m.id_abogado_asignado = ?
                AND e.estado = 'ACTIVA'
                AND m.estado = 'ACTIVO'

            ORDER BY a.fecha_hora_inicio ASC,
                     a.id_audiencia ASC
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, folio);
            ps.setInt(2, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    audiencias.add(
                            mapearDesarrollo(rs)
                    );
                }
            }
        }

        for (DesarrolloAudiencia desarrollo : audiencias) {

            desarrollo.setParticipantes(
                    listarParticipantes(
                            con,
                            desarrollo.getAudiencia().getIdAudiencia()
                    )
            );
        }

        return audiencias;
    }

    public List<java.util.Map<String, String>> listarPeritajesVistaPrevia(
            Connection con,
            String folio,
            int idAbogado) throws SQLException {

        List<java.util.Map<String, String>> solicitudes =
                new ArrayList<>();

        String sql = """
            SELECT
                s.id_solicitud_perito,
                s.folio,
                ma.nombre AS materia,

                COALESCE(
                    p.estado_peritaje,
                    'Solicitud enviada'
                ) AS estado,

                p.fecha_creacion,
                p.fecha_apertura,
                p.fecha_entrega,
                p.fecha_cancelacion,
                d.contenido_texto AS dictamen

            FROM solicitud_perito_Aud s

            INNER JOIN materia_Ofc ma
                ON s.clave_materia = ma.id_materia

            INNER JOIN expediente_Ofc e
                ON s.folio = e.folio

            INNER JOIN mesa_audiencia_Aud m
                ON e.id_mesa = m.id_mesa

            LEFT JOIN peritaje_Per p
                ON s.id_solicitud_perito =
                    p.id_solicitud_perito

            LEFT JOIN dictamen_Per d
                ON p.id_peritaje = d.id_peritaje
                AND d.es_finalizado = TRUE
                AND p.estado_peritaje = 'Dictamen Entregado'

            WHERE s.folio = ?
                AND m.id_abogado_asignado = ?
                AND e.estado = 'ACTIVA'
                AND m.estado = 'ACTIVO'

            ORDER BY s.id_solicitud_perito ASC
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, folio);
            ps.setInt(2, idAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    java.util.Map<String, String> solicitud =
                            new java.util.LinkedHashMap<>();

                    solicitud.put(
                            "idSolicitud",
                            rs.getString("id_solicitud_perito")
                    );

                    solicitud.put(
                            "folio",
                            rs.getString("folio")
                    );

                    solicitud.put(
                            "materia",
                            rs.getString("materia")
                    );

                    solicitud.put(
                            "estado",
                            rs.getString("estado")
                    );

                    solicitud.put(
                            "fechaCreacion",
                            rs.getString("fecha_creacion")
                    );

                    solicitud.put(
                            "fechaApertura",
                            rs.getString("fecha_apertura")
                    );

                    solicitud.put(
                            "fechaEntrega",
                            rs.getString("fecha_entrega")
                    );

                    solicitud.put(
                            "fechaCancelacion",
                            rs.getString("fecha_cancelacion")
                    );

                    solicitud.put("dictamen", rs.getString("dictamen"));
                    solicitudes.add(solicitud);
                }
            }
        }

        return solicitudes;
    }
}
