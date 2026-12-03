package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.DashboardDAO;
import mx.edu.utez.sij.audiencias.model.Dashboard;
import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.audiencias.model.Bitacora;
import mx.edu.utez.sij.audiencias.model.Mesa;

import java.sql.SQLException;
import java.util.List;

public class DashboardService {

    private final DashboardDAO dashboardDAO =
            new DashboardDAO();

    private final AudienciaRecibidaService audienciaService =
            new AudienciaRecibidaService();

    private final BitacoraService bitacoraService =
            new BitacoraService();

    private final MesaService mesaService =
            new MesaService();

    public Dashboard obtenerDashboard()
            throws SQLException {

        Dashboard dashboard =
                dashboardDAO.obtenerResumen();

        List<AudienciaRecibida> ultimasAudiencias =
                audienciaService.listar()
                        .stream()
                        .limit(5)
                        .toList();

        List<Bitacora> actividadesRecientes =
                bitacoraService.listar()
                        .stream()
                        .limit(5)
                        .toList();

        dashboard.setUltimasAudiencias(
                ultimasAudiencias
        );

        dashboard.setActividadesRecientes(
                actividadesRecientes
        );

        return dashboard;
    }

    public Dashboard obtenerDashboard(int idAdministrador)
            throws SQLException {

        Mesa asignacion =
                mesaService.obtenerJuzgadoAdministrador(
                        idAdministrador
                );

        int claveJuzgado =
                asignacion.getClaveJuzgado();

        Dashboard dashboard =
                dashboardDAO.obtenerResumen(
                        claveJuzgado
                );

        List<AudienciaRecibida> ultimasAudiencias =
                audienciaService.listarPorJuzgado(
                                claveJuzgado
                        )
                        .stream()
                        .limit(10)
                        .toList();

        List<Bitacora> actividadesRecientes =
                bitacoraService.listarPorJuzgado(
                                claveJuzgado
                        )
                        .stream()
                        .limit(10)
                        .toList();

        dashboard.setUltimasAudiencias(
                ultimasAudiencias
        );

        dashboard.setActividadesRecientes(
                actividadesRecientes
        );

        return dashboard;
    }
}