package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.MateriaCatalogo;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MateriaCatalogoDAO {

    public List<MateriaCatalogo> listarActivas()
            throws SQLException {

        List<MateriaCatalogo> materias = new ArrayList<>();

        String sql = """
                SELECT id_materia, nombre
                FROM materia_Ofc
                WHERE estado = 'ACTIVO'
                ORDER BY nombre
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                MateriaCatalogo materia = new MateriaCatalogo();

                materia.setClaveMateria(
                        rs.getInt("id_materia")
                );

                materia.setNombre(
                        rs.getString("nombre")
                );

                materias.add(materia);
            }
        }

        return materias;
    }
}