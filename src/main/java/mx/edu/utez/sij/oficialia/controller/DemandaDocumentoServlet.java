package mx.edu.utez.sij.oficialia.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.oficialia.model.DocumentoDemanda;
import mx.edu.utez.sij.oficialia.model.Oficialia;
import mx.edu.utez.sij.oficialia.model.dao.DemandaDao;

import java.io.IOException;
import java.io.OutputStream;

@WebServlet("/oficialia/demandas/documento")
public class DemandaDocumentoServlet extends HttpServlet {

    private final DemandaDao demandaDao = new DemandaDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirOperativo(request, response);
        if (usuario == null) {
            return;
        }
        Oficialia oficialia = OficialiaAuth.cargarContextoOperativo(request, usuario);
        String claveScope = OficialiaAuth.resolverClaveScope(usuario, oficialia);

        String idTxt = Parametros.texto(request, "id");
        long idDocumento;
        try {
            idDocumento = Long.parseLong(idTxt != null ? idTxt.trim() : "");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        DocumentoDemanda doc = demandaDao.obtenerDocumento(idDocumento, claveScope);
        if (doc == null || doc.getContenido() == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "inline; filename=\"Anexo_" + doc.getId() + ".pdf\"");
        response.setContentLength(doc.getContenido().length);
        try (OutputStream out = response.getOutputStream()) {
            out.write(doc.getContenido());
        }
    }
}

