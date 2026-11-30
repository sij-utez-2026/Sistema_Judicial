package mx.edu.utez.sij.oficialia.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;
import mx.edu.utez.sij.oficialia.model.Oficialia;
import mx.edu.utez.sij.oficialia.model.dao.DemandaDao;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/oficialia/demandas/dictaminar")
public class DemandaDictaminarServlet extends HttpServlet {

    private final DemandaDao demandaDao = new DemandaDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirOperativo(request, response);
        if (usuario == null) {
            return;
        }
        Oficialia oficialia = OficialiaAuth.cargarContextoOperativo(request, usuario);
        String claveScope = OficialiaAuth.resolverClaveScope(usuario, oficialia);

        String folio = Parametros.texto(request, "folio");
        String accion = Parametros.texto(request, "accion");

        if (folio == null || folio.isBlank()) {
            FlashMessage.error(request, "No se especificó el folio a dictaminar.");
            Vistas.redirigir(request, response, "/oficialia/demandas");
            return;
        }

        if ("procedente".equalsIgnoreCase(accion)) {
            Long idMesa = parsearLongOpcional(Parametros.texto(request, "idMesa"));
            String error = demandaDao.dictaminarProcedente(folio, claveScope, idMesa, usuario.getId());
            if (error != null) {
                FlashMessage.error(request, error);
            } else {
                FlashMessage.exito(request, "Demanda marcada como procedente",
                        "Se generó el número de expediente y se turnó a la mesa de audiencia correspondiente.");
            }
        } else if ("improcedente".equalsIgnoreCase(accion)) {
            String motivo = Parametros.texto(request, "motivo");
            String error = demandaDao.dictaminarImprocedente(folio, claveScope, motivo, usuario.getId());
            if (error != null) {
                FlashMessage.error(request, error);
            } else {
                FlashMessage.exito(request, "Demanda marcada como improcedente",
                        "El motivo de improcedencia quedó registrado en la bitácora del folio.");
            }
        } else {
            FlashMessage.error(request, "No se reconoció el dictamen solicitado.");
        }

        Vistas.redirigir(request, response,
                "/oficialia/demandas/detalle?folio=" + URLEncoder.encode(folio.trim(), StandardCharsets.UTF_8));
    }

    private Long parsearLongOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
