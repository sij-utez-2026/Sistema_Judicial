package mx.edu.utez.sij.nucleo.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;

/**
 * Usuarios del sistema (todos los módulos) para el administrador general (INTEGRADORES). docs/ARQUITECTURA.md 7.3.
 * URL: GET /admin/usuarios?q=&rol=&estado=activo|inactivo&page=   (solo SISTEMA_ADMIN: lo revisa FiltroNucleo)
 * Vista: WEB-INF/jsp/nucleo/admin/usuarios/lista.jsp
 */
@WebServlet("/admin/usuarios")
public class UsuariosListarServlet extends HttpServlet {

    private final UsuarioSistemaDao dao = new UsuarioSistemaDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String q = Parametros.texto(request, "q");
        String rol = Parametros.texto(request, "rol");
        String estado = Parametros.texto(request, "estado");
        Boolean activo = "activo".equals(estado) ? Boolean.TRUE : "inactivo".equals(estado) ? Boolean.FALSE : null;
        int page = Parametros.entero(request, "page", 0);

        request.setAttribute("pagina", dao.buscar(q, RolSistema.deTexto(rol) == null ? null : rol, activo, page));
        request.setAttribute("rolesAgrupados", RolSistema.agrupados(null));
        request.setAttribute("q", q);
        request.setAttribute("rol", rol);
        request.setAttribute("estado", estado);
        request.setAttribute("hayFiltros", q != null || rol != null || activo != null);
        Vistas.mostrar(request, response, "nucleo/admin/usuarios/lista");
    }
}
