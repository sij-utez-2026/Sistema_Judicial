package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.model.Bitacora;
import mx.edu.utez.sij.audiencias.service.BitacoraService;

import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/audiencias/bitacora")
public class BitacoraServlet extends HttpServlet {

    private final BitacoraService bitacoraService =
            new BitacoraService();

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
                !"AUDIENCIAS_ADMIN".equals(usuario.getRol())) {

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

        try {

            cargarDatos(request);

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/AbogadosAudiencias/bitacora"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al consultar la bitácora.", e
            );
        }
    }

    private void cargarDatos(
            HttpServletRequest request)
            throws SQLException {

        List<Bitacora> registros =
                bitacoraService.listar();

        request.setAttribute(
                "registros",
                registros
        );

        request.setAttribute(
                "totalRegistros",
                registros.size()
        );

        request.setAttribute(
                "totalConsultas",
                bitacoraService.contarPorOperacion(
                        registros, "CONSULTA"
                )
        );

        request.setAttribute(
                "totalCreaciones",
                bitacoraService.contarPorOperacion(
                        registros, "CREACION"
                )
        );

        request.setAttribute(
                "totalEdiciones",
                bitacoraService.contarPorOperacion(
                        registros, "EDICION"
                )
        );

        request.setAttribute(
                "totalFinalizaciones",
                bitacoraService.contarPorOperacion(
                        registros, "FINALIZACION"
                )
        );
    }
}