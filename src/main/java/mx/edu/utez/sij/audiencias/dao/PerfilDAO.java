package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.Perfil;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class PerfilDAO {

    public Perfil buscarPorId(int idUsuario)
            throws SQLException {

        String sql = """
                SELECT
                    u.id_usuario,
                    u.nombre,
                    u.apellido_paterno,
                    u.apellido_materno,
                    u.correo,
                    u.telefono,
                    u.Status,
                    r.rol,
                    u.cedula_profesional,
                    u.fecha_nombramiento,
                    ma.nombre AS materia,
                    m.nombre_mesa AS mesa,
                    di.nombre AS distrito,
                    j.nombre AS juzgado

                FROM user_Aud u

                INNER JOIN Rol r
                    ON u.id_rol = r.id_rol

                LEFT JOIN materia_Ofc ma
                    ON u.clave_materia = ma.id_materia

                LEFT JOIN mesa_audiencia_Aud m
                    ON u.id_usuario = m.id_abogado_asignado
                    AND m.estado = 'ACTIVO'

                LEFT JOIN juzgado_Ofc j
                    ON m.clave_juzgado = j.id_juzgado

                LEFT JOIN distrito_Ofc di
                    ON j.id_distrito = di.id_distrito

                WHERE u.id_usuario = ?
                    AND u.Status = 1
                    AND r.rol IN (
                        'AUDIENCIAS_ADMIN',
                        'AUDIENCIAS_ABOGADO'
                    )
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapearPerfil(rs);
                }
            }
        }

        return null;
    }

    public boolean actualizar(Connection con,
                              Perfil perfil)
            throws SQLException {

        String sql = """
                UPDATE user_Aud u

                INNER JOIN Rol r
                    ON u.id_rol = r.id_rol

                SET u.nombre = ?,
                    u.apellido_paterno = ?,
                    u.apellido_materno = ?,
                    u.telefono = ?

                WHERE u.id_usuario = ?
                    AND u.Status = 1
                    AND r.rol = 'AUDIENCIAS_ADMIN'
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, perfil.getNombre());
            ps.setString(2, perfil.getApellidoPaterno());
            ps.setString(3, perfil.getApellidoMaterno());
            ps.setString(4, perfil.getTelefono());
            ps.setInt(5, perfil.getIdUsuario());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarTelefono(Connection con,
                                      Perfil perfil)
            throws SQLException {

        String sql = """
                UPDATE user_Aud u

                INNER JOIN Rol r
                    ON u.id_rol = r.id_rol

                SET u.telefono = ?

                WHERE u.id_usuario = ?
                    AND u.Status = 1
                    AND r.rol = 'AUDIENCIAS_ABOGADO'
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, perfil.getTelefono());
            ps.setInt(2, perfil.getIdUsuario());

            return ps.executeUpdate() > 0;
        }
    }

    private Perfil mapearPerfil(ResultSet rs)
            throws SQLException {

        Perfil perfil = new Perfil();

        perfil.setIdUsuario(
                rs.getInt("id_usuario")
        );

        perfil.setNombre(
                rs.getString("nombre")
        );

        perfil.setApellidoPaterno(
                rs.getString("apellido_paterno")
        );

        perfil.setApellidoMaterno(
                rs.getString("apellido_materno")
        );

        perfil.setCorreo(
                rs.getString("correo")
        );

        perfil.setTelefono(
                rs.getString("telefono")
        );

        perfil.setRol(
                rs.getString("rol")
        );

        perfil.setStatus(
                rs.getBoolean("Status")
        );

        perfil.setCedulaProfesional(
                rs.getString("cedula_profesional")
        );

        perfil.setFechaNombramiento(
                rs.getObject(
                        "fecha_nombramiento",
                        LocalDate.class
                )
        );

        perfil.setMateria(
                rs.getString("materia")
        );

        perfil.setMesa(
                rs.getString("mesa")
        );

        perfil.setDistrito(
                rs.getString("distrito")
        );

        perfil.setJuzgado(
                rs.getString("juzgado")
        );

        return perfil;
    }
}