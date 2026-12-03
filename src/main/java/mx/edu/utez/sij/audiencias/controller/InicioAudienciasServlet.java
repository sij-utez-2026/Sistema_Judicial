package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.model.Dashboard;
import mx.edu.utez.sij.audiencias.model.DashboardAbogado;
import mx.edu.utez.sij.audiencias.service.DashboardService;
import mx.edu.utez.sij.audiencias.service.DashboardAbogadoService;

import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/audiencias")
public class InicioAudienciasServlet extends HttpServlet {

    private final DashboardService dashboardService =
            new DashboardService();

    private final DashboardAbogadoService dashboardAbogadoService =
            new DashboardAbogadoService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioSesion usuario = Acceso.usuario(request);

        if (usuario == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return;
        }

        boolean adminGeneral =
                usuario.isAdministradorGeneral();

        if (!adminGeneral &&
                (!"user_Aud".equals(usuario.getTabla()) ||
                        (!"AUDIENCIAS_ADMIN".equals(usuario.getRol()) &&
                                !"AUDIENCIAS_ABOGADO".equals(usuario.getRol())))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        try {

            if (adminGeneral ||
                    "AUDIENCIAS_ADMIN".equals(usuario.getRol())) {

                Dashboard dashboard;

                if (adminGeneral) {

                    dashboard =
                            dashboardService.obtenerDashboard();

                } else {

                    int idAdministrador =
                            Math.toIntExact(usuario.getId());

                    dashboard =
                            dashboardService.obtenerDashboard(
                                    idAdministrador
                            );
                }

                request.setAttribute(
                        "dashboard",
                        dashboard
                );

                Vistas.mostrar(
                        request,
                        response,
                        "audiencias/inicio"
                );

            } else if ("AUDIENCIAS_ABOGADO".equals(usuario.getRol())) {

                int idAbogado =
                        Math.toIntExact(usuario.getId());

                DashboardAbogado dashboard =
                        dashboardAbogadoService.obtenerDashboard(
                                idAbogado
                        );

                request.setAttribute(
                        "dashboard",
                        dashboard
                );

                Vistas.mostrar(
                        request,
                        response,
                        "audiencias/inicioAbogado"
                );
            }

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    e.getMessage()
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al cargar el panel de audiencias.",
                    e
            );
        }
    }
}