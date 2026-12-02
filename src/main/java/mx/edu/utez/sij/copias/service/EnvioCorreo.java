package mx.edu.utez.sij.copias.service;

/**
 * Envío de un correo HTML. En la aplicación lo hace {@link CorreoNucleo} (servicio de correo del núcleo);
 * en las pruebas se usa uno falso para no enviar nada.
 */
@FunctionalInterface
public interface EnvioCorreo {

    /** Devuelve {@code true} si el correo se envió (o se escribió en la consola con el correo apagado). */
    boolean enviar(String destinatario, String asunto, String html);
}
