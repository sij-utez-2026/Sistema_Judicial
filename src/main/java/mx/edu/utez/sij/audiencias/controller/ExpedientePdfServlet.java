package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.service.DesarrolloAudienciaService;
import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/audiencias/expediente-pdf")
public class ExpedientePdfServlet extends HttpServlet {

    private final DesarrolloAudienciaService desarrolloService =
            new DesarrolloAudienciaService();

    @Override
    protected void doGet(
            HttpServletRequest request,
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

        if (!esAbogado(usuario)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

            return;
        }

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

        try {

            byte[] pdf =
                    desarrolloService.obtenerPdfExpediente(
                            idAudiencia,
                            idAbogado
                    );

            response.setContentType("application/pdf");

            String disposicion =
                    "true".equals(
                            request.getParameter("descargar")
                    )
                            ? "attachment"
                            : "inline";

            response.setHeader(
                    "Content-Disposition",
                    disposicion + "; filename=\"Expediente-"
                            + idAudiencia + ".pdf\""
            );

            response.setHeader(
                    "X-Content-Type-Options",
                    "nosniff"
            );

            response.setContentLength(pdf.length);

            response.getOutputStream().write(pdf);

            response.getOutputStream().flush();

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (SQLException | IllegalStateException e) {

            throw new ServletException(
                    "Error al generar el PDF del expediente.",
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
}