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
import mx.edu.utez.sij.oficialia.model.Demanda;
import mx.edu.utez.sij.oficialia.model.MesaDisponible;
import mx.edu.utez.sij.oficialia.model.Oficialia;
import mx.edu.utez.sij.oficialia.model.dao.DemandaDao;

import java.io.IOException;
import java.util.List;

@WebServlet("/oficialia/demandas/detalle")
public class DemandaDetalleServlet extends HttpServlet {

    private final DemandaDao demandaDao = new DemandaDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirConsultaDemandas(request, response);
        if (usuario == null) {
            return;
        }
        Oficialia oficialia = OficialiaAuth.cargarContextoOperativo(request, usuario);
        String claveScope = OficialiaAuth.resolverClaveScope(usuario, oficialia);

        String folio = Parametros.texto(request, "folio");
        if (folio == null || folio.isBlank()) {
            folio = Parametros.texto(request, "id");
        }
        Demanda demanda = demandaDao.buscarPorFolio(folio, claveScope);
        if (demanda == null) {
            FlashMessage.error(request, "No existe el folio solicitado en esta Oficialía de Partes.");
            Vistas.redirigir(request, response, "/oficialia/demandas");
            return;
        }

        // Las mesas solo sirven para dictaminar; el administrador general solo consulta
        List<MesaDisponible> mesasDisponibles = demanda.isPendiente() && !usuario.isAdministradorGeneral()
                ? demandaDao.listarMesasPorMateria(demanda.getClaveMateria(), demanda.getClaveJuzgado())
                : List.of();

        request.setAttribute("demanda", demanda);
        request.setAttribute("mesasDisponibles", mesasDisponibles);
        Vistas.mostrar(request, response, "oficialia/demandas/detalle");
    }
}
