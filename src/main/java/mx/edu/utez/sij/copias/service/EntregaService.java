package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.copias.dao.SolicitudCopiaDao;
import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.Formatos;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;

import java.util.List;

/**
 * Entrega física (RF 5.1). Después del pago hay dos caminos:
 * - la copia está disponible: se imprime y se entrega al momento → "Entregado"
 *   (actualiza {@code id_usuario_entrega}, {@code fecha_entrega} y {@code estado_solicitud = 'ENTREGADA'});
 * - no está disponible: queda "Pagado y en preparación"; cuando esté lista se avisa por correo
 *   ("Lista para recoger") y se entrega cuando el solicitante llegue.
 * Al entregar, el folio queda inhabilitado (RN-03).
 */
public class EntregaService {

    private static final List<EstadoSolicitud> PENDIENTES =
            List.of(EstadoSolicitud.PAGADO_EN_PREPARACION, EstadoSolicitud.LISTO_PARA_RECOGER);

    private final SolicitudCopiaDao solicitudDao;
    private final SolicitudCopiaService solicitudService;
    private final CorreoCopiasService correoService;

    public EntregaService(SolicitudCopiaDao solicitudDao, SolicitudCopiaService solicitudService,
                          CorreoCopiasService correoService) {
        this.solicitudDao = solicitudDao;
        this.solicitudService = solicitudService;
        this.correoService = correoService;
    }

    /** Pagadas que falta entregar, las más antiguas primero. */
    public List<SolicitudCopia> pendientes() {
        return solicitudDao.findByEstadoInOrderByFechaSolicitudAsc(PENDIENTES);
    }

    /** Avisa por correo que la copia ya está lista. Si el envío falla, no cambia el estado. */
    public SolicitudCopia avisarListaParaRecoger(Long solicitudId, Long usuarioId) {
        SolicitudCopia solicitud = pendienteDeEntrega(solicitudId);
        boolean enviado = correoService.enviarListaParaRecoger(solicitud);
        if (!enviado) {
            throw new ReglaNegocioException("No se pudo enviar el correo. Intente de nuevo");
        }
        if (solicitud.getEstado() == EstadoSolicitud.PAGADO_EN_PREPARACION) {
            solicitudDao.actualizarEstado(solicitud.getId(), EstadoSolicitud.LISTO_PARA_RECOGER);
        }
        return solicitudService.obtener(solicitud.getId());
    }

    /** Registra la entrega física de la copia impresa. {@code usuarioId}: id en {@code user_Ofc} de quien entrega. */
    public SolicitudCopia entregar(Long solicitudId, Long usuarioId) {
        SolicitudCopia solicitud = pendienteDeEntrega(solicitudId);
        solicitudDao.registrarEntrega(solicitud.getId(), usuarioId, Formatos.ahora());
        return solicitudService.obtener(solicitud.getId());
    }

    private SolicitudCopia pendienteDeEntrega(Long solicitudId) {
        SolicitudCopia solicitud = solicitudService.obtener(solicitudId);
        if (solicitud.getEstado() == EstadoSolicitud.ENTREGADO) {
            throw new ReglaNegocioException("La copia ya fue entregada: el folio " + solicitud.getFolio() + " está inhabilitado");
        }
        if (!solicitud.getEstado().pendienteDeEntrega()) {
            throw new ReglaNegocioException("La solicitud aún no está pagada (" + solicitud.getEstado().getTexto() + ")");
        }
        return solicitud;
    }
}
