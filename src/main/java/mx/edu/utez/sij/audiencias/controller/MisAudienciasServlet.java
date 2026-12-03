package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.audiencias.service.MisAudienciasService;

import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet("/audiencias/mis-audiencias")
public class MisAudienciasServlet extends HttpServlet {

    private final MisAudienciasService misAudienciasService =
            new MisAudienciasService();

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

        if (!"user_Aud".equals(usuario.getTabla()) ||
                !"AUDIENCIAS_ABOGADO".equals(usuario.getRol())) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        try {

            int idAbogado =
                    Math.toIntExact(usuario.getId());

            Object mensajeExito = request.getSession()
                    .getAttribute("mensajeProgramacion");

            if (mensajeExito != null) {

                request.setAttribute(
                        "mensajeExito",
                        mensajeExito
                );

                request.getSession()
                        .removeAttribute("mensajeProgramacion");
            }

            cargarDatos(request, idAbogado);

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/misAudiencias"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al consultar las audiencias asignadas.",
                    e
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioSesion usuario = Acceso.usuario(request);

        if (usuario == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return;
        }

        if (!"user_Aud".equals(usuario.getTabla()) ||
                !"AUDIENCIAS_ABOGADO".equals(usuario.getRol())) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        int idAbogado =
                Math.toIntExact(usuario.getId());

        String accion = request.getParameter("accion");

        if ("iniciar".equals(accion)) {

            iniciarAudiencia(request, response, idAbogado);

            return;
        }

        if ("reprogramar".equals(accion)) {

            reprogramarAudiencia(request, response, idAbogado);

            return;
        }

        if (!"programar".equals(accion)) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST
            );

