package mx.edu.utez.sij.copias.sesion;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.sij.copias.RolesCopias;
import mx.edu.utez.sij.copias.temporal.AccesoTemporal;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;
import mx.edu.utez.sij.copias.temporal.UsuarioServiceTemporal;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Quién usa Copias ({@link SesionCopias}), lectura de {@code usuarioSesion} del núcleo,
 * restricción a {@code user_Ofc}, ocultamiento del Modo de prueba y equivalencia de roles.
 */
class SesionCopiasTest {

    private final UsuarioServiceTemporal usuarios = new UsuarioServiceTemporal();
    private final SesionCopias sesion = new SesionCopias(usuarios);
    private final AccesoTemporal acceso = new AccesoTemporal(sesion);

    private final Long trabajador = usuarios.crear("Trabajadora", "t@example.com", "OFICIALIA_PERSONAL").getId();
    private final Long admin = usuarios.crear("Admin OP", "aop@example.com", "OFICIALIA_ADMIN").getId();
    private final Long usuarioOp = usuarios.crear("Usuario OP", "uop@example.com", "OFICIALIA_PERSONAL").getId();
    private final Long revisor = usuarios.crear("Revisor OP", "rop@example.com", "OFICIALIA_REVISOR").getId();
    private final Long ajeno = usuarios.crear("Perito", "p@example.com", "PERITAJES_PERITO").getId();

