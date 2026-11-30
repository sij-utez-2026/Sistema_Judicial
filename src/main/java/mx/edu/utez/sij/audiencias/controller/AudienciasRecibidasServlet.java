package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.audiencias.service.AudienciaRecibidaService;
import mx.edu.utez.sij.audiencias.service.MateriaCatalogoService;
import mx.edu.utez.sij.audiencias.service.BitacoraService;

import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/audiencias/recibidas")
public class AudienciasRecibidasServlet extends HttpServlet {

    private final AudienciaRecibidaService audienciaService =
            new AudienciaRecibidaService();

    private final MateriaCatalogoService materiaService =
            new MateriaCatalogoService();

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

        try {

            cargarDatos(request);

            UsuarioSesion usuario = Acceso.usuario(request);

            bitacoraService.registrar(
                    Math.toIntExact(usuario.getId()),
                    "Consulta de audiencias recibidas",
                    "CONSULTA",
                    "Audiencias recibidas"
            );

            response.setHeader("Cache-Control", "no-store");

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/AbogadosAudiencias/audienciasRecibidas"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al consultar las audiencias recibidas.",
                    e
            );
        }
    }

    private void cargarDatos(
            HttpServletRequest request)
            throws SQLException {

        List<AudienciaRecibida> audiencias =
                audienciaService.listar();

        request.setAttribute(
                "audiencias",
                audiencias
        );

        request.setAttribute(
                "materias",
                materiaService.listarActivas()
        );

        request.setAttribute(
                "totalRecibidas",
                audienciaService.contarTotal(audiencias)
        );

        request.setAttribute(
                "totalPendientes",
                audienciaService.contarPorEstado(
                        audiencias, "PENDIENTE"
                )
        );

        request.setAttribute(
                "totalProgramadas",
                audienciaService.contarPorEstado(
                        audiencias, "PROGRAMADA"
                )
        );

        request.setAttribute(
                "totalEnProceso",
                audienciaService.contarPorEstado(
                        audiencias, "EN_PROCESO"
                )
        );

        request.setAttribute(
                "totalCelebradas",
                audienciaService.contarPorEstado(
                        audiencias, "CELEBRADA"
                )
        );

        request.setAttribute(
                "totalSuspendidas",
                audienciaService.contarPorEstado(
                        audiencias,
                        "SUSPENDIDA_POR_INASISTENCIA"
                )
        );

        request.setAttribute(
                "totalReprogramadas",
                audienciaService.contarPorEstado(
                        audiencias, "REPROGRAMADA"
                )
        );
    }
}