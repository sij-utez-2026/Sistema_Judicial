package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.model.HistorialAudiencia;
import mx.edu.utez.sij.audiencias.model.DesarrolloAudiencia;
import mx.edu.utez.sij.audiencias.model.ParticipanteAudiencia;
import mx.edu.utez.sij.audiencias.service.HistorialAudienciasService;

import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/audiencias/historial")
public class HistorialAudienciasServlet extends HttpServlet {

    private final HistorialAudienciasService historialService =
            new HistorialAudienciasService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");

        String accion = request.getParameter("accion");

        boolean consultaDetalles =
                "detalles".equals(accion);

        UsuarioSesion usuario = Acceso.usuario(request);

        if (usuario == null) {

            if (consultaDetalles) {

                responderErrorJson(
                        response,
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "La sesión ha expirado."
                );

            } else {

                response.sendRedirect(
                        request.getContextPath() + "/login"
                );
            }

            return;
        }

        if (!"user_Aud".equals(usuario.getTabla()) ||
                !"AUDIENCIAS_ABOGADO".equals(usuario.getRol())) {

            if (consultaDetalles) {

                responderErrorJson(
                        response,
                        HttpServletResponse.SC_FORBIDDEN,
                        "No tienes permisos para realizar esta consulta."
                );

            } else {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN
                );
            }

            return;
        }

        int idAbogado =
                Math.toIntExact(usuario.getId());

        if (consultaDetalles) {

            consultarDetalles(
                    request,
                    response,
                    idAbogado
            );

            return;
        }

        if (accion != null && !accion.isBlank()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST
            );

            return;
        }

        try {

            cargarDatos(request, idAbogado);

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/historialAudiencias"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al consultar el historial de audiencias.",
                    e
            );
        }
    }

    private void cargarDatos(
            HttpServletRequest request,
            int idAbogado)
            throws SQLException {

        List<HistorialAudiencia> historial =
                historialService.listarHistorial(idAbogado);

        request.setAttribute(
                "historial",
                historial
        );

        request.setAttribute(
                "totalHistorial",
                historial.size()
        );

        request.setAttribute(
                "totalCelebradas",
                historialService.contarCelebradas(historial)
        );

        request.setAttribute(
                "totalConcluidos",
                historialService.contarConcluidos(historial)
        );

        request.setAttribute(
                "totalSuspendidas",
                historialService.contarSuspendidas(historial)
        );

        request.setAttribute(
                "totalReprogramadas",
                historialService.contarReprogramadas(historial)
        );

        request.setAttribute(
                "materias",
                historialService.obtenerMaterias(historial)
        );
    }

    private void consultarDetalles(
            HttpServletRequest request,
            HttpServletResponse response,
            int idAbogado)
            throws IOException {

        String valorId =
                request.getParameter("idAudiencia");

        int idAudiencia;

        try {

            idAudiencia = Integer.parseInt(valorId);

            if (idAudiencia <= 0) {

                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            responderErrorJson(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "La audiencia no es válida."
            );

            return;
        }

        try {

            DesarrolloAudiencia desarrollo =
                    historialService.obtenerDetalles(
                            idAudiencia,
                            idAbogado
                    );

            String json =
                    generarJsonDetalles(desarrollo);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(json);

        } catch (IllegalArgumentException e) {

            responderErrorJson(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "La audiencia no está disponible en el historial."
            );

        } catch (SQLException e) {

            log(
                    "Error al consultar los detalles del historial.",
                    e
            );

            responderErrorJson(
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No fue posible consultar los detalles."
            );
        }
    }

    private String generarJsonDetalles(
            DesarrolloAudiencia desarrollo) {

        StringBuilder json = new StringBuilder();

        json.append("{");

        json.append("\"exito\":true,");

        json.append("\"declaracionDemandante\":")
                .append(
                        convertirTextoJson(
                                desarrollo.getDeclaracionDemandante()
                        )
                )
                .append(",");

        json.append("\"declaracionDemandado\":")
                .append(
                        convertirTextoJson(
                                desarrollo.getDeclaracionDemandado()
                        )
                )
                .append(",");

        json.append("\"declaracionRepresentantes\":")
                .append(
                        convertirTextoJson(
                                desarrollo.getDeclaracionRepresentantes()
                        )
                )
                .append(",");

        json.append("\"actaAudiencia\":")
                .append(
                        convertirTextoJson(
                                desarrollo.getActaAudiencia()
                        )
                )
                .append(",");

        json.append("\"participantes\":[");

        List<ParticipanteAudiencia> participantes =
                desarrollo.getParticipantes();

        if (participantes != null) {

            for (int i = 0; i < participantes.size(); i++) {

                ParticipanteAudiencia participante =
                        participantes.get(i);

                if (i > 0) {

                    json.append(",");
                }

                json.append("{");

                json.append("\"nombre\":")
                        .append(
                                convertirTextoJson(
                                        participante.getNombre()
                                )
                        )
                        .append(",");

                json.append("\"apellidoPaterno\":")
                        .append(
                                convertirTextoJson(
                                        participante.getApellidoPaterno()
                                )
                        )
                        .append(",");

                json.append("\"apellidoMaterno\":")
                        .append(
                                convertirTextoJson(
                                        participante.getApellidoMaterno()
                                )
                        )
                        .append(",");

                json.append("\"rolParticipante\":")
                        .append(
                                convertirTextoJson(
                                        participante.getRolParticipante()
                                )
                        )
                        .append(",");

                json.append("\"asistencia\":");

                if (participante.getAsistencia() == null) {

                    json.append("null");

                } else {

                    json.append(
                            participante.getAsistencia()
                    );
                }

                json.append(",");

                json.append("\"motivoAusencia\":")
                        .append(
                                convertirTextoJson(
                                        participante.getMotivoAusencia()
                                )
                        )
                        .append(",");

                json.append("\"obligatorio\":")
                        .append(
                                participante.isObligatorio()
                        );

                json.append("}");
            }
        }

        json.append("]");

        json.append("}");

        return json.toString();
    }

    private void responderErrorJson(
            HttpServletResponse response,
            int estado,
            String mensaje)
            throws IOException {

        response.setStatus(estado);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                "{\"exito\":false,\"mensaje\":"
                        + convertirTextoJson(mensaje)
                        + "}"
        );
    }

    private String convertirTextoJson(String texto) {

        if (texto == null) {

            return "null";
        }

        StringBuilder resultado =
                new StringBuilder("\"");

        for (int i = 0; i < texto.length(); i++) {

            char caracter = texto.charAt(i);

            switch (caracter) {

                case '"':
                    resultado.append("\\\"");
                    break;

                case '\\':
                    resultado.append("\\\\");
                    break;

                case '\n':
                    resultado.append("\\n");
                    break;

                case '\r':
                    resultado.append("\\r");
                    break;

                case '\t':
                    resultado.append("\\t");
                    break;

                case '\b':
                    resultado.append("\\b");
                    break;

                case '\f':
                    resultado.append("\\f");
                    break;

                default:

                    if (caracter < 32) {

                        resultado.append(
                                String.format(
                                        "\\u%04x",
                                        (int) caracter
                                )
                        );

                    } else {

                        resultado.append(caracter);
                    }

                    break;
            }
        }

        resultado.append("\"");

        return resultado.toString();
    }
}