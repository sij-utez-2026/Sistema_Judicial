package mx.edu.utez.sij.copias.dao;

import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.RevisionSolicitud;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Optional;

/** Implementación en memoria de {@link RevisionSolicitudDao} para pruebas unitarias (sin conexión a MySQL). */
public class RevisionSolicitudDaoMemoria extends DaoMemoria<RevisionSolicitud> implements RevisionSolicitudDao {

    private final SolicitudCopiaDaoMemoria solicitudDao;

    public RevisionSolicitudDaoMemoria(SolicitudCopiaDaoMemoria solicitudDao) {
        this.solicitudDao = solicitudDao;
    }

    @Override
    protected Long idDe(RevisionSolicitud registro) {
        return registro.getId();
    }

    @Override
    protected void asignarId(RevisionSolicitud registro, Long id) {
        registro.setId(id);
    }

    @Override
    public synchronized RevisionSolicitud registrarAprobacion(Long solicitudId, Long revisorId, LocalDateTime fecha) {
        SolicitudCopia solicitud = solicitudEnEspera(solicitudId);
        solicitud.setEstado(EstadoSolicitud.APROBADO);
        solicitud.setValidadoPor(revisorId);
        solicitud.setFechaValidacion(fecha);
        solicitud.setResultadoRevision(RevisionSolicitud.RESULTADO_APROBADA);
        solicitud.setMotivoRechazo(null);
        return guardarRevision(solicitudId, revisorId, fecha, RevisionSolicitud.RESULTADO_APROBADA, null);
    }

    @Override
    public synchronized RevisionSolicitud registrarRechazo(Long solicitudId, Long revisorId, LocalDateTime fecha,
                                                           String motivo) {
        SolicitudCopia solicitud = solicitudEnEspera(solicitudId);
        solicitud.setEstado(EstadoSolicitud.CANCELADO);
        solicitud.setValidadoPor(revisorId);
        solicitud.setFechaValidacion(fecha);
        solicitud.setResultadoRevision(RevisionSolicitud.RESULTADO_RECHAZADA);
        solicitud.setMotivoRechazo(motivo);
        return guardarRevision(solicitudId, revisorId, fecha, RevisionSolicitud.RESULTADO_RECHAZADA, motivo);
    }

    @Override
    public Optional<RevisionSolicitud> findUltimaPorSolicitud(Long solicitudId) {
        return filtrar(r -> r.getSolicitudId().equals(solicitudId)).stream()
                .max(Comparator.comparing(RevisionSolicitud::getId));
    }

    private SolicitudCopia solicitudEnEspera(Long solicitudId) {
        SolicitudCopia solicitud = solicitudDao.findById(solicitudId)
                .orElseThrow(() -> new ReglaNegocioException("No se encontraron registros"));
        if (solicitud.getEstado() != EstadoSolicitud.EN_ESPERA_VALIDACION) {
            throw new ReglaNegocioException("La solicitud ya no está en espera de validación");
        }
        return solicitud;
    }

    private RevisionSolicitud guardarRevision(Long solicitudId, Long revisorId, LocalDateTime fecha,
                                              String resultado, String motivo) {
        RevisionSolicitud revision = new RevisionSolicitud();
        revision.setSolicitudId(solicitudId);
        revision.setRevisorId(revisorId);
        revision.setFechaRevision(fecha);
        revision.setResultado(resultado);
        revision.setMotivoRechazo(motivo);
        return save(revision);
    }
}
