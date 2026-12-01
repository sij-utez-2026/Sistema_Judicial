package mx.edu.utez.sij.nucleo.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.Contrasena;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Validador;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.util.Map;

/**
 * Registrar un usuario de cualquier módulo (INTEGRADORES): administradores generales, administradores de cada
 * módulo y cualquier otro rol. Solo datos base; lo propio de cada módulo (especialidades del perito, cédula del
 * abogado...) se completa en cada módulo.
 * El sistema genera una contraseña temporal y se la muestra al administrador UNA sola vez en la lista.
 * URL: GET /admin/usuarios/nuevo (formulario) · POST /admin/usuarios/nuevo (guardar). Solo SISTEMA_ADMIN.
 * Vista: WEB-INF/jsp/nucleo/admin/usuarios/formulario.jsp
 */
@WebServlet("/admin/usuarios/nuevo")
public class UsuarioNuevoServlet extends HttpServlet {

    private final UsuarioSistemaDao dao = new UsuarioSistemaDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("usuarioForm", new UsuarioSistema());
        UsuarioFormSupport.datosDelFormulario(request, null);
        Vistas.mostrar(request, response, "nucleo/admin/usuarios/formulario");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        UsuarioSistema usuario = UsuarioFormSupport.leer(request);
        Map<String, String> errores = Validador.validar(usuario);
        if (errores.isEmpty()) {
            String temporal = Contrasena.generarTemporal();
            String error = dao.crear(usuario, Contrasena.cifrar(temporal));
            if (error == null) {
                FlashMessage.exito(request, "Usuario registrado", usuario.getNombreCompleto() + " · "
                        + usuario.getRolTexto() + " (" + usuario.getModuloTexto() + ") quedó activo.");
                // La contraseña temporal se muestra una sola vez (no se guarda en ningún lado sin cifrar)
                FlashMessage.agregar(request, "correoNuevo", usuario.getCorreo());
                FlashMessage.agregar(request, "contrasenaTemporal", temporal);
                FlashMessage.agregar(request, "nuevoEsPerito", RolSistema.deTexto(usuario.getRol()).isPerito());
                Vistas.redirigir(request, response, "/admin/usuarios");
                return;
            }
            request.setAttribute("error", error);
        }
        request.setAttribute("usuarioForm", usuario);
        request.setAttribute("errores", errores);
        UsuarioFormSupport.datosDelFormulario(request, null);
        Vistas.mostrar(request, response, "nucleo/admin/usuarios/formulario");
    }
}
