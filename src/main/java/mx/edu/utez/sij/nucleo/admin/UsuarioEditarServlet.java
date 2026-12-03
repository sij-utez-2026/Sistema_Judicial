package mx.edu.utez.sij.nucleo.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Validador;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.util.Map;

/**
 * Editar un administrador (INTEGRADORES): nombre y apellidos. El correo y el tipo de usuario no se cambian.
 * La baja y reactivación están en la misma pantalla (UsuarioEstadoServlet). A los usuarios que no son
 * administradores el administrador general solo los consulta (la pantalla se muestra sin poder guardar).
 * URL: GET /admin/usuarios/editar?tabla=user_Per&id=5 · POST /admin/usuarios/editar. Solo SISTEMA_ADMIN.
 * Vista: WEB-INF/jsp/nucleo/admin/usuarios/formulario.jsp
 */
@WebServlet("/admin/usuarios/editar")
public class UsuarioEditarServlet extends HttpServlet {

    private final UsuarioSistemaDao dao = new UsuarioSistemaDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        UsuarioSistema usuario = dao.getById(Parametros.texto(request, "tabla"), Parametros.numero(request, "id"));
        if (usuario == null) {
            Vistas.noEncontrado(response);
            return;
        }
        mostrar(request, response, usuario, usuario, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        UsuarioSistema actual = dao.getById(Parametros.texto(request, "tabla"), Parametros.numero(request, "id"));
        if (actual == null) {
            Vistas.noEncontrado(response);
            return;
        }
        UsuarioSistema datos = UsuarioFormSupport.leer(request);
        datos.setTabla(actual.getTabla());
        datos.setId(actual.getId());
        datos.setCorreo(actual.getCorreo());          // el correo no cambia
        datos.setRol(actual.getRol());                // el tipo de usuario tampoco
        datos.setActivo(actual.isActivo());
        Map<String, String> errores = Validador.validar(datos);
        if (errores.isEmpty()) {
            String error = dao.actualizar(datos, Acceso.usuario(request));
            if (error == null) {
                FlashMessage.exito(request, "Datos actualizados correctamente", datos.getNombreCompleto() + " · " + datos.getRolTexto());
                Vistas.redirigir(request, response, "/admin/usuarios");
                return;
            }
            request.setAttribute("error", error);
        }
        request.setAttribute("errores", errores);
        mostrar(request, response, datos, actual, null);
    }

    // formulario = lo que se muestra en los campos; actual = el usuario guardado (estado, correo)
    private void mostrar(HttpServletRequest request, HttpServletResponse response, UsuarioSistema formulario,
                         UsuarioSistema actual, String error) throws ServletException, IOException {
        request.setAttribute("usuarioForm", formulario);
        request.setAttribute("usuarioActualEditado", actual);
        request.setAttribute("edicion", true);
        if (error != null) {
            request.setAttribute("error", error);
        }
        UsuarioFormSupport.datosDelFormulario(request, actual.getTabla());
        Vistas.mostrar(request, response, "nucleo/admin/usuarios/formulario");
    }
}
