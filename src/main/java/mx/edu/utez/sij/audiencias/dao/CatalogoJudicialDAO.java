package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.DistritoCatalogo;
import mx.edu.utez.sij.audiencias.model.JuzgadoCatalogo;
import mx.edu.utez.sij.audiencias.model.Abogado;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CatalogoJudicialDAO {

    public List<DistritoCatalogo> listarDistritosActivos()
            throws SQLException {

        List<DistritoCatalogo> distritos = new ArrayList<>();

        String sql = """
                SELECT id_distrito, nombre
                FROM distrito_Ofc
                WHERE estado = 'ACTIVO'
                ORDER BY nombre
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                DistritoCatalogo distrito =
                        new DistritoCatalogo();

                distrito.setIdDistrito(
                        rs.getInt("id_distrito")
                );

                distrito.setNombre(
                        rs.getString("nombre")
                );

                distritos.add(distrito);
            }
        }

        return distritos;
    }

    public List<JuzgadoCatalogo> listarJuzgadosActivos()
            throws SQLException {

        List<JuzgadoCatalogo> juzgados = new ArrayList<>();

        String sql = """
                SELECT
                    j.id_juzgado,
                    j.nombre,
                    j.id_distrito
                FROM juzgado_Ofc j
                INNER JOIN distrito_Ofc d
                    ON j.id_distrito = d.id_distrito
                WHERE j.estado = 'ACTIVO'
                AND d.estado = 'ACTIVO'
                ORDER BY j.nombre
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                JuzgadoCatalogo juzgado =
                        new JuzgadoCatalogo();

                juzgado.setIdJuzgado(
                        rs.getInt("id_juzgado")
                );

                juzgado.setNombre(
                        rs.getString("nombre")
                );

                juzgado.setIdDistrito(
                        rs.getInt("id_distrito")
                );

                juzgados.add(juzgado);
            }
        }

        return juzgados;
    }

    public List<Abogado> listarAbogadosActivos()
            throws SQLException {

        List<Abogado> abogados = new ArrayList<>();

        String sql = """
                SELECT
                    u.id_usuario,
                    u.nombre,
                    u.apellido_paterno,
                    u.apellido_materno,
                    u.clave_materia,
                    m.nombre_mesa
                FROM user_Aud u
                INNER JOIN Rol r
                    ON u.id_rol = r.id_rol
                INNER JOIN materia_Ofc ma
                    ON u.clave_materia = ma.id_materia
                LEFT JOIN mesa_audiencia_Aud m
                    ON u.id_usuario = m.id_abogado_asignado
                WHERE u.Status = 1
                AND r.rol = 'AUDIENCIAS_ABOGADO'
                AND ma.estado = 'ACTIVO'
                ORDER BY u.nombre, u.apellido_paterno
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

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

                abogado.setClaveMateria(
                        rs.getInt("clave_materia")
                );

                abogado.setNombreMesa(
                        rs.getString("nombre_mesa")
                );

                abogado.setStatus(true);

                abogados.add(abogado);
            }
        }

        return abogados;
    }
}