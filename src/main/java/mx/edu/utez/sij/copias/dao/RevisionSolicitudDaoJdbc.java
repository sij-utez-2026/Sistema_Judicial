package mx.edu.utez.sij.copias.dao;

import mx.edu.utez.sij.copias.model.RevisionSolicitud;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Implementación JDBC de {@link RevisionSolicitudDao} contra {@code sistema_judicial.revision_solicitud_Cop}.
 *
 * Tanto aprobar como rechazar ejecutan {@code UPDATE solicitud_copia_Cop} e
 * {@code INSERT INTO revision_solicitud_Cop} en una sola conexión con {@code setAutoCommit(false)}
 * para garantizar consistencia transaccional (docs/ARQUITECTURA.md, sección 11).
 */
public class RevisionSolicitudDaoJdbc implements RevisionSolicitudDao {

    @Override
    public RevisionSolicitud registrarAprobacion(Long solicitudId, Long revisorId, LocalDateTime fecha) {
        return registrar(solicitudId, revisorId, fecha, RevisionSolicitud.RESULTADO_APROBADA, null);
    }

    @Override
    public RevisionSolicitud registrarRechazo(Long solicitudId, Long revisorId, LocalDateTime fecha, String motivo) {
        return registrar(solicitudId, revisorId, fecha, RevisionSolicitud.RESULTADO_RECHAZADA, motivo);
    }

    @Override
    public Optional<RevisionSolicitud> findUltimaPorSolicitud(Long solicitudId) {
        if (solicitudId == null) {
            return Optional.empty();
        }
        String sql = "SELECT r.id_revision, r.id_solicitud, r.id_usuario_revisor, r.fecha_revision,"
                + " r.resultado, r.motivo_rechazo,"
                + " CONCAT_WS(' ', u.nombre, u.apellido_paterno, u.apellido_materno) AS revisor_nombre"
                + " FROM revision_solicitud_Cop r"
                + " LEFT JOIN user_Ofc u ON u.id_usuario = r.id_usuario_revisor"
                + " WHERE r.id_solicitud = ?"
                + " ORDER BY r.id_revision DESC"
                + " LIMIT 1";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, solicitudId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo consultar la revisión de la solicitud", e);
        }
    }

    private RevisionSolicitud registrar(Long solicitudId, Long revisorId, LocalDateTime fecha,
                                        String resultado, String motivo) {
        String sqlActualizar = "UPDATE solicitud_copia_Cop SET estado_solicitud = ?"
                + " WHERE id_solicitud = ? AND estado_solicitud = 'EN_REVISION'";
        String sqlInsertar = "INSERT INTO revision_solicitud_Cop ("
                + " id_solicitud, id_usuario_revisor, fecha_revision, resultado, motivo_rechazo"
                + ") VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                int filas;
                try (PreparedStatement ps = con.prepareStatement(sqlActualizar)) {
                    ps.setString(1, resultado);
                    ps.setLong(2, solicitudId);
                    filas = ps.executeUpdate();
                }
                if (filas == 0) {
                    con.rollback();
                    throw new ReglaNegocioException("La solicitud ya no está en espera de validación");
                }
                long revisionId = 0;
                try (PreparedStatement ps = con.prepareStatement(sqlInsertar, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, solicitudId);
                    ps.setLong(2, revisorId);
                    ps.setObject(3, fecha);
                    ps.setString(4, resultado);
                    if (motivo == null) {
                        ps.setNull(5, Types.VARCHAR);
                    } else {
                        ps.setString(5, motivo);
                    }
                    ps.executeUpdate();
                    try (ResultSet llaves = ps.getGeneratedKeys()) {
                        if (llaves.next()) {
                            revisionId = llaves.getLong(1);
                        }
                    }
                }
                con.commit();
                RevisionSolicitud revision = new RevisionSolicitud();
                revision.setId(revisionId);
                revision.setSolicitudId(solicitudId);
                revision.setRevisorId(revisorId);
                revision.setFechaRevision(fecha);
                revision.setResultado(resultado);
                revision.setMotivoRechazo(motivo);
                return revision;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo registrar la revisión de la solicitud", e);
        }
    }

    private RevisionSolicitud leer(ResultSet rs) throws SQLException {
        RevisionSolicitud r = new RevisionSolicitud();
        r.setId(rs.getLong("id_revision"));
        r.setSolicitudId(rs.getLong("id_solicitud"));
        r.setRevisorId(rs.getLong("id_usuario_revisor"));
        r.setRevisorNombre(JdbcCopias.textoNoVacio(rs.getString("revisor_nombre")));
        r.setFechaRevision(JdbcCopias.fechaHora(rs, "fecha_revision"));
        r.setResultado(rs.getString("resultado"));
        r.setMotivoRechazo(JdbcCopias.textoNoVacio(rs.getString("motivo_rechazo")));
        return r;
    }
}