    // ===== Petición y sesión falsas =====
    private final Map<String, Object> atributosSesion = new HashMap<>();
    private final Map<String, Object> atributosRequest = new HashMap<>();
    private final HttpSession sesionWeb = (HttpSession) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{HttpSession.class}, (proxy, metodo, args) -> switch (metodo.getName()) {
                case "getAttribute" -> atributosSesion.get((String) args[0]);
                case "setAttribute" -> atributosSesion.put((String) args[0], args[1]);
                default -> null;
            });
    private final HttpServletRequest peticion = (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{HttpServletRequest.class}, (proxy, metodo, args) -> switch (metodo.getName()) {
                case "getSession" -> sesionWeb;
                case "getAttribute" -> atributosRequest.get((String) args[0]);
                case "setAttribute" -> atributosRequest.put((String) args[0], args[1]);
                default -> null;
            });
    private int errorEnviado;
    private String mensajeError;
    private final HttpServletResponse respuesta = (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{HttpServletResponse.class}, (proxy, metodo, args) -> {
                if (metodo.getName().equals("sendError")) {
                    errorEnviado = (Integer) args[0];
                    mensajeError = args.length > 1 ? (String) args[1] : null;
                }
                return null;
            });

    @Test
    void equivalenciaDeRolesConOficialia() {
        assertEquals(RolesCopias.ADMIN, RolesCopias.rolEnCopias(List.of("OFICIALIA_ADMIN")));
        assertEquals(RolesCopias.PERSONAL, RolesCopias.rolEnCopias(List.of("OFICIALIA_PERSONAL")));
        // El administrador general solo consulta
        assertEquals(RolesCopias.CONSULTA, RolesCopias.rolEnCopias(List.of(UsuarioSesion.ADMINISTRADOR_GENERAL)));
        // Si tiene los dos, gana el de administrador
        assertEquals(RolesCopias.ADMIN, RolesCopias.rolEnCopias(List.of("OFICIALIA_PERSONAL", "OFICIALIA_ADMIN")));
        // Copias no tiene roles propios: los COPIAS_* ya no existen. El revisor de Oficialía tampoco entra
        assertNull(RolesCopias.rolEnCopias(List.of("COPIAS_PERSONAL")));
        assertNull(RolesCopias.rolEnCopias(List.of("COPIAS_JUEZ")));
        assertNull(RolesCopias.rolEnCopias(List.of("OFICIALIA_REVISOR")));
        assertNull(RolesCopias.rolEnCopias(List.of("PERITAJES_PERITO")));
        assertNull(RolesCopias.rolEnCopias(List.of("Superadministrador")));
    }

    @Test
    void leeUsuarioSesionDelNucleoEnUserOfcYOcultaModoPrueba() throws Exception {
        atributosSesion.put(SesionCopias.ATRIBUTO_USUARIO_SESION,
                new UsuarioSesion(42L, "user_Ofc", "Laura Gómez", "laura@utez.edu.mx", "OFICIALIA_PERSONAL"));

        assertTrue(sesion.haySesionDelNucleo(peticion));
        assertFalse(sesion.esTablaNoPermitida(peticion));

        UsuarioCopias u = acceso.exigirAcceso(peticion, respuesta);
        assertNotNull(u);
        assertEquals(42L, u.getId());
        assertEquals("Laura Gómez", u.getNombre());
        assertEquals(RolesCopias.PERSONAL, u.getRol());

        // Con sesión real el modo de prueba no se puede activar
        assertThrows(ReglaNegocioException.class, () -> sesion.elegirUsuarioDePrueba(peticion, trabajador));
    }

    @Test
    void permiteAdminDeOficialiaEnUserOfcOperarCopias() throws Exception {
        atributosSesion.put(SesionCopias.ATRIBUTO_USUARIO_SESION,
                new UsuarioSesion(10L, "user_Ofc", "Admin OP", "admin.op@utez.edu.mx", "OFICIALIA_ADMIN"));

        UsuarioCopias u = acceso.exigirAcceso(peticion, respuesta);
        assertNotNull(u);
        assertEquals(RolesCopias.ADMIN, u.getRol());
        assertEquals("Administrador", u.getRolTexto());
    }

    @Test
    void elAdministradorGeneralVePeroNoOpera() throws Exception {
        atributosSesion.put(SesionCopias.ATRIBUTO_USUARIO_SESION,
                new UsuarioSesion(1L, "user_Ofc", "Admin General", "admin@utez.edu.mx", UsuarioSesion.ADMINISTRADOR_GENERAL));

        UsuarioCopias u = acceso.exigirAcceso(peticion, respuesta);
        assertNotNull(u);                                  // puede ver listados y detalles
        assertTrue(u.isSoloConsulta());
        assertEquals("Consulta", u.getRolTexto());

        assertNull(acceso.exigirOperacion(peticion, respuesta));   // no captura, valida, cobra, entrega ni ve la INE
        assertEquals(HttpServletResponse.SC_FORBIDDEN, errorEnviado);
        assertEquals(AccesoTemporal.MENSAJE_SOLO_CONSULTA, mensajeError);
    }

    @Test
    void elPersonalDeOficialiaSiOpera() throws Exception {
        atributosSesion.put(SesionCopias.ATRIBUTO_USUARIO_SESION,
                new UsuarioSesion(42L, "user_Ofc", "Laura Gómez", "laura@utez.edu.mx", "OFICIALIA_PERSONAL"));
        assertNotNull(acceso.exigirOperacion(peticion, respuesta));
    }

    @Test
    void niegaCon403YMensaClaroSiUsuarioSesionNoEsDeUserOfc() throws Exception {
        atributosSesion.put(SesionCopias.ATRIBUTO_USUARIO_SESION,
                new UsuarioSesion(5L, "user_Per", "Perito Admin", "perito@utez.edu.mx", "SISTEMA_ADMIN"));

        assertTrue(sesion.haySesionDelNucleo(peticion));
        assertTrue(sesion.esTablaNoPermitida(peticion));
        // Nunca cae al modo de prueba si hay sesión real
        assertNull(sesion.usuario(peticion));

        assertNull(acceso.exigirAcceso(peticion, respuesta));
        assertEquals(HttpServletResponse.SC_FORBIDDEN, errorEnviado);
        assertEquals(AccesoTemporal.MENSAJE_TABLA_NO_PERMITIDA, mensajeError);
    }

    @Test
    void sinSesionRealUsaModoPrueba() {
        UsuarioCopias usuario = sesion.usuario(peticion);
        assertEquals(trabajador, usuario.getId());
        assertEquals(RolesCopias.PERSONAL, usuario.getRol());

        sesion.elegirUsuarioDePrueba(peticion, usuarioOp);
        UsuarioCopias uop = sesion.usuario(peticion);
        assertEquals("Usuario OP", uop.getNombre());
        assertEquals(RolesCopias.PERSONAL, uop.getRol());

        sesion.elegirUsuarioDePrueba(peticion, admin);
        assertTrue(sesion.esAdmin(peticion));
    }

    @Test
    void soloSeEligenUsuariosActivosConRolDeCopiasEnModoPrueba() {
        assertThrows(ReglaNegocioException.class, () -> sesion.elegirUsuarioDePrueba(peticion, ajeno));
        assertThrows(ReglaNegocioException.class, () -> sesion.elegirUsuarioDePrueba(peticion, revisor));
        assertThrows(ReglaNegocioException.class, () -> sesion.elegirUsuarioDePrueba(peticion, 999L));
        assertEquals(3, sesion.usuariosDePrueba().size());

        // Si desactivan al elegido, vuelve al primer trabajador activo
        sesion.elegirUsuarioDePrueba(peticion, usuarioOp);
        usuarios.cambiarActivo(usuarioOp, false);
        assertEquals(trabajador, sesion.usuario(peticion).getId());
    }

    @Test
    void exigirRolRestringeAlRolExactoYExigirAccesoPermiteAmbos() throws Exception {
        assertNotNull(acceso.exigirAcceso(peticion, respuesta));
        assertNotNull(acceso.exigirRol(peticion, respuesta, RolesCopias.PERSONAL));
        assertNull(acceso.exigirRol(peticion, respuesta, RolesCopias.ADMIN));
        assertEquals(HttpServletResponse.SC_FORBIDDEN, errorEnviado);

        sesion.elegirUsuarioDePrueba(peticion, admin);
        assertEquals(admin, acceso.exigirAcceso(peticion, respuesta).getId());
        assertEquals(admin, acceso.exigirRol(peticion, respuesta, RolesCopias.ADMIN).getId());
        assertNull(acceso.exigirRol(peticion, respuesta, RolesCopias.PERSONAL));
    }
}
