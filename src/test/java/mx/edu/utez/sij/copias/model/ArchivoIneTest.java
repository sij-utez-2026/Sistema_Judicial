package mx.edu.utez.sij.copias.model;

import mx.edu.utez.sij.copias.dto.ArchivoSubido;
import mx.edu.utez.sij.copias.model.ArchivoIne.TipoArchivoIne;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de detección por primeros bytes y validación de tamaño/tipo en {@link ArchivoIne}. */
class ArchivoIneTest {

    @Test
    void detectaPdfPngYJpgPorPrimerosBytes() {
        byte[] pdf = "%PDF-1.7\n...".getBytes(StandardCharsets.US_ASCII);
        byte[] png = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        byte[] jpg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};

        assertEquals(Optional.of(TipoArchivoIne.PDF), ArchivoIne.detectarTipo(pdf));
        assertEquals(Optional.of(TipoArchivoIne.PNG), ArchivoIne.detectarTipo(png));
        assertEquals(Optional.of(TipoArchivoIne.JPG), ArchivoIne.detectarTipo(jpg));

        assertEquals("application/pdf", TipoArchivoIne.PDF.getMimeType());
        assertEquals("image/png", TipoArchivoIne.PNG.getMimeType());
        assertEquals("image/jpeg", TipoArchivoIne.JPG.getMimeType());
        assertEquals("INE-CC-2026-AB12CD.pdf", ArchivoIne.nombreDescarga("CC-2026-AB12CD", TipoArchivoIne.PDF));
        assertEquals("INE-CC-2026-AB12CD.png", ArchivoIne.nombreDescarga("CC-2026-AB12CD", TipoArchivoIne.PNG));
        assertEquals("INE-CC-2026-AB12CD.jpg", ArchivoIne.nombreDescarga("CC-2026-AB12CD", TipoArchivoIne.JPG));
    }

    @Test
    void desconoceBytesNoSoportadosOVacios() {
        assertTrue(ArchivoIne.detectarTipo(null).isEmpty());
        assertTrue(ArchivoIne.detectarTipo(new byte[]{0x25, 0x50}).isEmpty());
        assertTrue(ArchivoIne.detectarTipo("GIF89a".getBytes(StandardCharsets.US_ASCII)).isEmpty());
        assertTrue(ArchivoIne.detectarTipo("texto plano".getBytes(StandardCharsets.UTF_8)).isEmpty());
    }

    @Test
    void validaContenidoRealYRechazaExtensionFalsaOTamanoMayorA5Mb() {
        byte[] pdfReal = "%PDF-1.4 contenido".getBytes(StandardCharsets.US_ASCII);
        ArchivoSubido valido = new ArchivoSubido("ine.pdf", pdfReal.length, new ByteArrayInputStream(pdfReal));
        assertArrayEquals(pdfReal, ArchivoIne.leerYValidar(valido));

        // Archivo .pdf pero con contenido de texto plano (firma inválida)
        byte[] falso = "no soy un pdf".getBytes(StandardCharsets.UTF_8);
        ArchivoSubido pdfFalso = new ArchivoSubido("ine.pdf", falso.length, new ByteArrayInputStream(falso));
        assertThrows(ReglaNegocioException.class, () -> ArchivoIne.leerYValidar(pdfFalso));

        // Extensión no permitida aunque tenga bytes válidos
        ArchivoSubido extMala = new ArchivoSubido("ine.txt", pdfReal.length, new ByteArrayInputStream(pdfReal));
        assertThrows(ReglaNegocioException.class, () -> ArchivoIne.leerYValidar(extMala));

        // Tamaño superior a 5 MB
        byte[] grande = new byte[(int) ArchivoIne.TAMANO_MAXIMO_BYTES + 1];
        grande[0] = '%';
        grande[1] = 'P';
        grande[2] = 'D';
        grande[3] = 'F';
        ArchivoSubido excedido = new ArchivoSubido("ine.pdf", grande.length, new ByteArrayInputStream(grande));
        assertThrows(ReglaNegocioException.class, () -> ArchivoIne.leerYValidar(excedido));
    }
}
