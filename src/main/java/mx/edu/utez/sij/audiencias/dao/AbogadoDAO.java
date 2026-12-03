package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.Abogado;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AbogadoDAO {

    private static final String CONSULTA_ABOGADOS = """
            SELECT
                u.id_usuario,
                u.nombre,
                u.apellido_paterno,
                u.apellido_materno,
                u.correo,
                u.telefono,
                u.id_rol,
                u.cedula_profesional,
                u.fecha_nombramiento,
                u.Status,
                u.clave_materia,
                ma.nombre AS nombre_materia,
                m.nombre_mesa
            FROM user_Aud u
            LEFT JOIN materia_Ofc ma
                ON u.clave_materia = ma.id_materia
            LEFT JOIN mesa_audiencia_Aud m
                ON u.id_usuario = m.id_abogado_asignado
            """;

    public int obtenerRolAbogado()
            throws SQLException {

        String sql = """
                SELECT id_rol
                FROM Rol
                WHERE rol = ?
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "AUDIENCIAS_ABOGADO");

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return rs.getInt("id_rol");
                }
            }
        }

        throw new SQLException(
                "No se encontró el rol de abogado de audiencias."
        );
    }

    public List<Abogado> listar(int idRolAbogado)
            throws SQLException {

        List<Abogado> abogados = new ArrayList<>();

        String sql = CONSULTA_ABOGADOS + """
                WHERE u.id_rol = ?
                ORDER BY u.nombre, u.apellido_paterno
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idRolAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    abogados.add(mapearAbogado(rs));
                }
            }
        }

        return abogados;
    }

    public Abogado buscarPorId(int idUsuario,
                               int idRolAbogado)
            throws SQLException {

        String sql = CONSULTA_ABOGADOS + """
                WHERE u.id_usuario = ?
                  AND u.id_rol = ?
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idRolAbogado);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapearAbogado(rs);
                }
            }
        }

        return null;
    }

    public boolean registrar(Connection con,
                             Abogado abogado,
                             String contrasenaHash)
            throws SQLException {

        String sql = """
                INSERT INTO user_Aud (
                    nombre,
                    apellido_paterno,
                    apellido_materno,
                    correo,
                    telefono,
                    contrasena,
                    id_rol,
                    cedula_profesional,
                    fecha_nombramiento,
                    clave_materia,
                    Status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)
                """;

        try (PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, abogado.getNombre());
            ps.setString(2, abogado.getApellidoPaterno());
            ps.setString(3, abogado.getApellidoMaterno());
            ps.setString(4, abogado.getCorreo());
            ps.setString(5, abogado.getTelefono());
            ps.setString(6, contrasenaHash);
            ps.setInt(7, abogado.getIdRol());
            ps.setString(8, abogado.getCedulaProfesional());
            ps.setObject(9, abogado.getFechaNombramiento());
            ps.setInt(10, abogado.getClaveMateria());

            if (ps.executeUpdate() == 0) {

                return false;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {

                    abogado.setIdUsuario(rs.getInt(1));

                    return true;
                }
            }

            throw new SQLException(
                    "No se obtuvo el ID del abogado."
            );
        }
    }

    public boolean actualizar(Connection con,
                              Abogado abogado,
                              int idRolAbogado)
            throws SQLException {

        String sql = """
                UPDATE user_Aud
                SET nombre = ?,
                    apellido_paterno = ?,
                    apellido_materno = ?,
                    correo = ?,
                    telefono = ?,
                    cedula_profesional = ?,
                    fecha_nombramiento = ?,
                    clave_materia = ?
                WHERE id_usuario = ?
                  AND id_rol = ?
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, abogado.getNombre());
            ps.setString(2, abogado.getApellidoPaterno());
            ps.setString(3, abogado.getApellidoMaterno());
            ps.setString(4, abogado.getCorreo());
            ps.setString(5, abogado.getTelefono());
            ps.setString(6, abogado.getCedulaProfesional());
            ps.setObject(7, abogado.getFechaNombramiento());
            ps.setInt(8, abogado.getClaveMateria());
            ps.setInt(9, abogado.getIdUsuario());
            ps.setInt(10, idRolAbogado);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean cambiarEstado(Connection con,
                                 int idUsuario,
                                 boolean status,
                                 int idRolAbogado)
            throws SQLException {

        String sql = """
                UPDATE user_Aud
                SET Status = ?
                WHERE id_usuario = ?
                  AND id_rol = ?
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, status);
            ps.setInt(2, idUsuario);
            ps.setInt(3, idRolAbogado);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean existeCorreo(String correo,
                                int idUsuario)
            throws SQLException {

        String sql = """
                SELECT id_usuario
                FROM user_Aud
                WHERE correo = ?
                  AND id_usuario <> ?
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo);
            ps.setInt(2, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    public boolean tieneMesaAsignada(int idUsuario)
            throws SQLException {

        String sql = """
                SELECT id_mesa
                FROM mesa_audiencia_Aud
                WHERE id_abogado_asignado = ?
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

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

    private Abogado mapearAbogado(ResultSet rs)
            throws SQLException {

        Abogado abogado = new Abogado();

        abogado.setIdUsuario(
                rs.getInt("id_usuario")
        );

        abogado.setNombre(
                rs.getString("nombre")
        );

        abogado.setApellidoPaterno(
                rs.getString("apellido_paterno")
        );

        abogado.setApellidoMaterno(
                rs.getString("apellido_materno")
        );

        abogado.setCorreo(
                rs.getString("correo")
        );

        abogado.setTelefono(
                rs.getString("telefono")
        );

        abogado.setIdRol(
                rs.getInt("id_rol")
        );

        abogado.setCedulaProfesional(
                rs.getString("cedula_profesional")
        );

        abogado.setFechaNombramiento(
                rs.getObject(
                        "fecha_nombramiento",
                        LocalDate.class
                )
        );

        abogado.setStatus(
                rs.getBoolean("Status")
        );

        abogado.setClaveMateria(
                rs.getObject(
                        "clave_materia",
                        Integer.class
                )
        );

        abogado.setNombreMateria(
                rs.getString("nombre_materia")
        );

        abogado.setNombreMesa(
                rs.getString("nombre_mesa")
        );

        return abogado;
    }
}