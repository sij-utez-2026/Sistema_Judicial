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
        assertEquals(2, peritajes.get("Peritajes").size());     // ya no hay Perito Administrador
        assertEquals(10, RolSistema.agrupados(null).values().stream().mapToInt(List::size).sum());
        assertNull(RolSistema.deTexto("PERITAJES_PERITO_ADMIN"));
    }

    @Test
    void elAdministradorGeneralSoloRegistraAdministradores() {
        // Registra: otros administradores generales y el administrador de Audiencias, Peritajes y Segunda
        List<RolSistema> registrables = RolSistema.registrables().values().stream().flatMap(List::stream).toList();
        assertEquals(List.of(RolSistema.SISTEMA_ADMIN, RolSistema.AUDIENCIAS_ADMIN, RolSistema.PERITAJES_ADMIN,
                RolSistema.SEGUNDA_ADMIN), registrables);
        // El de Oficialía es administrador, pero se registra junto con su oficialía
        assertTrue(RolSistema.OFICIALIA_ADMIN.isAdministrador());
        assertFalse(RolSistema.OFICIALIA_ADMIN.isRegistrableEnUsuarios());
        // El de Audiencias necesita su juzgado (administra las mesas de ese juzgado)
        assertTrue(RolSistema.AUDIENCIAS_ADMIN.isRequiereJuzgado());
        assertFalse(RolSistema.PERITAJES_ADMIN.isRequiereJuzgado());
        // El resto los registra su módulo
        for (RolSistema r : List.of(RolSistema.OFICIALIA_PERSONAL, RolSistema.OFICIALIA_REVISOR,
                RolSistema.AUDIENCIAS_ABOGADO, RolSistema.PERITAJES_PERITO, RolSistema.SEGUNDA_MAGISTRADO)) {
            assertFalse(r.isAdministrador(), r.name());
            assertFalse(r.isRegistrableEnUsuarios(), r.name());
        }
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
