package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificacionDAO {

    public List<AudienciaRecibida> listar(
            int idUsuario, String rol)
            throws SQLException {

        List<AudienciaRecibida> notificaciones =
                new ArrayList<>();

        String sql = """
                SELECT
                    e.num_expediente,
                    d.folio,
                    ma.nombre AS materia,
                    m.nombre_mesa AS mesa,
                    j.nombre AS juzgado,
                    di.nombre AS distrito,
                    e.fecha_creacion AS fecha_recepcion
                FROM expediente_Ofc e
                INNER JOIN demanda_Ofc d
                    ON e.folio = d.folio
                INNER JOIN materia_Ofc ma
                    ON d.id_materia = ma.id_materia
                INNER JOIN mesa_audiencia_Aud m
                    ON e.id_mesa = m.id_mesa
                INNER JOIN juzgado_Ofc j
                    ON m.clave_juzgado = j.id_juzgado
                INNER JOIN distrito_Ofc di
                    ON j.id_distrito = di.id_distrito
                WHERE e.estado = 'ACTIVA'
                  AND m.estado = 'ACTIVO'
                  AND j.estado = 'ACTIVO'
                  AND di.estado = 'ACTIVO'
                  AND NOT EXISTS (
                      SELECT 1
                      FROM audiencia_Aud a
                      WHERE a.folio = d.folio
                  )
                """;

        if ("AUDIENCIAS_ADMIN".equals(rol)) {

            sql += """
                    AND m.clave_juzgado = (
                        SELECT u.clave_juzgado
                        FROM user_Aud u
                        INNER JOIN Rol r
                            ON u.id_rol = r.id_rol
                        WHERE u.id_usuario = ?
                          AND u.Status = 1
                          AND r.rol = 'AUDIENCIAS_ADMIN'
                    )
                    """;

        } else if ("AUDIENCIAS_ABOGADO".equals(rol)) {

            sql += """
                    AND m.id_abogado_asignado = ?
                    """;

        } else {

            throw new IllegalArgumentException(
                    "El usuario no tiene permisos."
            );
        }

        sql += " ORDER BY e.fecha_creacion DESC";

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    AudienciaRecibida notificacion =
                            new AudienciaRecibida();

                    notificacion.setNumExpediente(
                            rs.getString("num_expediente")
                    );

                    notificacion.setFolio(
                            rs.getString("folio")
                    );

                    notificacion.setMateria(
                            rs.getString("materia")
                    );

                    notificacion.setMesa(
                            rs.getString("mesa")
                    );

                    notificacion.setJuzgado(
                            rs.getString("juzgado")
                    );

                    notificacion.setDistrito(
                            rs.getString("distrito")
                    );

                    notificacion.setFechaRecepcion(
                            rs.getObject(
                                    "fecha_recepcion",
                                    LocalDateTime.class
                            )
                    );

                    notificacion.setEstado("PENDIENTE");

                    notificaciones.add(notificacion);
                }
            }
        }

        return notificaciones;
    }
}