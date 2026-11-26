package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.model.TipoCorreo;
import mx.edu.utez.sij.copias.temporal.CorreoTemporal;

/**
 * Envío de correos al solicitante (sin registro en BD: la tabla de correos se retiró por decisión del equipo).
 * - Aviso de que la copia está lista para recoger (Entregas).
 * - Comprobante de pago (lo enviará la parte de pagos con {@link TipoCorreo#COMPROBANTE}).
 *
 * TODO núcleo: conectar al servicio real de correo cuando esté disponible; hoy se imprime en consola.
 */
public class CorreoCopiasService {

    private final CorreoTemporal correo;

    public CorreoCopiasService(CorreoTemporal correo) {
        this.correo = correo;
    }

    public boolean enviarListaParaRecoger(SolicitudCopia solicitud) {
        String cuerpo = """
                Estimado(a) %s:

                Su copia certificada del expediente %s ya está lista.

                Folio de la solicitud: %s
                Lugar de entrega:      %s

                Acuda con su comprobante de pago y una identificación oficial.
                """.formatted(solicitud.getSolicitanteNombre(), solicitud.getNumeroExpediente(),
                solicitud.getFolio(), solicitud.getJuzgado());
        return enviar(solicitud, TipoCorreo.LISTA_PARA_RECOGER, "Su copia certificada está lista para recoger", cuerpo);
    }

    /** Envía el correo al solicitante y devuelve {@code true} si el envío se realizó sin fallo. */
    public boolean enviar(SolicitudCopia solicitud, TipoCorreo tipo, String asunto, String cuerpo) {
        return correo.enviar(solicitud.getSolicitanteCorreo(), asunto, cuerpo);
    }
}
