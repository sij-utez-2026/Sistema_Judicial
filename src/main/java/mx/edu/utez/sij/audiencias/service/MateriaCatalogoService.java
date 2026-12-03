package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.MateriaCatalogoDAO;
import mx.edu.utez.sij.audiencias.model.MateriaCatalogo;

import java.sql.SQLException;
import java.util.List;

public class MateriaCatalogoService {

    private final MateriaCatalogoDAO materiaDAO =
            new MateriaCatalogoDAO();

    public List<MateriaCatalogo> listarActivas()
            throws SQLException {

        return materiaDAO.listarActivas();
    }
}