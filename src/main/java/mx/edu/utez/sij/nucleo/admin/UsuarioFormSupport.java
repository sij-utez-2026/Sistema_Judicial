package mx.edu.utez.sij.nucleo.admin;

import jakarta.servlet.http.HttpServletRequest;
import mx.edu.utez.sij.nucleo.web.Parametros;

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
        return u;
    }

    // Roles para el <select> agrupados por módulo. tabla != null = solo los del mismo módulo (edición).
    static void datosDelFormulario(HttpServletRequest request, String tabla) {
        request.setAttribute("rolesAgrupados", RolSistema.agrupados(tabla));
    }
}
