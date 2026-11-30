package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.Perfil;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
                    r.rol
                FROM user_Aud u
                INNER JOIN Rol r
                    ON u.id_rol = r.id_rol
                WHERE u.id_usuario = ?
                  AND u.Status = 1
                  AND r.rol = 'AUDIENCIAS_ADMIN'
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

        return perfil;
    }
}