package mx.edu.utez.sij.oficialia.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.oficialia.model.Demanda;
import mx.edu.utez.sij.oficialia.model.Persona;
import mx.edu.utez.sij.oficialia.model.dao.DemandaDao;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/oficialia/demandas/duplicados")
public class DemandaDuplicidadServlet extends HttpServlet {

    private final DemandaDao demandaDao = new DemandaDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirOperativo(request, response);
        if (usuario == null) {
            return;
        }

        String claveMateria = Parametros.texto(request, "claveMateria");
        Persona demandante = DemandaRegistrarServlet.construirPersona(request, "demandante");
        Persona demandado = DemandaRegistrarServlet.construirPersona(request, "demandado");

        List<Demanda> duplicados = demandaDao.buscarDuplicados(claveMateria, demandante, demandado);

        response.setContentType("application/json; charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            StringBuilder json = new StringBuilder();
            json.append("{\"total\":").append(duplicados.size()).append(",\"duplicados\":[");
            for (int i = 0; i < duplicados.size(); i++) {
                Demanda d = duplicados.get(i);
                if (i > 0) {
                    json.append(',');
                }
                String rfcCurpDem = d.getDemandante() != null ? d.getDemandante().getRfcOCurpTexto() : "";
                String rfcCurpDdo = d.getDemandado() != null ? d.getDemandado().getRfcOCurpTexto() : "";
                json.append('{')
                        .append("\"folio\":\"").append(DemandaDao.escaparJson(d.getFolio())).append("\",")
                        .append("\"materia\":\"").append(DemandaDao.escaparJson(d.getMateria())).append("\",")
                        .append("\"tipo\":\"").append(DemandaDao.escaparJson(d.getTipoTexto())).append("\",")
                        .append("\"fecha\":\"").append(DemandaDao.escaparJson(d.getFechaTexto())).append("\",")
                        .append("\"estado\":\"").append(DemandaDao.escaparJson(d.getEstadoTexto())).append("\",")
                        .append("\"demandante\":\"").append(DemandaDao.escaparJson(d.getDemandanteTexto())).append("\",")
                        .append("\"demandado\":\"").append(DemandaDao.escaparJson(d.getDemandadoTexto())).append("\",")
                        .append("\"rfcCurpDemandante\":\"").append(DemandaDao.escaparJson(rfcCurpDem)).append("\",")
                        .append("\"rfcCurpDemandado\":\"").append(DemandaDao.escaparJson(rfcCurpDdo)).append("\",")
                        .append("\"descripcion\":\"").append(DemandaDao.escaparJson(d.getDescripcion())).append("\"")
                        .append('}');
            }
            json.append("]}");
            out.write(json.toString());
        }
    }
}

