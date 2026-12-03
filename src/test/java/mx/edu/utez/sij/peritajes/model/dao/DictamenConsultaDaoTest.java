package mx.edu.utez.sij.peritajes.model.dao;

import mx.edu.utez.sij.nucleo.contratos.peritajes.DictamenDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// El dictamen se muestra en Audiencias sin c:out: el HTML debe salir limpio (DictamenConsultaApi)
class DictamenConsultaDaoTest {

    @Test
    void quitaScriptsEventosYEnlacesJavascript() {
        String sucio = "<p>Conclusión <strong>favorable</strong></p><script>alert(1)</script>"
                + "<img src=x onerror=alert(2)><a href=\"javascript:alert(3)\">ver</a>";
        String limpio = DictamenConsultaDao.limpiarHtml(sucio);
        assertFalse(limpio.contains("<script"));
        assertFalse(limpio.contains("onerror"));
        assertFalse(limpio.contains("javascript:"));
        // El formato del texto se conserva
        assertTrue(limpio.contains("<strong>favorable</strong>"));
    }

    @Test
    void conservaListasYTablasDelEditor() {
        String html = "<ol><li>Primero</li></ol><table><tr><td>Dato</td></tr></table>";
        String limpio = DictamenConsultaDao.limpiarHtml(html);
        assertTrue(limpio.contains("<li>Primero</li>"));
        assertTrue(limpio.contains("<td>Dato</td>"));
    }

    @Test
    void sinContenidoRegresaTextoVacio() {
        assertEquals("", DictamenConsultaDao.limpiarHtml(null));
    }

    @Test
    void fechaDeEntregaLegible() {
        DictamenDto dto = new DictamenDto("7", "DE-2026-01-00001", "Civil", "Elena Salgado",
                LocalDateTime.of(2026, 12, 3, 10, 20), "<p>Texto</p>", List.of());
        assertEquals("3 dic 2026 · 10:20 h", dto.fechaEntregaTexto().replace(".", ""));
        assertEquals("", new DictamenDto("7", null, null, null, null, "", List.of()).fechaEntregaTexto());
    }
}
