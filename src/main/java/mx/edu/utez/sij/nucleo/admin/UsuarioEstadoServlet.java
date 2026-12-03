package mx.edu.utez.sij.nucleo.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;

/**
 * Baja o reactivación de un usuario (INTEGRADORES). No se borra: Status = FALSE, y ya no puede iniciar sesión
 * (si tenía la sesión abierta, la pierde en su siguiente clic: FiltroNucleo revisa Status en cada petición).
 * URL: POST /admin/usuarios/estado (tabla, id, activo=true|false). Solo SISTEMA_ADMIN.
 */
@WebServlet("/admin/usuarios/estado")
public class UsuarioEstadoServlet extends HttpServlet {

    private final UsuarioSistemaDao dao = new UsuarioSistemaDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String tabla = Parametros.texto(request, "tabla");
        Long id = Parametros.numero(request, "id");
        boolean activo = Parametros.booleano(request, "activo");
        String error = dao.cambiarEstado(tabla, id, activo, Acceso.usuario(request));
        if (error == null) {
            FlashMessage.exito(request, activo ? "Usuario reactivado" : "Usuario dado de baja",
                    activo ? "Ya puede iniciar sesión." : "Ya no puede iniciar sesión.");
            Vistas.redirigir(request, response, "/admin/usuarios");
            return;
        }
        FlashMessage.error(request, error);
        if (!RolSistema.esTablaValida(tabla) || id == null) {
            Vistas.redirigir(request, response, "/admin/usuarios");
            return;
        }
        Vistas.redirigir(request, response, "/admin/usuarios/editar?tabla=" + tabla + "&id=" + id);
    }
}
