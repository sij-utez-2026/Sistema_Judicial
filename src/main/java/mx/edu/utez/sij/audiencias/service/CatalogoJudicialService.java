package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.CatalogoJudicialDAO;
import mx.edu.utez.sij.audiencias.model.DistritoCatalogo;
import mx.edu.utez.sij.audiencias.model.JuzgadoCatalogo;
import mx.edu.utez.sij.audiencias.model.Abogado;

import java.sql.SQLException;
import java.util.List;

public class CatalogoJudicialService {

    private final CatalogoJudicialDAO catalogoDAO =
            new CatalogoJudicialDAO();

    public List<DistritoCatalogo> listarDistritosActivos()
            throws SQLException {

        return catalogoDAO.listarDistritosActivos();
    }

    public List<JuzgadoCatalogo> listarJuzgadosActivos()
            throws SQLException {

        return catalogoDAO.listarJuzgadosActivos();
    }

    public List<Abogado> listarAbogadosActivos()
            throws SQLException {

        return catalogoDAO.listarAbogadosActivos();
    }
}