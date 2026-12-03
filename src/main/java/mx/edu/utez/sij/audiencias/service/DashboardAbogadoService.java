package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.DashboardAbogadoDAO;
import mx.edu.utez.sij.audiencias.model.DashboardAbogado;

import java.sql.SQLException;

public class DashboardAbogadoService {

    private final DashboardAbogadoDAO dashboardAbogadoDAO =
            new DashboardAbogadoDAO();

    public DashboardAbogado obtenerDashboard(int idAbogado)
            throws SQLException {

        if (idAbogado <= 0) {

            throw new IllegalArgumentException(
                    "El abogado no es válido."
            );
        }

        DashboardAbogado dashboard =
                dashboardAbogadoDAO.obtenerResumen(idAbogado);

        dashboard.setProximasAudiencias(
                dashboardAbogadoDAO.listarProximasAudiencias(
                        idAbogado
                )
        );

        return dashboard;
    }
}