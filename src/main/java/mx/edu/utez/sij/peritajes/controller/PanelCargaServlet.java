package mx.edu.utez.sij.peritajes.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;
import mx.edu.utez.sij.peritajes.model.Materia;
import mx.edu.utez.sij.peritajes.model.Perito;
import mx.edu.utez.sij.peritajes.model.dao.MateriaDao;
import mx.edu.utez.sij.peritajes.model.dao.PeritajeDao;
import mx.edu.utez.sij.peritajes.model.dao.PeritoDao;

import java.io.IOException;
import java.util.List;

// RF 5.3 Panel de carga de trabajo: cuántos peritajes activos tiene cada perito (Asignado + En Proceso,
// peritajes.md 6.1), en tabla con barras, con filtro opcional por materia.
// Se calcula al abrir el panel, así que siempre refleja la última asignación, reasignación o entrega.
// URL: GET /peritajes/panel?materia=<id_materia>
// Vista: WEB-INF/jsp/peritajes/panel.jsp
// Permiso: PERITAJES_ADMIN, PERITAJES_PERITO_ADMIN y el administrador general.
@WebServlet("/peritajes/panel")
public class PanelCargaServlet extends HttpServlet {

    private final PeritoDao peritoDao = new PeritoDao();
    private final PeritajeDao peritajeDao = new PeritajeDao();
    private final MateriaDao materiaDao = new MateriaDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (PeritajesAuth.exigirAdministrador(request, response) == null) {
            return;                                     // ya mandó al login o respondió 403
        }
        // Igual que el inicio y la lista: las solicitudes nuevas se asignan antes de mostrar la carga
        peritajeDao.recibirSolicitudes();

        Long materia = Parametros.numero(request, "materia");   // id_materia; null = todas
        List<Perito> peritos = peritoDao.cargaDeTrabajo(materia);

        long totalAsignados = 0;
        long totalEnProceso = 0;
        long cargaMaxima = 0;
        int sinCarga = 0;
        for (Perito p : peritos) {
            totalAsignados += p.getCargaAsignados();
            totalEnProceso += p.getCargaEnProceso();
            cargaMaxima = Math.max(cargaMaxima, p.getCargaTotal());
            if (p.getCargaTotal() == 0) {
                sinCarga++;
            }
        }

        List<Materia> materias = materiaDao.listarActivas();
        String materiaNombre = null;
        for (Materia m : materias) {
            if (m.getId().equals(materia)) {
                materiaNombre = m.getNombre();
            }
        }

        request.setAttribute("peritos", peritos);
        request.setAttribute("materias", materias);
        request.setAttribute("materia", materia);
        request.setAttribute("materiaNombre", materiaNombre);
        request.setAttribute("totalAsignados", totalAsignados);
        request.setAttribute("totalEnProceso", totalEnProceso);
        request.setAttribute("cargaMaxima", cargaMaxima);
        request.setAttribute("sinCarga", sinCarga);
        request.setAttribute("pendientes", peritajeDao.contarPorEstado().get("PENDIENTE_ASIGNACION"));
        Vistas.mostrar(request, response, "peritajes/panel");
    }
}
