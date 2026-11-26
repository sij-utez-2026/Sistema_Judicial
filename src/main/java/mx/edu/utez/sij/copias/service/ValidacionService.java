package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.copias.dao.RevisionSolicitudDao;
import mx.edu.utez.sij.copias.dao.SolicitudCopiaDao;
import mx.edu.utez.sij.copias.model.ArchivoIne;
import mx.edu.utez.sij.copias.model.ArchivoIne.TipoArchivoIne;
import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.Formatos;
import mx.edu.utez.sij.copias.model.RevisionSolicitud;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.temporal.ExpedienteApi;
import mx.edu.utez.sij.copias.temporal.ExpedienteApi.ExpedienteDto;
import mx.edu.utez.sij.copias.temporal.ExpedienteApi.ParteDto;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;

import java.util.List;
import java.util.Optional;

/**
 * Visto bueno de solicitudes privadas (RF 3.1).
 * El trabajador compara los datos del solicitante y su INE con las partes del expediente y aprueba o rechaza.
 * Aprobar → "Aprobado" (habilita el pago; registra fila en {@code revision_solicitud_Cop} y actualiza
 * {@code solicitud_copia_Cop} en la misma transacción).
 * Rechazar → "Cancelado" con motivo obligatorio (bloquea el pago para siempre).
 */
public class ValidacionService {

    public static final int MOTIVO_MAXIMO = 500;

    /** Bytes de la INE junto con el tipo detectado por firma binaria y su nombre de descarga {@code INE-<folio>.<ext>}. */
    public record IneDescarga(byte[] contenido, TipoArchivoIne tipo, String nombreDescarga) {
    }

    private final SolicitudCopiaDao solicitudDao;
    private final RevisionSolicitudDao revisionDao;
    private final SolicitudCopiaService solicitudService;
    private final ExpedienteApi expedienteApi;

    public ValidacionService(SolicitudCopiaDao solicitudDao, RevisionSolicitudDao revisionDao,
                             SolicitudCopiaService solicitudService, ExpedienteApi expedienteApi) {
        this.solicitudDao = solicitudDao;
        this.revisionDao = revisionDao;
        this.solicitudService = solicitudService;
        this.expedienteApi = expedienteApi;
    }

    /** Bandeja: privadas en espera, las más antiguas primero. */
    public List<SolicitudCopia> pendientes() {
        return solicitudDao.findByEstadoInOrderByFechaSolicitudAsc(List.of(EstadoSolicitud.EN_ESPERA_VALIDACION));
    }

    /** Expediente completo para comparar (las partes solo se muestran aquí, nunca se guardan en Copias). */
    public Optional<ExpedienteDto> expediente(SolicitudCopia solicitud) {
        return expedienteApi.buscar(solicitud.getNumeroExpediente());
    }

    /** Apoyo para validar: partes del expediente con el mismo RFC que el solicitante. */
    public List<ParteDto> partesQueCoinciden(SolicitudCopia solicitud) {
        return expediente(solicitud).map(e -> e.partes().stream()
                        .filter(p -> p.rfc() != null && p.rfc().equalsIgnoreCase(solicitud.getSolicitanteRfc()))
                        .toList())
                .orElse(List.of());
    }

    /** {@code usuarioId}: id en {@code user_Ofc} de quien da el visto bueno. */
    public SolicitudCopia aprobar(Long id, Long usuarioId) {
        SolicitudCopia solicitud = enEspera(id);
        revisionDao.registrarAprobacion(solicitud.getId(), usuarioId, Formatos.ahora());
        return solicitudService.obtener(solicitud.getId());
    }

    public SolicitudCopia rechazar(Long id, String motivo, Long usuarioId) {
        String texto = motivo == null ? "" : motivo.trim();
        if (texto.isEmpty()) {
            throw new ReglaNegocioException("Indique el motivo del rechazo");
        }
        if (texto.length() > MOTIVO_MAXIMO) {
            throw new ReglaNegocioException("El motivo no debe pasar de " + MOTIVO_MAXIMO + " caracteres");
        }
        SolicitudCopia solicitud = enEspera(id);
        revisionDao.registrarRechazo(solicitud.getId(), usuarioId, Formatos.ahora(), texto);
        return solicitudService.obtener(solicitud.getId());
    }

    /** Última revisión registrada en {@code revision_solicitud_Cop} (vacío si es pública o aún no revisada). */
    public Optional<RevisionSolicitud> ultimaRevision(Long solicitudId) {
        return revisionDao.findUltimaPorSolicitud(solicitudId);
    }

    /**
     * INE de la solicitud privada. Solo la ve el personal autorizado ({@code ValidacionIneServlet})
     * y nunca aparece en el comprobante. El tipo se detecta por los primeros bytes del BLOB.
     */
    public IneDescarga ine(Long id) {
        SolicitudCopia solicitud = solicitudService.obtener(id);
        if (!solicitud.isPrivada()) {
            throw new ReglaNegocioException("La solicitud no tiene identificación");
        }
        byte[] contenido = solicitudDao.findIneById(solicitud.getId())
                .orElseThrow(() -> new ReglaNegocioException("La solicitud no tiene identificación"));
        TipoArchivoIne tipo = ArchivoIne.detectarTipo(contenido)
                .orElseThrow(() -> new ReglaNegocioException("El archivo de identificación no tiene un formato válido"));
        return new IneDescarga(contenido, tipo, ArchivoIne.nombreDescarga(solicitud.getFolio(), tipo));
    }

    private SolicitudCopia enEspera(Long id) {
        SolicitudCopia solicitud = solicitudService.obtener(id);
        if (solicitud.getEstado() != EstadoSolicitud.EN_ESPERA_VALIDACION) {
            throw new ReglaNegocioException("La solicitud " + solicitud.getFolio() + " ya no está en espera de validación ("
                    + solicitud.getEstado().getTexto() + ")");
        }
        return solicitud;
    }
}
