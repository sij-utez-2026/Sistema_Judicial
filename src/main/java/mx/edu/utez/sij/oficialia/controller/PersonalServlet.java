package mx.edu.utez.sij.oficialia.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.Contrasena;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;
import mx.edu.utez.sij.oficialia.model.Oficialia;
import mx.edu.utez.sij.oficialia.model.Usuario;
import mx.edu.utez.sij.oficialia.model.dao.PersonalDao;

import java.io.IOException;
import java.util.List;

/**
 * Espacio exclusivo del Administrador de Oficialía (OFICIALIA_ADMIN)
 * para registrar, editar y activar o desactivar trabajadores de su oficialía.
 */
@WebServlet("/oficialia/personal")
public class PersonalServlet extends HttpServlet {

    private final PersonalDao personalDao = new PersonalDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion sesion = OficialiaAuth.exigirAdminOficialia(request, response);
        if (sesion == null) {
            return;
        }

        Oficialia oficialia = personalDao.obtenerOficialiaDeUsuario(sesion.getId());
        String query = Parametros.texto(request, "q");
        List<Usuario> trabajadores = oficialia == null
                ? List.of()
                : personalDao.listarPorOficialia(oficialia.getClave(), query);

        long activos = trabajadores.stream().filter(Usuario::isActivo).count();
        long inactivos = trabajadores.size() - activos;

        if (oficialia == null) {
            request.setAttribute("error", "Tu cuenta no tiene una oficialía asignada. Solicita al Administrador General que te vincule a una oficialía.");
        }
        request.setAttribute("oficialiaActual", oficialia);
        request.setAttribute("trabajadores", trabajadores);
        request.setAttribute("totalTrabajadores", trabajadores.size());
        request.setAttribute("totalActivos", activos);
        request.setAttribute("totalInactivos", inactivos);
        request.setAttribute("query", query);
        Vistas.mostrar(request, response, "oficialia/personal");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion sesion = OficialiaAuth.exigirAdminOficialia(request, response);
        if (sesion == null) {
            return;
        }

        Oficialia oficialia = personalDao.obtenerOficialiaDeUsuario(sesion.getId());
        if (oficialia == null) {
            FlashMessage.error(request, "No tienes una oficialía asignada para administrar personal.");
            Vistas.redirigir(request, response, "/oficialia/personal");
            return;
        }

        String action = Parametros.texto(request, "action");
        String error = null;

        if ("crear".equals(action)) {
            Usuario trabajador = leerTrabajador(request);
            String contrasena = Parametros.crudo(request, "contrasena");
            error = Contrasena.validarNueva(contrasena);
            if (error == null) {
                error = personalDao.registrarTrabajador(oficialia.getClave(), trabajador, Contrasena.cifrar(contrasena));
            }
            if (error == null) {
                FlashMessage.exito(request, "Trabajador registrado",
                        trabajador.getNombreCompleto() + " (" + trabajador.getCorreo() + ") quedó activo en la oficialía.");
            }
        } else if ("editar".equals(action)) {
            Long idUsuario = Parametros.numero(request, "idUsuario");
            Usuario trabajador = leerTrabajador(request);
            trabajador.setId(idUsuario == null ? 0 : idUsuario);
            String nuevaContrasena = Parametros.crudo(request, "contrasena");
            String contrasenaCifrada = null;
            if (nuevaContrasena != null && !nuevaContrasena.isEmpty()) {
                error = Contrasena.validarNueva(nuevaContrasena);
                if (error == null) {
                    contrasenaCifrada = Contrasena.cifrar(nuevaContrasena);
                }
            }
            if (error == null) {
                error = personalDao.actualizarTrabajador(oficialia.getClave(), trabajador, contrasenaCifrada);
            }
            if (error == null) {
                FlashMessage.exito(request, "Trabajador actualizado", null);
            }
        } else if ("toggle".equals(action)) {
            Long idUsuario = Parametros.numero(request, "idUsuario");
            error = personalDao.toggleEstado(oficialia.getClave(), idUsuario == null ? 0 : idUsuario);
            if (error == null) {
                FlashMessage.exito(request, "Estado actualizado", null);
            }
        }

        if (error != null) {
            FlashMessage.error(request, error);
        }
        Vistas.redirigir(request, response, "/oficialia/personal");
    }

    private Usuario leerTrabajador(HttpServletRequest request) {
        return new Usuario(
                Parametros.texto(request, "nombre"),
                Parametros.texto(request, "apellidoPaterno"),
                Parametros.texto(request, "apellidoMaterno"),
                Parametros.texto(request, "correo"),
                PersonalDao.ROL_PERSONAL
        );
    }
}
