package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.model.Perfil;
import mx.edu.utez.sij.audiencias.service.PerfilService;

import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/audiencias/perfil")
public class PerfilServlet extends HttpServlet {

    private final PerfilService perfilService =
            new PerfilService();

    private boolean verificarPermisos(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        UsuarioSesion usuario = Acceso.usuario(request);

        if (usuario == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return false;
        }

        if (!"user_Aud".equals(usuario.getTabla()) ||
                (!"AUDIENCIAS_ADMIN".equals(usuario.getRol()) &&
                        !"AUDIENCIAS_ABOGADO".equals(usuario.getRol()))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

            return false;
        }

        return true;
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!verificarPermisos(request, response)) {
            return;
        }

        response.setHeader("Cache-Control", "no-store");

        UsuarioSesion usuario = Acceso.usuario(request);

        int idUsuario =
                Math.toIntExact(usuario.getId());

        try {

            Perfil perfil = perfilService.buscarPorId(
                    idUsuario
            );

            if (!usuario.getRol().equals(perfil.getRol())) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN
                );

                return;
            }

            request.setAttribute("perfil", perfil);

            request.setAttribute(
                    "esAbogado",
                    "AUDIENCIAS_ABOGADO".equals(perfil.getRol())
            );

            request.setAttribute(
                    "esAdministrador",
                    "AUDIENCIAS_ADMIN".equals(perfil.getRol())
            );

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/perfil"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al consultar el perfil.",
                    e
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        if (!verificarPermisos(request, response)) {
            return;
        }

        request.setCharacterEncoding("UTF-8");

        response.setHeader("Cache-Control", "no-store");

        UsuarioSesion usuario = Acceso.usuario(request);

        int idUsuario =
                Math.toIntExact(usuario.getId());

        String accion = request.getParameter("accion");

        try {

            if (!"actualizar".equals(accion)) {

                throw new IllegalArgumentException(
                        "La acción no es válida."
                );
            }

            Perfil perfilActual =
                    perfilService.buscarPorId(idUsuario);

            if (!usuario.getRol().equals(perfilActual.getRol())) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN
                );

                return;
            }

            Perfil perfil = obtenerDatosPerfil(
                    request,
                    perfilActual.getRol()
            );

            perfilService.actualizar(
                    perfil,
                    idUsuario
            );

            FlashMessage.exito(
                    request,
                    "Perfil actualizado correctamente.",
                    null
            );

        } catch (IllegalArgumentException e) {

            FlashMessage.error(
                    request,
                    e.getMessage()
            );

        } catch (SQLException e) {

            getServletContext().log(
                    "Error al actualizar el perfil.",
                    e
            );

            FlashMessage.error(
                    request,
                    "No se pudo actualizar el perfil."
            );
        }

        response.sendRedirect(
                request.getContextPath() +
                        "/audiencias/perfil"
        );
    }

    private Perfil obtenerDatosPerfil(
            HttpServletRequest request,
            String rol) {

        Perfil perfil = new Perfil();

        if ("AUDIENCIAS_ADMIN".equals(rol)) {

            perfil.setNombre(
                    obtenerTexto(request, "nombre")
            );

            perfil.setApellidoPaterno(
                    obtenerTexto(request, "apellidoPaterno")
            );

            perfil.setApellidoMaterno(
                    obtenerTexto(request, "apellidoMaterno")
            );
        }

        perfil.setTelefono(
                obtenerTexto(request, "telefono")
        );

        return perfil;
    }

    private String obtenerTexto(
            HttpServletRequest request,
            String parametro) {

        String valor = request.getParameter(parametro);

        return valor == null ? "" : valor.trim();
    }
}