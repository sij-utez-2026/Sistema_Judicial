package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.Dashboard;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {

    public Dashboard obtenerResumen()
            throws SQLException {

        Dashboard dashboard = new Dashboard();

        String sql = """
                SELECT

                    (
                        SELECT COUNT(*)
                        FROM user_Aud u
                        INNER JOIN Rol r
                            ON u.id_rol = r.id_rol
                        WHERE u.Status = 1
                          AND r.rol = 'AUDIENCIAS_ABOGADO'
                    ) AS abogados_activos,

                    (
                        SELECT COUNT(*)
                        FROM mesa_audiencia_Aud
                        WHERE estado = 'ACTIVO'
                    ) AS mesas_activas,

                    (
                        SELECT COUNT(*)
                        FROM expediente_Ofc
                    ) AS audiencias_recibidas,

                    (
                        SELECT COUNT(*)
                        FROM expediente_Ofc e
                        WHERE e.estado = 'ACTIVA'
                          AND NOT EXISTS (
                              SELECT 1
                              FROM audiencia_Aud a
                              WHERE a.folio = e.folio
                          )
                    ) AS audiencias_pendientes
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                dashboard.setAbogadosActivos(
                        rs.getLong("abogados_activos")
                );

                dashboard.setMesasActivas(
                        rs.getLong("mesas_activas")
                );

                dashboard.setAudienciasRecibidas(
                        rs.getLong("audiencias_recibidas")
                );

                dashboard.setAudienciasPendientes(
                        rs.getLong("audiencias_pendientes")
                );
            }
        }

        return dashboard;
    }
}