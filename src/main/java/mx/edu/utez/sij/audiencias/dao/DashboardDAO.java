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

        return obtenerResumen(null);
    }

    public Dashboard obtenerResumen(Integer claveJuzgado)
            throws SQLException {

        Dashboard dashboard = new Dashboard();

        String filtroAbogados = claveJuzgado == null
                ? ""
                : """
                  AND EXISTS (
                      SELECT 1
                      FROM mesa_audiencia_Aud m
                      WHERE m.id_abogado_asignado = u.id_usuario
                        AND m.clave_juzgado = ?
                  )
                  """;

        String filtroMesas = claveJuzgado == null
                ? ""
                : " AND clave_juzgado = ? ";

        String filtroExpedientes = claveJuzgado == null
                ? ""
                : """
                  AND EXISTS (
                      SELECT 1
                      FROM mesa_audiencia_Aud m
                      WHERE m.id_mesa = e.id_mesa
                        AND m.clave_juzgado = ?
                  )
                  """;

        String sql = """
                SELECT

                    (
                        SELECT COUNT(*)
                        FROM user_Aud u
                        INNER JOIN Rol r
                            ON u.id_rol = r.id_rol
                        WHERE u.Status = 1
                          AND r.rol = 'AUDIENCIAS_ABOGADO'
                """ + filtroAbogados + """
                    ) AS abogados_activos,

                    (
                        SELECT COUNT(*)
                        FROM mesa_audiencia_Aud
                        WHERE estado = 'ACTIVO'
                """ + filtroMesas + """
                    ) AS mesas_activas,

                    (
                        SELECT COUNT(*)
                        FROM expediente_Ofc e
                        WHERE 1 = 1
                """ + filtroExpedientes + """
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
                """ + filtroExpedientes + """
                    ) AS audiencias_pendientes
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (claveJuzgado != null) {

                ps.setInt(1, claveJuzgado);
                ps.setInt(2, claveJuzgado);
                ps.setInt(3, claveJuzgado);
                ps.setInt(4, claveJuzgado);
            }

            try (ResultSet rs = ps.executeQuery()) {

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
        }

        return dashboard;
    }
}