package mx.edu.utez.sij.copias.dao;

import mx.edu.utez.sij.copias.model.RevisionSolicitud;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Acceso a revisiones de solicitudes privadas (tabla {@code revision_solicitud_Cop}).
 * Aprobar y rechazar insertan la revisión y actualizan {@code solicitud_copia_Cop.estado_solicitud}
 * dentro de la MISMA transacción en {@link RevisionSolicitudDaoJdbc}.
 */
public interface RevisionSolicitudDao {

    /** Registra la aprobación en {@code revision_solicitud_Cop} y cambia el estado a {@code APROBADA} atómicamente. */
    RevisionSolicitud registrarAprobacion(Long solicitudId, Long revisorId, LocalDateTime fecha);

    /** Registra el rechazo con motivo en {@code revision_solicitud_Cop} y cambia el estado a {@code RECHAZADA} atómicamente. */
    RevisionSolicitud registrarRechazo(Long solicitudId, Long revisorId, LocalDateTime fecha, String motivo);

    /** Última revisión registrada para la solicitud (vacío si es pública o aún no se revisa). */
    Optional<RevisionSolicitud> findUltimaPorSolicitud(Long solicitudId);
}
