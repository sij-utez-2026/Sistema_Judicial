package mx.edu.utez.sij.nucleo.apariencia;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Colores de la apariencia del sistema y reconocimiento de imágenes subidas
class AparienciaTest {

    @Test
    void soloAceptaColoresRRGGBB() {
        assertTrue(Apariencia.esColorValido("#1f3a2c"));
        assertTrue(Apariencia.esColorValido("#ABCDEF"));
        assertFalse(Apariencia.esColorValido("1f3a2c"));
        assertFalse(Apariencia.esColorValido("#fff"));
        assertFalse(Apariencia.esColorValido("#1f3a2c;}body{display:none"));
        assertFalse(Apariencia.esColorValido(null));
    }

    @Test
    void conColorInvalidoUsaElDePorOmision() {
        Apariencia a = new Apariencia("rojo", "</style>", null, null, null, 0);
        assertEquals(Apariencia.PRIMARIO_POR_OMISION, a.getColorPrimario());
        assertEquals(Apariencia.SECUNDARIO_POR_OMISION, a.getColorSecundario());
    }

    @Test
    void textoClaroSobrePrimarioOscuroYOscuroSobreClaro() {
        assertTrue(Apariencia.esOscuro("#1f3a2c"));
        assertFalse(Apariencia.esOscuro("#f5e663"));
        String oscuro = new Apariencia("#1f3a2c", "#c9a54a", null, null, null, 0).getCssVariables();
        String claro = new Apariencia("#f5e663", "#c9a54a", null, null, null, 0).getCssVariables();
        assertTrue(oscuro.contains("--sij-sobre-primario:#ffffff;"));
        assertTrue(claro.contains("--sij-sobre-primario:#1d1d1b;"));
    }

    @Test
    void variablesCssConLosColoresElegidos() {
        String css = new Apariencia("#1F3A2C", "#C9A54A", null, null, null, 0).getCssVariables();
        assertTrue(css.startsWith(":root{"));
        assertTrue(css.contains("--sij-primario:#1f3a2c;"));
        assertTrue(css.contains("--sij-acento:#c9a54a;"));
        assertTrue(css.contains("--sij-primario-rgb:31, 58, 44;"));
    }

    @Test
    void mezclarColores() {
        assertEquals("#000000", Apariencia.mezclar("#000000", "#ffffff", 0));
        assertEquals("#ffffff", Apariencia.mezclar("#000000", "#ffffff", 1));
        assertEquals("#808080", Apariencia.mezclar("#000000", "#ffffff", 0.5));
    }

    @Test
    void sinImagenSubidaUsaLaDePorOmision() {
        Apariencia a = new Apariencia(null, null, null, "login.png", null, 42);
        assertEquals(Apariencia.IMAGEN_POR_OMISION, a.getUrlImagenMenu());
        assertEquals("/apariencia/imagen?tipo=login&v=42", a.getUrlImagenLogin());
        // Sin favicon subido se usa el emblema en versión cuadrada
        assertEquals(Apariencia.ICONO_POR_OMISION, a.getUrlImagenFavicon());
        assertFalse(a.isImagenFaviconPropia());
    }

    @Test
    void faviconSubidoSeSirveDesdeElServidor() {
        Apariencia a = new Apariencia(null, null, null, null, "favicon.png", 7);
        assertTrue(a.isImagenFaviconPropia());
        assertEquals("/apariencia/imagen?tipo=favicon&v=7", a.getUrlImagenFavicon());
        // El menú y el login siguen con la de por omisión
        assertEquals(Apariencia.IMAGEN_POR_OMISION, a.getUrlImagenMenu());
    }

    @Test
    void reconoceImagenesPorSuContenido() {
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        byte[] jpg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0, 0, 0, 0, 0, 0, 0};
        byte[] webp = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'};
        byte[] svg = "<?xml version=\"1.0\"?><svg xmlns=\"http://www.w3.org/2000/svg\"></svg>".getBytes(StandardCharsets.UTF_8);
        assertEquals(TipoImagen.PNG, TipoImagen.detectar(png));
        assertEquals(TipoImagen.JPG, TipoImagen.detectar(jpg));
        assertEquals(TipoImagen.WEBP, TipoImagen.detectar(webp));
        assertEquals(TipoImagen.SVG, TipoImagen.detectar(svg));
    }

    @Test
    void rechazaArchivosQueNoSonImagen() {
        // Un .exe o un texto con extensión .png cambiada
        byte[] exe = {'M', 'Z', (byte) 0x90, 0, 3, 0, 0, 0, 4, 0, 0, 0};
        byte[] texto = "no soy una imagen, solo texto".getBytes(StandardCharsets.UTF_8);
        assertNull(TipoImagen.detectar(exe));
        assertNull(TipoImagen.detectar(texto));
        assertNull(TipoImagen.detectar(new byte[3]));
        assertNull(TipoImagen.detectar(null));
    }
}