            return;
        }

        try {

            String numExpediente =
                    request.getParameter("numExpediente");

            String fecha =
                    request.getParameter("fecha");

            String hora =
                    request.getParameter("hora");

            if (fecha == null || fecha.isBlank() ||
                    hora == null || hora.isBlank()) {

                throw new IllegalArgumentException(
                        "La fecha y la hora son obligatorias."
                );
            }

            LocalDate fechaAudiencia =
                    LocalDate.parse(fecha);

            LocalTime horaAudiencia =
                    LocalTime.parse(hora);

            LocalDateTime fechaHoraInicio =
                    LocalDateTime.of(
                            fechaAudiencia,
                            horaAudiencia
                    );

            misAudienciasService.programarAudiencia(
                    numExpediente,
                    fechaHoraInicio,
                    idAbogado
            );

            request.getSession().setAttribute(
                    "mensajeProgramacion",
                    "La audiencia se programó correctamente."
            );

            response.sendRedirect(
                    request.getContextPath() +
                            "/audiencias/mis-audiencias"
            );

        } catch (DateTimeParseException e) {

            mostrarError(
                    request,
                    response,
                    idAbogado,
                    "La fecha o la hora no tienen un formato válido."
            );

        } catch (IllegalArgumentException e) {

            mostrarError(
                    request,
                    response,
                    idAbogado,
                    e.getMessage()
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al programar la audiencia.",
                    e
            );
        }
    }

    private void iniciarAudiencia(
            HttpServletRequest request,
            HttpServletResponse response,
            int idAbogado)
            throws ServletException, IOException {

        try {

            String valor =
                    request.getParameter("idAudiencia");

            int idAudiencia =
                    Integer.parseInt(valor);

            misAudienciasService.iniciarAudiencia(
                    idAudiencia,
                    idAbogado
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/audiencias/desarrollo?idAudiencia="
                            + idAudiencia
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                    "mensajeErrorInicio",
                    e instanceof NumberFormatException
                            ? "La audiencia no es válida."
                            : e.getMessage()
            );

            try {

                cargarDatos(request, idAbogado);

                Vistas.mostrar(
                        request,
                        response,
                        "audiencias/misAudiencias"
                );

            } catch (SQLException ex) {

                throw new ServletException(
                        "Error al consultar las audiencias.",
                        ex
                );
            }

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al iniciar la audiencia.",
                    e
            );
        }
    }

    private void mostrarError(
            HttpServletRequest request,
            HttpServletResponse response,
            int idAbogado,
            String mensaje)
            throws ServletException, IOException {

        request.setAttribute(
                "mensajeError",
                mensaje
        );

        request.setAttribute(
                "expedienteProgramacion",
                request.getParameter("numExpediente")
        );

        request.setAttribute(
                "fechaProgramacion",
                request.getParameter("fecha")
        );

        request.setAttribute(
                "horaProgramacion",
                request.getParameter("hora")
        );

        try {

            cargarDatos(request, idAbogado);

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/misAudiencias"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al consultar las audiencias.",
                    e
            );
        }
    }

    private void cargarDatos(
            HttpServletRequest request,
            int idAbogado)
            throws SQLException {

        List<AudienciaRecibida> audiencias =
                misAudienciasService.listar(idAbogado);

        request.setAttribute(
                "audiencias",
                audiencias
        );

        request.setAttribute(
                "totalAudiencias",
                misAudienciasService.contarTotal(audiencias)
        );

        request.setAttribute(
                "totalPendientes",
                misAudienciasService.contarPorEstado(
                        audiencias,
                        "PENDIENTE"
                )
        );

        request.setAttribute(
                "totalProgramadas",
                misAudienciasService.contarPorEstado(
                        audiencias,
                        "PROGRAMADA"
                )
        );

        request.setAttribute(
                "totalEnProceso",
                misAudienciasService.contarPorEstado(
                        audiencias,
                        "EN_PROCESO"
                )
        );

        request.setAttribute(
                "totalSuspendidas",
                misAudienciasService.contarPorEstado(
                        audiencias,
                        "SUSPENDIDA_POR_INASISTENCIA"
                )
        );
    }

    private void reprogramarAudiencia(
            HttpServletRequest request,
            HttpServletResponse response,
            int idAbogado)
            throws ServletException, IOException {

        try {

            String valorId =
                    request.getParameter("idAudiencia");

            String fecha =
                    request.getParameter("fecha");

            String hora =
                    request.getParameter("hora");

            if (valorId == null || valorId.isBlank()) {

                throw new IllegalArgumentException(
                        "La audiencia es obligatoria."
                );
            }

            int idAudiencia =
                    Integer.parseInt(valorId);

            if (idAudiencia <= 0) {

                throw new IllegalArgumentException(
                        "La audiencia no es válida."
                );
            }

            if (fecha == null || fecha.isBlank() ||
                    hora == null || hora.isBlank()) {

                throw new IllegalArgumentException(
                        "La nueva fecha y hora son obligatorias."
                );
            }

            LocalDate fechaAudiencia =
                    LocalDate.parse(fecha);

            LocalTime horaAudiencia =
                    LocalTime.parse(hora);

            LocalDateTime nuevaFechaHora =
                    LocalDateTime.of(
                            fechaAudiencia,
                            horaAudiencia
                    );

            misAudienciasService.reprogramarAudiencia(
                    idAudiencia,
                    idAbogado,
                    nuevaFechaHora
            );

            request.getSession().setAttribute(
                    "mensajeProgramacion",
                    "La audiencia se reprogramó correctamente."
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/audiencias/mis-audiencias"
            );

        } catch (NumberFormatException e) {

            mostrarError(
                    request,
                    response,
                    idAbogado,
                    "La audiencia no es válida."
            );

        } catch (DateTimeParseException e) {

            mostrarError(
                    request,
                    response,
                    idAbogado,
                    "La fecha o la hora no tienen un formato válido."
            );

        } catch (IllegalArgumentException e) {

            mostrarError(
                    request,
                    response,
                    idAbogado,
                    e.getMessage()
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al reprogramar la audiencia.",
                    e
            );
        }
    }
}