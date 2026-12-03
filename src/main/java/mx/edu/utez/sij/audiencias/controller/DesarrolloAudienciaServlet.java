package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.model.DesarrolloAudiencia;
import mx.edu.utez.sij.audiencias.model.ParticipanteAudiencia;
import mx.edu.utez.sij.audiencias.service.DesarrolloAudienciaService;
import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.contratos.Contratos;
import mx.edu.utez.sij.nucleo.contratos.peritajes.DictamenDto;
import mx.edu.utez.sij.nucleo.web.Vistas;
import mx.edu.utez.sij.nucleo.web.FlashMessage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/audiencias/desarrollo")
public class DesarrolloAudienciaServlet extends HttpServlet {

    private final DesarrolloAudienciaService desarrolloService =
            new DesarrolloAudienciaService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        UsuarioSesion usuario = Acceso.usuario(request);

        if (usuario == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return;
        }

        if (!esAbogado(usuario)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        try {

            int idAbogado =
                    Math.toIntExact(usuario.getId());

            int idAudiencia =
                    obtenerIdentificador(
                            request,
                            "idAudiencia"
                    );

            cargarDatos(
                    request,
                    idAudiencia,
                    idAbogado
            );

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/desarrolloAudiencia"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al consultar el desarrollo de la audiencia.",
                    e
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        UsuarioSesion usuario = Acceso.usuario(request);

        if (usuario == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return;
        }

        if (!esAbogado(usuario)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        int idAbogado =
                Math.toIntExact(usuario.getId());

        int idAudiencia;

        try {

            idAudiencia = obtenerIdentificador(
                    request,
                    "idAudiencia"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

            return;
        }

        String accion = request.getParameter("accion");

        try {

            if (accion == null || accion.isBlank()) {

                throw new IllegalArgumentException(
                        "La acción es obligatoria."
                );
            }

            switch (accion) {

                case "registrarParticipante":

                    registrarParticipante(
                            request,
                            idAudiencia,
                            idAbogado
                    );

                    break;

                case "registrarAsistencia":

                    registrarAsistencia(
                            request,
                            idAudiencia,
                            idAbogado
                    );

                    break;

                case "guardarActaAutomaticamente":

                    guardarActa(request, idAudiencia, idAbogado);

                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    response.getWriter().write("{\"guardado\":true}");

                    return;

                case "guardarActa":

                    guardarActa(
                            request,
                            idAudiencia,
                            idAbogado
                    );

                    break;

                case "solicitarPerito":

                    desarrolloService.solicitarPerito(
                            idAudiencia,
                            idAbogado
                    );

                    break;

                case "finalizarAudiencia":

                    desarrolloService.finalizarAudiencia(
                            idAudiencia,
                            idAbogado
                    );

                    response.sendRedirect(
                            request.getContextPath()
                                    + "/audiencias/mis-audiencias"
                    );

                    return;

                case "vistaPreviaPdf": {

                    var vista = desarrolloService.obtenerVistaPreviaPdf(
                            idAudiencia,
                            idAbogado,
                            request.getParameter("resolucion"),
                            request.getParameter("sentido")
                    );


                    response.setHeader("X-Revision-Pdf", vista.token());
                    response.setHeader("X-Content-Type-Options", "nosniff");
                    response.setContentType("application/pdf");
                    response.setHeader("Content-Disposition",
                            "inline; filename=\"Borrador-" + idAudiencia + ".pdf\"");
                    response.setContentLength(vista.pdf().length);
                    response.getOutputStream().write(vista.pdf());
                    response.getOutputStream().flush();
                    return;
                }

                case "concluirDemanda": {
                    byte[] pdf = desarrolloService.concluirDemanda(idAudiencia, idAbogado,
                            request.getParameter("resolucion"), request.getParameter("sentido"));
                    FlashMessage.exito(request, "Demanda concluida correctamente.",
                            "Puedes consultar el documento final desde Historial.");
                    response.setContentType("application/pdf");
                    response.setHeader("Content-Disposition", "attachment; filename=\"Expediente-" + idAudiencia + ".pdf\"");
                    response.setHeader("X-Content-Type-Options", "nosniff");
                    response.setContentLength(pdf.length);
                    response.getOutputStream().write(pdf);
                    return;
                }

                case "suspenderAudiencia":

                    suspenderAudiencia(
                            request,
                            response,
                            idAudiencia,
                            idAbogado
                    );

                    return;

                default:

                    throw new IllegalArgumentException(
                            "La acción solicitada no es válida."
                    );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/audiencias/desarrollo?idAudiencia="
                            + idAudiencia
            );

        } catch (IllegalArgumentException e) {

            if ("concluirDemanda".equals(accion)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("text/plain;charset=UTF-8");
                response.getWriter().write(e.getMessage());
                return;
            }

            if ("vistaPreviaPdf".equals(accion)) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                return;
            }

            if ("guardarActaAutomaticamente".equals(accion)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write("{\"guardado\":false}");
                return;
            }

            request.setAttribute(
                    "mensajeError",
                    e.getMessage()
            );

            mostrarVistaConError(
                    request,
                    response,
                    idAudiencia,
                    idAbogado
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al realizar la operación de audiencia.",
                    e
            );
        }
    }

    private void cargarDatos(
            HttpServletRequest request,
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        DesarrolloAudiencia desarrollo =
                desarrolloService.obtenerDesarrollo(
                        idAudiencia,
                        idAbogado
                );

        boolean tieneAusenciasObligatorias =
                desarrolloService.tieneAusenciasObligatorias(
                        idAudiencia,
                        idAbogado
                );

        boolean tieneAsistenciasPendientes =
                desarrolloService.tieneAsistenciasPendientes(
                        idAudiencia,
                        idAbogado
                );

        request.setAttribute(
                "estadoSolicitudPerito",
                desarrolloService.consultarEstadoSolicitudPerito(
                        idAudiencia,
                        idAbogado
                )
        );

        request.setAttribute(
                "solicitudPeritoActiva",
                desarrolloService.existeSolicitudPerito(
                        idAudiencia,
                        idAbogado
                )
        );

        request.setAttribute("dictamenes", desarrolloService.consultarDictamenes(idAudiencia, idAbogado));

        // Dictámenes ENTREGADOS por los peritos de este expediente, para el botón "Ver dictamen".
        // Vienen de Peritajes por su contrato (docs/CONTRATOS.md 5.2), con el HTML ya limpio.
        request.setAttribute("dictamenesPerito",
                dictamenesDelExpediente(desarrollo.getAudiencia().getNumExpediente()));

        request.setAttribute(
                "desarrollo",
                desarrollo
        );

        request.setAttribute(
                "audiencia",
                desarrollo.getAudiencia()
        );

        request.setAttribute(
                "participantes",
                desarrollo.getParticipantes()
        );

        request.setAttribute(
                "tieneAusenciasObligatorias",
                tieneAusenciasObligatorias
        );

        request.setAttribute(
                "tieneAsistenciasPendientes",
                tieneAsistenciasPendientes
        );
    }

    private void registrarParticipante(
            HttpServletRequest request,
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        ParticipanteAudiencia participante =
                new ParticipanteAudiencia();

        participante.setNombre(
                request.getParameter("nombre")
        );

        participante.setApellidoPaterno(
                request.getParameter("apellidoPaterno")
        );

        participante.setApellidoMaterno(
                request.getParameter("apellidoMaterno")
        );

        participante.setRolParticipante(
                request.getParameter("rolParticipante")
        );

        participante.setObligatorio(
                "true".equals(
                        request.getParameter("obligatorio")
                )
        );

        desarrolloService.registrarParticipante(
                idAudiencia,
                idAbogado,
                participante
        );
    }

    private void registrarAsistencia(
            HttpServletRequest request,
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        int idParticipante =
                obtenerIdentificador(
                        request,
                        "idParticipante"
                );

        String valorAsistencia =
                request.getParameter("asistencia");

        Boolean asistencia;

        if ("true".equals(valorAsistencia)) {

            asistencia = true;

        } else if ("false".equals(valorAsistencia)) {

            asistencia = false;

        } else {

            throw new IllegalArgumentException(
                    "Debes seleccionar una asistencia válida."
            );
        }

        String motivoAusencia =
                request.getParameter("motivoAusencia");

        desarrolloService.registrarAsistencia(
                idAudiencia,
                idAbogado,
                idParticipante,
                asistencia,
                motivoAusencia
        );
    }

    private void guardarActa(
            HttpServletRequest request,
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        String declaracionDemandante =
                request.getParameter(
                        "declaracionDemandante"
                );

        String declaracionDemandado =
                request.getParameter(
                        "declaracionDemandado"
                );

        String declaracionRepresentantes =
                request.getParameter(
                        "declaracionRepresentantes"
                );

        String actaAudiencia =
                request.getParameter(
                        "actaAudiencia"
                );

        desarrolloService.guardarActa(
                idAudiencia,
                idAbogado,
                declaracionDemandante,
                declaracionDemandado,
                declaracionRepresentantes,
                actaAudiencia
        );
    }

    private void mostrarVistaConError(
            HttpServletRequest request,
            HttpServletResponse response,
            int idAudiencia,
            int idAbogado)
            throws ServletException, IOException {

        try {

            cargarDatos(
                    request,
                    idAudiencia,
                    idAbogado
            );

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/desarrolloAudiencia"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al recuperar los datos de la audiencia.",
                    e
            );
        }
    }

    private int obtenerIdentificador(
            HttpServletRequest request,
            String parametro) {

        String valor =
                request.getParameter(parametro);

        if (valor == null || valor.isBlank()) {

            throw new IllegalArgumentException(
                    "El identificador es obligatorio."
            );
        }

        try {

            int identificador =
                    Integer.parseInt(valor.trim());

            if (identificador <= 0) {

                throw new IllegalArgumentException(
                        "El identificador no es válido."
                );
            }

            return identificador;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "El identificador debe ser numérico."
            );
        }
    }

    private boolean esAbogado(
            UsuarioSesion usuario) {

        return "user_Aud".equals(usuario.getTabla())
                && "AUDIENCIAS_ABOGADO".equals(
                usuario.getRol()
        );
    }

    private void suspenderAudiencia(
            HttpServletRequest request,
            HttpServletResponse response,
            int idAudiencia,
            int idAbogado)
            throws SQLException, IOException {

        String motivo =
                request.getParameter("motivoSuspension");

        desarrolloService.suspenderAudiencia(
                idAudiencia,
                idAbogado,
                motivo
        );

        response.sendRedirect(
                request.getContextPath()
                        + "/audiencias/mis-audiencias"
        );
    }

    // Si Peritajes no responde, la audiencia se sigue mostrando: solo no aparece el botón "Ver dictamen"
    private List<DictamenDto> dictamenesDelExpediente(String numeroExpediente) {
        try {
            return Contratos.dictamenConsulta().dictamenesDeExpediente(numeroExpediente);
        } catch (RuntimeException e) {
            getServletContext().log("No se pudieron consultar los dictámenes del expediente " + numeroExpediente, e);
            return List.of();
        }
    }
}
