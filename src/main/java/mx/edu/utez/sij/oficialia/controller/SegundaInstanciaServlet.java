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
import mx.edu.utez.sij.oficialia.model.ExpedienteOficialia;
import mx.edu.utez.sij.oficialia.model.Oficialia;
import mx.edu.utez.sij.oficialia.model.SalaDisponible;
import mx.edu.utez.sij.oficialia.model.dao.ExpedienteOficialiaDao;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/oficialia/segunda-instancia")
public class SegundaInstanciaServlet extends HttpServlet {

    private final ExpedienteOficialiaDao expedienteDao = new ExpedienteOficialiaDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirOperativo(request, response);
        if (usuario == null) {
            return;
        }
        Oficialia oficialia = OficialiaAuth.cargarContextoOperativo(request, usuario);
        String claveScope = OficialiaAuth.resolverClaveScope(usuario, oficialia);

        String numExpediente = Parametros.texto(request, "numExpediente");
        if (numExpediente != null && !numExpediente.isBlank()) {
            request.setAttribute("buscado", Boolean.TRUE);
            request.setAttribute("numExpedienteFiltro", numExpediente.trim());
            ExpedienteOficialia expediente = expedienteDao.buscarPorNumero(numExpediente, claveScope);
            request.setAttribute("expediente", expediente);
            if (expediente != null && expediente.isConcluido() && !expediente.isEnSegundaInstancia()) {
                List<SalaDisponible> salas = expedienteDao.listarSalasActivas(expediente.getClaveDistrito());
                request.setAttribute("salas", salas);
            }
        }

        Vistas.mostrar(request, response, "oficialia/segundaInstancia");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirOperativo(request, response);
        if (usuario == null) {
            return;
        }
        Oficialia oficialia = OficialiaAuth.cargarContextoOperativo(request, usuario);
        String claveScope = OficialiaAuth.resolverClaveScope(usuario, oficialia);

        String numExpediente = Parametros.texto(request, "numExpediente");
        String idSalaTxt = Parametros.texto(request, "idSala");

        long idSala = 0;
        try {
            idSala = Long.parseLong(idSalaTxt != null ? idSalaTxt.trim() : "");
        } catch (NumberFormatException ignored) {
            idSala = 0;
        }

        String error = expedienteDao.enviarASegundaInstancia(numExpediente, idSala, claveScope, usuario.getId());
        if (error != null) {
            FlashMessage.error(request, error);
        } else {
            FlashMessage.exito(request, "Expediente turnado a segunda instancia",
                    "El expediente " + numExpediente + " quedó registrado y enviado a la sala seleccionada.");
        }

        String query = numExpediente != null && !numExpediente.isBlank()
                ? "?numExpediente=" + URLEncoder.encode(numExpediente.trim(), StandardCharsets.UTF_8)
                : "";
        Vistas.redirigir(request, response, "/oficialia/segunda-instancia" + query);
    }
}
