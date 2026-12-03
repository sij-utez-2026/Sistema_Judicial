package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.nucleo.correo.Correo;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Envía los correos de Copias con el servicio del núcleo ({@link Correo}). La configuración está en
 * src/main/resources/correo.properties: con {@code correo.activo=false} (o sin archivo) el correo solo se
 * escribe en la consola de Tomcat, como pide ARQUITECTURA en desarrollo.
 */
public class CorreoNucleo implements EnvioCorreo {

    private static final Logger LOG = Logger.getLogger(CorreoNucleo.class.getName());

    @Override
    public boolean enviar(String destinatario, String asunto, String html) {
        try {
            Correo.enviar(destinatario, asunto, html);
            return true;
        } catch (IllegalStateException e) {
            // Falla del servidor de correo o configuración incompleta: el service decide qué hacer
            LOG.log(Level.WARNING, "No se pudo enviar el correo de Copias: {0}", e.getMessage());
            return false;
        }
    }
}
