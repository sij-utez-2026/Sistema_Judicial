package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.model.TipoCorreo;

/**
 * Envío de correos al solicitante (sin registro en BD: la tabla de correos se retiró por decisión del equipo).
 * - Aviso de que la copia está lista para recoger (Entregas).
 * - Comprobante de pago (lo enviará la parte de pagos con {@link TipoCorreo#COMPROBANTE}).
 *
 * Se envían con el servicio de correo del núcleo ({@link CorreoNucleo}).
 */
public class CorreoCopiasService {

    private final EnvioCorreo correo;

    public CorreoCopiasService(EnvioCorreo correo) {
        this.correo = correo;
    }

    public boolean enviarListaParaRecoger(SolicitudCopia solicitud) {
        String html = """
                <p>Estimado(a) %s:</p>
                <p>Su copia certificada del expediente <strong>%s</strong> ya está lista.</p>
                <p>Folio de la solicitud: <strong>%s</strong><br>
                Lugar de entrega: %s</p>
                <p>Acuda con su comprobante de pago y una identificación oficial.</p>
                """.formatted(html(solicitud.getSolicitanteNombre()), html(solicitud.getNumeroExpediente()),
                html(solicitud.getFolio()), html(solicitud.getJuzgado()));
        return enviar(solicitud, TipoCorreo.LISTA_PARA_RECOGER, "Su copia certificada está lista para recoger", html);
    }

    /**
     * Envía el correo HTML al solicitante y devuelve {@code true} si el envío se realizó sin fallo.
     * Los datos capturados que se pongan en {@code html} deben pasar antes por {@link #html(String)}.
     */
    public boolean enviar(SolicitudCopia solicitud, TipoCorreo tipo, String asunto, String html) {
        return correo.enviar(solicitud.getSolicitanteCorreo(), asunto, html);
    }

    /** Escapa un dato para ponerlo dentro del HTML del correo (los nombres los captura el trabajador). */
    public static String html(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
