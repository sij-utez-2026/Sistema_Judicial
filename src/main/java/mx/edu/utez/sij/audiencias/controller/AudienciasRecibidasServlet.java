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

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Consulta: también el administrador general (solo ve)
        if (!AudienciasPermisos.verificarConsulta(request, response)) {
            return;
        }

        try {

            cargarDatos(request);

            UsuarioSesion usuario = Acceso.usuario(request);

            // bitacora_Aud.id_usuario apunta a user_Aud: el administrador general no está ahí
            if (AudienciasPermisos.esAdminAudiencias(usuario)) {
                bitacoraService.registrar(
                        Math.toIntExact(usuario.getId()),
                        "Consulta de audiencias recibidas",
                        "CONSULTA",
                        "Audiencias recibidas"
                );
            }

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