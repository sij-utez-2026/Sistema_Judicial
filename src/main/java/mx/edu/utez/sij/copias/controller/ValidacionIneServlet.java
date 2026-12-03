package mx.edu.utez.sij.copias.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.copias.Copias;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.service.ValidacionService.IneDescarga;
import mx.edu.utez.sij.copias.sesion.UsuarioCopias;
import mx.edu.utez.sij.copias.temporal.AccesoTemporal;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * La INE de una solicitud privada (desde {@code solicitud_copia_Cop.solicitante_ine}).
 * Nunca tiene URL pública ni aparece en el comprobante.
 * El tipo MIME y la extensión ({@code INE-<folio>.<ext>}) se detectan por los primeros bytes del BLOB.
 * URL: GET /copias/validacion/ine?id=5[&descargar=1]
 */
@WebServlet("/copias/validacion/ine")
public class ValidacionIneServlet extends HttpServlet {

    private final AccesoTemporal acceso = Copias.acceso();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        UsuarioCopias usuario = acceso.exigirOperacion(request, response);
        if (usuario == null) {
            return;
        }
        SolicitudCopia solicitud = ValidacionDetalleServlet.privada(Parametros.numero(request, "id"));
        if (solicitud == null) {
            Vistas.noEncontrado(response);
            return;
        }
        IneDescarga ine;
        try {
            ine = Copias.validacionService().ine(solicitud.getId());
        } catch (ReglaNegocioException e) {
            Vistas.noEncontrado(response);
            return;
        }
        String disposicion = "1".equals(request.getParameter("descargar")) ? "attachment" : "inline";
        String nombre = ine.nombreDescarga();
        response.setContentType(ine.tipo().getMimeType());
        response.setHeader("Content-Disposition", disposicion + "; filename=\"" + nombre + "\"; filename*=UTF-8''"
                + URLEncoder.encode(nombre, StandardCharsets.UTF_8).replace("+", "%20"));
        response.setContentLength(ine.contenido().length);
        response.getOutputStream().write(ine.contenido());
    }
}
