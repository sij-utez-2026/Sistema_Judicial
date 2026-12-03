package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.audiencias.service.NotificacionService;

import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/audiencias/notificaciones")
public class NotificacionesServlet extends HttpServlet {

    private final NotificacionService notificacionService =
            new NotificacionService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        UsuarioSesion usuario = Acceso.usuario(request);

        if (usuario == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return;
        }

        if (!"user_Aud".equals(usuario.getTabla()) ||
                (!"AUDIENCIAS_ADMIN".equals(usuario.getRol()) &&
                        !"AUDIENCIAS_ABOGADO".equals(usuario.getRol()))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

            return;
        }

        try {

            List<AudienciaRecibida> notificaciones =
                    notificacionService.listar(
                            Math.toIntExact(usuario.getId()),
                            usuario.getRol()
                    );

            request.setAttribute(
                    "notificaciones",
                    notificaciones
            );

            request.setAttribute(
                    "totalNotificaciones",
                    notificaciones.size()
            );

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/notificaciones"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al consultar las notificaciones.",
                    e
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );
        }
    }
}