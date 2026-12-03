package mx.edu.utez.sij.nucleo.admin;

import jakarta.servlet.http.HttpServletRequest;
import mx.edu.utez.sij.nucleo.web.Parametros;

import java.util.Map;

/**
 * Lectura del formulario de usuario y datos que necesita la vista (INTEGRADORES).
 * Lo comparten UsuarioNuevoServlet y UsuarioEditarServlet.
 */
final class UsuarioFormSupport {

    private UsuarioFormSupport() {
    }

    // El usuario con lo que llegó del navegador (las validaciones van después: Validador.validar)
    static UsuarioSistema leer(HttpServletRequest request) {
        UsuarioSistema u = new UsuarioSistema();
        u.setNombre(Parametros.crudo(request, "nombre"));
        u.setApellidoPaterno(Parametros.crudo(request, "apellidoPaterno"));
        u.setApellidoMaterno(Parametros.crudo(request, "apellidoMaterno"));
        u.setCorreo(Parametros.crudo(request, "correo"));
        u.setRol(Parametros.texto(request, "rol"));
        u.setIdJuzgado(Parametros.numero(request, "idJuzgado"));   // solo lo usa el administrador de Audiencias
        return u;
    }

    // Roles para el <select> del registro: solo los administradores que registra el administrador general.
    // En la edición el tipo de usuario no cambia (tabla != null) y no hace falta la lista.
    static void datosDelFormulario(HttpServletRequest request, String tabla) {
        request.setAttribute("rolesAgrupados", tabla == null ? RolSistema.registrables() : Map.of());
        request.setAttribute("juzgados", new UsuarioSistemaDao().juzgadosActivos());
    }
}
