package mx.edu.utez.sij.nucleo.apariencia;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Tipos de imagen que se aceptan para el menú lateral y el inicio de sesión (INTEGRADORES).
 * El tipo se reconoce por los primeros bytes del archivo, NO por su nombre: así no se puede subir otra cosa
 * cambiándole la extensión.
 */
public enum TipoImagen {

    PNG("png", "image/png"),
    JPG("jpg", "image/jpeg"),
    WEBP("webp", "image/webp"),
    SVG("svg", "image/svg+xml");

    private final String extension;
    private final String contentType;

    TipoImagen(String extension, String contentType) {
        this.extension = extension;
        this.contentType = contentType;
    }

    /** El tipo según el contenido, o null si no es una imagen aceptada. */
    public static TipoImagen detectar(byte[] b) {
        if (b == null || b.length < 12) {
            return null;
        }
        if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return PNG;
        }
        if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return JPG;
        }
        if (b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F' && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return WEBP;
        }
        // SVG: texto con una etiqueta <svg al inicio (después de <?xml ...?> o comentarios)
        String inicio = new String(b, 0, Math.min(b.length, 1024), StandardCharsets.UTF_8).toLowerCase(Locale.ROOT);
        if (inicio.contains("<svg")) {
            return SVG;
        }
        return null;
    }

    public String getExtension() {
        return extension;
    }

    public String getContentType() {
        return contentType;
    }
}
