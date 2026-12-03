package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.Mesa;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MesaDAO {

    private static final String CONSULTA_MESAS = """
            SELECT
                m.id_mesa,
                m.nombre_mesa,
                m.clave_juzgado,
                m.clave_materia,
                m.id_abogado_asignado,
                m.estado,
                j.nombre AS nombre_juzgado,
                ma.nombre AS nombre_materia,
                d.id_distrito,
                d.nombre AS nombre_distrito,
                CONCAT_WS(
                    ' ',
                    u.nombre,
                    u.apellido_paterno,
                    u.apellido_materno
                ) AS nombre_abogado
            FROM mesa_audiencia_Aud m
            INNER JOIN juzgado_Ofc j
                ON m.clave_juzgado = j.id_juzgado
            INNER JOIN materia_Ofc ma
                ON m.clave_materia = ma.id_materia
            INNER JOIN distrito_Ofc d
                ON j.id_distrito = d.id_distrito
            INNER JOIN user_Aud u
                ON m.id_abogado_asignado = u.id_usuario
            """;

    public Mesa obtenerJuzgadoAdministrador(int idAdministrador)
            throws SQLException {

        String sql = """
                SELECT
                    j.id_juzgado,
                    j.nombre AS nombre_juzgado,
                    d.id_distrito,
                    d.nombre AS nombre_distrito
                FROM user_Aud u
                INNER JOIN Rol r
                    ON u.id_rol = r.id_rol
                INNER JOIN juzgado_Ofc j
                    ON u.clave_juzgado = j.id_juzgado
                INNER JOIN distrito_Ofc d
                    ON j.id_distrito = d.id_distrito
                WHERE u.id_usuario = ?
                  AND u.Status = 1
                  AND r.rol IN ('AUDIENCIAS_ADMIN', 'AUDIENCIAS_ADMIN')
                  AND j.estado = 'ACTIVO'
                  AND d.estado = 'ACTIVO'
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAdministrador);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Mesa mesa = new Mesa();

                    mesa.setClaveJuzgado(
                            rs.getInt("id_juzgado")
                    );

                    mesa.setNombreJuzgado(
                            rs.getString("nombre_juzgado")
                    );

                    mesa.setIdDistrito(
                            rs.getInt("id_distrito")
                    );

                    mesa.setNombreDistrito(
                            rs.getString("nombre_distrito")
                    );

                    return mesa;
                }
            }
        }

        return null;
    }

    public List<Mesa> listar(int claveJuzgado)
            throws SQLException {

        List<Mesa> mesas = new ArrayList<>();

        String sql = CONSULTA_MESAS + """
                WHERE m.clave_juzgado = ?
                ORDER BY m.nombre_mesa
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, claveJuzgado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    mesas.add(mapearMesa(rs));
                }
            }
        }

        return mesas;
    }

    /** Las mesas de todos los juzgados (consulta del administrador general). */
    public List<Mesa> listarTodas() throws SQLException {

        List<Mesa> mesas = new ArrayList<>();

        String sql = CONSULTA_MESAS + """
                ORDER BY m.nombre_mesa
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                mesas.add(mapearMesa(rs));
            }
        }

        return mesas;
    }

    public Mesa buscarPorId(int idMesa,
                            int claveJuzgado)
            throws SQLException {

        String sql = CONSULTA_MESAS + """
                WHERE m.id_mesa = ?
                  AND m.clave_juzgado = ?
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idMesa);
            ps.setInt(2, claveJuzgado);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapearMesa(rs);
                }
            }
        }

        return null;
    }

    public boolean registrar(Connection con,
                             Mesa mesa,
                             int claveJuzgado)
            throws SQLException {

        String sql = """
                INSERT INTO mesa_audiencia_Aud (
                    nombre_mesa,
                    clave_juzgado,
                    clave_materia,
                    id_abogado_asignado,
                    estado
                )
                VALUES (?, ?, ?, ?, 'ACTIVO')
                """;

        try (PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, mesa.getNombreMesa());
            ps.setInt(2, claveJuzgado);
            ps.setInt(3, mesa.getClaveMateria());
            ps.setInt(4, mesa.getIdAbogadoAsignado());

            if (ps.executeUpdate() == 0) {

                return false;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {

                    mesa.setIdMesa(rs.getInt(1));
                    mesa.setClaveJuzgado(claveJuzgado);

                    return true;
                }
            }

            throw new SQLException(
                    "No se obtuvo el ID de la mesa."
            );
        }
    }

    public boolean actualizar(Connection con,
                              Mesa mesa,
                              int claveJuzgado)
            throws SQLException {

        String sql = """
                UPDATE mesa_audiencia_Aud
                SET nombre_mesa = ?,
                    clave_materia = ?,
                    id_abogado_asignado = ?
                WHERE id_mesa = ?
                  AND clave_juzgado = ?
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, mesa.getNombreMesa());
            ps.setInt(2, mesa.getClaveMateria());
            ps.setInt(3, mesa.getIdAbogadoAsignado());
            ps.setInt(4, mesa.getIdMesa());
            ps.setInt(5, claveJuzgado);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean cambiarEstado(Connection con,
                                 int idMesa,
                                 String estado,
                                 int claveJuzgado)
            throws SQLException {

        String sql = """
                UPDATE mesa_audiencia_Aud
                SET estado = ?
                WHERE id_mesa = ?
                  AND clave_juzgado = ?
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setInt(2, idMesa);
            ps.setInt(3, claveJuzgado);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean existeNombreMesa(String nombreMesa,
                                    int claveJuzgado,
                                    int idMesa)
            throws SQLException {

        String sql = """
                SELECT id_mesa
                FROM mesa_audiencia_Aud
                WHERE nombre_mesa = ?
                  AND clave_juzgado = ?
                  AND id_mesa <> ?
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombreMesa);
            ps.setInt(2, claveJuzgado);
            ps.setInt(3, idMesa);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public boolean abogadoDisponible(int idAbogado,
                                     int claveMateria,
                                     int idMesa)
            throws SQLException {

        String sql = """
                SELECT u.id_usuario
                FROM user_Aud u
                INNER JOIN Rol r
                    ON u.id_rol = r.id_rol
                WHERE u.id_usuario = ?
                  AND u.clave_materia = ?
                  AND u.Status = 1
                  AND r.rol IN (
                      'AUDIENCIAS_ABOGADO',
                      'AUDIENCIAS_ABOGADO'
                  )
                  AND NOT EXISTS (
                      SELECT 1
                      FROM mesa_audiencia_Aud m
                      WHERE m.id_abogado_asignado = u.id_usuario
                        AND m.id_mesa <> ?
                  )
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAbogado);
            ps.setInt(2, claveMateria);
            ps.setInt(3, idMesa);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public boolean existeMateriaActiva(int claveMateria)
            throws SQLException {

        String sql = """
                SELECT id_materia
                FROM materia_Ofc
                WHERE id_materia = ?
                  AND estado = 'ACTIVO'
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, claveMateria);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public boolean existeJuzgadoActivo(int claveJuzgado,
                                       int idDistrito)
            throws SQLException {

        String sql = """
                SELECT j.id_juzgado
                FROM juzgado_Ofc j
                INNER JOIN distrito_Ofc d
                    ON j.id_distrito = d.id_distrito
                WHERE j.id_juzgado = ?
                  AND d.id_distrito = ?
                  AND j.estado = 'ACTIVO'
                  AND d.estado = 'ACTIVO'
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, claveJuzgado);
            ps.setInt(2, idDistrito);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public boolean tieneExpedientesActivos(int idMesa)
            throws SQLException {

        String sql = """
                SELECT num_expediente
                FROM expediente_Ofc
                WHERE id_mesa = ?
                  AND estado = 'ACTIVA'
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idMesa);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    private Mesa mapearMesa(ResultSet rs)
            throws SQLException {

        Mesa mesa = new Mesa();

        mesa.setIdMesa(
                rs.getInt("id_mesa")
        );

        mesa.setNombreMesa(
                rs.getString("nombre_mesa")
        );

        mesa.setClaveJuzgado(
                rs.getInt("clave_juzgado")
        );

        mesa.setClaveMateria(
                rs.getInt("clave_materia")
        );

        mesa.setIdAbogadoAsignado(
                rs.getInt("id_abogado_asignado")
        );

        mesa.setEstado(
                rs.getString("estado")
        );

        mesa.setIdDistrito(
                rs.getInt("id_distrito")
        );

        mesa.setNombreJuzgado(
                rs.getString("nombre_juzgado")
        );

        mesa.setNombreMateria(
                rs.getString("nombre_materia")
        );

        mesa.setNombreDistrito(
                rs.getString("nombre_distrito")
        );

        mesa.setNombreAbogado(
                rs.getString("nombre_abogado")
        );

        return mesa;
    }
}