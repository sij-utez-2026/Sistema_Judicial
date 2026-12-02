package mx.edu.utez.sij.nucleo.admin;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Catálogo de roles y tablas de usuarios (docs/ARQUITECTURA.md 7.2)
class RolSistemaTest {

    @Test
    void cadaRolVaEnLaTablaDeSuModulo() {
        assertEquals("user_Ofc", RolSistema.SISTEMA_ADMIN.getTabla());
        assertEquals("user_Ofc", RolSistema.OFICIALIA_ADMIN.getTabla());
        assertEquals("user_Aud", RolSistema.AUDIENCIAS_ABOGADO.getTabla());
        assertEquals("user_Per", RolSistema.PERITAJES_PERITO.getTabla());
        assertEquals("user_Seg", RolSistema.SEGUNDA_MAGISTRADO.getTabla());
    }

    @Test
    void copiasNoTieneRolesPropios() {
        // Copias Certificadas es una sección de Oficialía: la usan OFICIALIA_ADMIN y OFICIALIA_PERSONAL
        assertNull(RolSistema.deTexto("COPIAS_PERSONAL"));
        assertNull(RolSistema.deTexto("COPIAS_JUEZ"));
        assertEquals(3, RolSistema.agrupados("user_Ofc").get("Oficialía de Partes").size());
    }

    @Test
    void enLaEdicionSoloSeOfrecenRolesDeLaMismaTabla() {
        Map<String, List<RolSistema>> peritajes = RolSistema.agrupados("user_Per");
        assertEquals(1, peritajes.size());
        assertEquals(3, peritajes.get("Peritajes").size());
        assertEquals(11, RolSistema.agrupados(null).values().stream().mapToInt(List::size).sum());
    }

    @Test
    void soloAceptaLasCuatroTablasDeUsuarios() {
        assertTrue(RolSistema.esTablaValida("user_Per"));
        assertFalse(RolSistema.esTablaValida("Login"));
        assertFalse(RolSistema.esTablaValida("user_Per; DROP TABLE Login"));
        assertFalse(RolSistema.esTablaValida(null));
    }

    @Test
    void rolDesconocido() {
        assertNull(RolSistema.deTexto("ROL_INVENTADO"));
        assertNull(RolSistema.deTexto(null));
        assertEquals(RolSistema.PERITAJES_PERITO, RolSistema.deTexto(" PERITAJES_PERITO "));
    }
}
