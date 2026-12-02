package mx.edu.utez.sij.copias.model;

import mx.edu.utez.sij.copias.dto.ArchivoSubido;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Validación y detección de tipo por firma binaria (primeros bytes) para la identificación oficial (INE)
 * que se guarda en {@code solicitud_copia_Cop.solicitante_ine} (MEDIUMBLOB).
 *
 * Solo se permiten archivos PDF, JPG y PNG de hasta 5 MB.
 * El tipo real se detecta siempre por los primeros bytes:
 * - PDF: {@code %PDF} (25 50 44 46)
 * - PNG: {@code \x89PNG} (89 50 4E 47)
 * - JPG: {@code FF D8}
 */
public final class ArchivoIne {

    public static final int TAMANO_MAXIMO_MB = 5;
    public static final long TAMANO_MAXIMO_BYTES = TAMANO_MAXIMO_MB * 1024L * 1024L;
    public static final List<String> TIPOS_PERMITIDOS = List.of("pdf", "jpg", "png");

    public enum TipoArchivoIne {
        PDF("application/pdf", "pdf"),
        PNG("image/png", "png"),
        JPG("image/jpeg", "jpg");

        private final String mimeType;
        private final String extension;

        TipoArchivoIne(String mimeType, String extension) {
            this.mimeType = mimeType;
            this.extension = extension;
        }

        public String getMimeType() {
            return mimeType;
        }

        public String getExtension() {
            return extension;
        }

        public boolean isPdf() {
            return this == PDF;
        }
    }

    private ArchivoIne() {
    }

    /** Detecta el tipo del archivo a partir de sus primeros bytes; vacío si no es PDF, PNG ni JPG. */
    public static Optional<TipoArchivoIne> detectarTipo(byte[] contenido) {
        if (contenido == null || contenido.length < 3) {
            return Optional.empty();
        }
        if (contenido.length >= 4
                && contenido[0] == '%'
                && contenido[1] == 'P'
                && contenido[2] == 'D'
                && contenido[3] == 'F') {
            return Optional.of(TipoArchivoIne.PDF);
        }
        if (contenido.length >= 4
                && (contenido[0] & 0xFF) == 0x89
                && contenido[1] == 'P'
                && contenido[2] == 'N'
                && contenido[3] == 'G') {
            return Optional.of(TipoArchivoIne.PNG);
        }
        if ((contenido[0] & 0xFF) == 0xFF && (contenido[1] & 0xFF) == 0xD8) {
            return Optional.of(TipoArchivoIne.JPG);
        }
        return Optional.empty();
    }

    /**
     * Valida la INE recibida (presencia, extensión, tamaño máximo 5 MB y firma binaria) y devuelve sus bytes
     * listos para almacenarse en {@code solicitud_copia_Cop.solicitante_ine}.
     */
    public static byte[] leerYValidar(ArchivoSubido archivo) {
        if (archivo == null || archivo.estaVacio() || archivo.contenido() == null) {
            throw new ReglaNegocioException("El expediente es privado: adjunte la identificación oficial (INE) del solicitante");
        }
        String extension = extensionDe(archivo.nombre());
        if (!TIPOS_PERMITIDOS.contains(extension)) {
            throw new ReglaNegocioException("El archivo no es válido: solo se permiten PDF, JPG, PNG");
        }
        if (archivo.tamano() > TAMANO_MAXIMO_BYTES) {
            throw new ReglaNegocioException("El archivo no es válido: el tamaño máximo es de " + TAMANO_MAXIMO_MB + " MB");
        }
        byte[] bytes = leerConLimite(archivo.contenido());
        if (bytes.length == 0) {
            throw new ReglaNegocioException("El expediente es privado: adjunte la identificación oficial (INE) del solicitante");
        }
        if (detectarTipo(bytes).isEmpty()) {
            throw new ReglaNegocioException("El archivo no es válido: solo se permiten PDF, JPG, PNG");
        }
        return bytes;
    }

    /** Nombre sugerido al mostrar o descargar la INE: {@code INE-<folio>.<ext>}. */
    public static String nombreDescarga(String folio, TipoArchivoIne tipo) {
        String folioSeguro = folio == null ? "solicitud" : folio.trim();
        return "INE-" + folioSeguro + "." + tipo.getExtension();
    }

    private static String extensionDe(String nombre) {
        int punto = nombre.lastIndexOf('.');
        if (punto < 0 || punto == nombre.length() - 1) {
            return "";
        }
        String ext = nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
        return "jpeg".equals(ext) ? "jpg" : ext;
    }

    // Lee como máximo TAMANO_MAXIMO_BYTES + 1 para evitar consumir memoria de más si el tamaño reportado no coincide
    private static byte[] leerConLimite(InputStream entrada) {
        try (InputStream in = entrada) {
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            long total = 0;
            int leidos;
            while ((leidos = in.read(buffer)) != -1) {
                total += leidos;
                if (total > TAMANO_MAXIMO_BYTES) {
                    throw new ReglaNegocioException("El archivo no es válido: el tamaño máximo es de " + TAMANO_MAXIMO_MB + " MB");
                }
                salida.write(buffer, 0, leidos);
            }
            return salida.toByteArray();
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo leer el archivo de identificación. Intente de nuevo");
        }
    }
}
