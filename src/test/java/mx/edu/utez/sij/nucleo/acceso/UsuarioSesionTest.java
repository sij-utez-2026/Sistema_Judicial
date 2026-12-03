package mx.edu.utez.sij.nucleo.acceso;

import mx.edu.utez.sij.nucleo.web.ModuloSistema;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A qué módulos entra cada rol (FiltroNucleo e InicioServlet)
class UsuarioSesionTest {

    private UsuarioSesion con(String rol) {
        return new UsuarioSesion(1L, "user_Per", "Ana Gil", "ana@example.com", rol);
    }

    @Test
    void elAdministradorGeneralEntraATodos() {
        UsuarioSesion admin = con(UsuarioSesion.ADMINISTRADOR_GENERAL);
        for (ModuloSistema modulo : ModuloSistema.values()) {
            assertTrue(admin.puedeEntrar(modulo));
        }
        assertEquals("Administrador general", admin.getRolTexto());
    }

    @Test
    void losDemasSoloEntranASuModulo() {
        UsuarioSesion perito = con("PERITAJES_PERITO");
        assertEquals(ModuloSistema.PERITAJES, perito.getModulo());
        assertTrue(perito.puedeEntrar(ModuloSistema.PERITAJES));
        assertFalse(perito.puedeEntrar(ModuloSistema.AUDIENCIAS));
        assertFalse(perito.puedeEntrar(ModuloSistema.OFICIALIA));

    }

    @Test
    void copiasEsUnaSeccionDeOficialia() {
        // Los roles de Oficialía entran a Oficialía, y /copias/** cuenta como de Oficialía
        UsuarioSesion personal = con("OFICIALIA_PERSONAL");
        assertEquals(ModuloSistema.OFICIALIA, personal.getModulo());
        assertTrue(personal.puedeEntrar(ModuloSistema.OFICIALIA));
        assertTrue(con("OFICIALIA_ADMIN").puedeEntrar(ModuloSistema.OFICIALIA));

        assertTrue(ModuloSistema.OFICIALIA.esRutaDelModulo("/copias"));
        assertTrue(ModuloSistema.OFICIALIA.esRutaDelModulo("/copias/solicitudes/nueva"));
        assertTrue(ModuloSistema.OFICIALIA.esRutaDelModulo("/oficialia/demandas"));
        assertFalse(ModuloSistema.OFICIALIA.esRutaDelModulo("/copiasextra"));
        assertFalse(ModuloSistema.PERITAJES.esRutaDelModulo("/copias"));

        // Ya no hay roles COPIAS_*
        assertNull(con("COPIAS_JUEZ").getModulo());
        assertEquals(4, ModuloSistema.values().length);
    }

    @Test
    void elTextoDelRolEsElMismoEnTodasLasPantallas() {
        // Lo da el núcleo (RolSistema), no cada módulo: no cambia al pasar a "Cambiar contraseña"
        assertEquals("Perito Judicial", con("PERITAJES_PERITO").getRolTexto());
        assertEquals("Administrador de Oficialía", con("OFICIALIA_ADMIN").getRolTexto());
        assertEquals("Magistrado", con("SEGUNDA_MAGISTRADO").getRolTexto());
    }

    @Test
    void unRolSinModuloNoEntraANinguno() {
        UsuarioSesion raro = con("INVITADO");
        assertNull(raro.getModulo());
        for (ModuloSistema modulo : ModuloSistema.values()) {
            assertFalse(raro.puedeEntrar(modulo));
        }
    }
}
