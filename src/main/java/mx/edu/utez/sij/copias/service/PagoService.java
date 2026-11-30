package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.copias.dao.PagoDao;
import mx.edu.utez.sij.copias.dao.SolicitudCopiaDao;
import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.Formatos;
import mx.edu.utez.sij.copias.model.Pago;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.model.TipoCorreo;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;

import java.security.SecureRandom;

import static mx.edu.utez.sij.copias.service.CorreoCopiasService.html;

/**
 * Pago simulado de copias certificadas (RF 4.1). Autor original: Sergio (Corona_Ethan).
 * No realiza cargos reales: valida que la solicitud pueda pagarse, registra {@code pago_Cop}
 * ({@code CONFIRMADO}, folio CP-AAAA-XXXXXX), cambia el estado a PAGADO_EN_PREPARACION ({@code PAGADA} en la base)
 * y envía el comprobante en HTML al solicitante.
 */
public class PagoService {

    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LARGO_FOLIO = 6;

    /** Resultado del registro: el pago y si el comprobante se pudo enviar por correo. */
    public record PagoRegistrado(Pago pago, boolean correoEnviado) {
    }

    private final SecureRandom aleatorio = new SecureRandom();
    private final PagoDao pagoDao;
    private final SolicitudCopiaDao solicitudDao;
    private final SolicitudCopiaService solicitudService;
    private final CorreoCopiasService correoService;

    public PagoService(PagoDao pagoDao, SolicitudCopiaDao solicitudDao, SolicitudCopiaService solicitudService,
                       CorreoCopiasService correoService) {
        this.pagoDao = pagoDao;
        this.solicitudDao = solicitudDao;
        this.solicitudService = solicitudService;
        this.correoService = correoService;
    }

    /** Verifica que la solicitud exista y pueda pagarse según las reglas del DFR (RN-01, 6.4). */
    public SolicitudCopia prepararPago(Long solicitudId) {
        SolicitudCopia solicitud = solicitudService.obtener(solicitudId);
        validarPagable(solicitud);
        return solicitud;
    }

    /**
     * Registra el pago simulado (una sola vez por solicitud), cambia el estado y envía el comprobante.
     * Si el correo falla el pago queda registrado igual: el comprobante se puede reenviar después.
     * {@code usuarioId}: id en {@code user_Ofc} del trabajador que registra el cobro.
     */
    public synchronized PagoRegistrado registrarPago(Long solicitudId, Long usuarioId) {
        SolicitudCopia solicitud = prepararPago(solicitudId);

        Pago pago = new Pago();
        pago.setSolicitudId(solicitud.getId());
        pago.setFolioPago(generarFolioPago());
        pago.setMonto(solicitud.getCosto());
        pago.setRegistradoPor(usuarioId);
        pago.setFecha(Formatos.ahora());
        pago.setEstado(Pago.CONFIRMADO);

        Pago guardado = pagoDao.save(pago);
        solicitudDao.actualizarEstado(solicitud.getId(), EstadoSolicitud.PAGADO_EN_PREPARACION);
        SolicitudCopia pagada = solicitudService.obtener(solicitud.getId());
        return new PagoRegistrado(guardado, enviarComprobante(pagada, guardado));
    }

    /**
     * Comprobante de una solicitud pagada.
     * Si la copia ya fue entregada, el folio queda inhabilitado (RN-03).
     */
    public Pago obtenerComprobante(Long solicitudId) {
        SolicitudCopia solicitud = solicitudService.obtener(solicitudId);
        if (solicitud.getEstado() == EstadoSolicitud.ENTREGADO) {
            throw new ReglaNegocioException(
                    "La copia ya fue entregada: el folio " + solicitud.getFolio() + " está inhabilitado");
        }
        return pagoDao.findConfirmadoBySolicitudId(solicitudId)
                .orElseThrow(() -> new ReglaNegocioException("La solicitud aún no tiene un pago registrado"));
    }

    /** Reenvía el comprobante por correo. Devuelve {@code true} si se envió. */
    public boolean reenviarComprobante(Long solicitudId) {
        Pago pago = obtenerComprobante(solicitudId);
        return enviarComprobante(solicitudService.obtener(solicitudId), pago);
    }

    private void validarPagable(SolicitudCopia solicitud) {
        EstadoSolicitud estado = solicitud.getEstado();
        if (estado == EstadoSolicitud.EN_ESPERA_VALIDACION) {
            throw new ReglaNegocioException("Debe esperar la aprobación antes de pagar");
        }
        if (estado == EstadoSolicitud.CANCELADO) {
            throw new ReglaNegocioException("La solicitud fue cancelada y no se puede pagar");
        }
        if (estado == EstadoSolicitud.ENTREGADO) {
            throw new ReglaNegocioException(
                    "La copia ya fue entregada: el folio " + solicitud.getFolio() + " está inhabilitado");
        }
        if (!estado.sePuedePagar() || pagoDao.findConfirmadoBySolicitudId(solicitud.getId()).isPresent()) {
            throw new ReglaNegocioException("La solicitud ya cuenta con un pago registrado");
        }
    }

    private boolean enviarComprobante(SolicitudCopia solicitud, Pago pago) {
        String cuerpo = """
                <p>Estimado(a) %s:</p>
                <p>Se registró el pago simulado de su solicitud de copias certificadas.</p>
                <table cellpadding="4" style="border-collapse:collapse">
                  <tr><td>Comprobante</td><td><strong>%s</strong></td></tr>
                  <tr><td>Folio de la solicitud</td><td><strong>%s</strong></td></tr>
                  <tr><td>Expediente</td><td>%s</td></tr>
                  <tr><td>Juzgado</td><td>%s</td></tr>
                  <tr><td>Materia</td><td>%s</td></tr>
                  <tr><td>RFC del solicitante</td><td>%s</td></tr>
                  <tr><td>Fecha de pago</td><td>%s</td></tr>
                  <tr><td>Importe</td><td>%s MXN</td></tr>
                  <tr><td>Estado actual</td><td>%s</td></tr>
                </table>
                <p><strong>Pago simulado — no se realiza ningún cargo.</strong></p>
                <p>Conserve este comprobante junto con una identificación oficial para recoger sus copias en ventanilla.</p>
                """.formatted(
                html(solicitud.getSolicitanteNombre()),
                html(pago.getFolioPago()),
                html(solicitud.getFolio()),
                html(solicitud.getNumeroExpediente()),
                html(solicitud.getJuzgado()),
                html(solicitud.getMateria()),
                html(solicitud.getSolicitanteRfc()),
                html(pago.getFechaTexto()),
                html(pago.getMontoTexto()),
                html(solicitud.getEstado().getTexto()));
        return correoService.enviar(solicitud, TipoCorreo.COMPROBANTE,
                "Comprobante de pago · " + solicitud.getFolio(), cuerpo);
    }

    private String generarFolioPago() {
        String folio;
        do {
            StringBuilder sufijo = new StringBuilder(LARGO_FOLIO);
            for (int i = 0; i < LARGO_FOLIO; i++) {
                sufijo.append(CARACTERES.charAt(aleatorio.nextInt(CARACTERES.length())));
            }
            folio = "CP-" + Formatos.ahora().getYear() + "-" + sufijo;
        } while (pagoDao.existsByFolioPago(folio));
        return folio;
    }
}
