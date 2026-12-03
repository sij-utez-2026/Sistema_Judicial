package mx.edu.utez.sij.oficialia.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;
import mx.edu.utez.sij.oficialia.model.Demanda;
import mx.edu.utez.sij.oficialia.model.ExpedienteOficialia;
import mx.edu.utez.sij.oficialia.model.Materia;
import mx.edu.utez.sij.oficialia.model.Oficialia;
import mx.edu.utez.sij.oficialia.model.dao.DemandaDao;
import mx.edu.utez.sij.oficialia.model.dao.ExpedienteOficialiaDao;
import mx.edu.utez.sij.oficialia.model.dao.MateriaDao;

import java.io.IOException;
import java.util.List;

@WebServlet("/oficialia/demandas")
public class DemandaListarServlet extends HttpServlet {

    private final DemandaDao demandaDao = new DemandaDao();
    private final ExpedienteOficialiaDao expedienteDao = new ExpedienteOficialiaDao();
    private final MateriaDao materiaDao = new MateriaDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirConsultaDemandas(request, response);
        if (usuario == null) {
            return;
        }
        Oficialia oficialia = OficialiaAuth.cargarContextoOperativo(request, usuario);
        String claveScope = OficialiaAuth.resolverClaveScope(usuario, oficialia);

        String tab = Parametros.texto(request, "tab");
        if (!"expedientes".equalsIgnoreCase(tab)) {
            tab = "demandas";
        }

        String folio = Parametros.texto(request, "folio");
        String tipo = Parametros.texto(request, "tipo");
        String estado = Parametros.texto(request, "estado");
        String claveMateria = Parametros.texto(request, "claveMateria");
        String orden = Parametros.texto(request, "orden");
        if (orden == null || orden.isBlank()) {
            orden = "RECIENTES";
        }

        String queryExp = Parametros.texto(request, "qExp");
        String estadoExp = Parametros.texto(request, "estadoExp");

        List<Demanda> demandas = demandaDao.listar(claveScope, folio, tipo, estado, claveMateria, orden);
        List<ExpedienteOficialia> expedientes = expedienteDao.listarExpedientes(claveScope, queryExp, estadoExp);
        List<Materia> materias = materiaDao.listar(null);

        request.setAttribute("tabActiva", tab);
        request.setAttribute("demandas", demandas);
        request.setAttribute("expedientes", expedientes);
        request.setAttribute("materias", materias);
        request.setAttribute("folioFiltro", folio);
        request.setAttribute("tipoFiltro", tipo);
        request.setAttribute("estadoFiltro", estado);
        request.setAttribute("claveMateriaFiltro", claveMateria);
        request.setAttribute("ordenFiltro", orden);
        request.setAttribute("queryExpFiltro", queryExp);
        request.setAttribute("estadoExpFiltro", estadoExp);

        Vistas.mostrar(request, response, "oficialia/demandas/lista");
    }
}

