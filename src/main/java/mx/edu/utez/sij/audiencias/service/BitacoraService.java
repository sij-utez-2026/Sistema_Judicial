package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.BitacoraDAO;
import mx.edu.utez.sij.audiencias.model.Bitacora;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class BitacoraService {

    private final BitacoraDAO bitacoraDAO =
            new BitacoraDAO();

    public List<Bitacora> listar()
            throws SQLException {

        return bitacoraDAO.listar();
    }

    public List<Bitacora> listarPorJuzgado(
            int claveJuzgado)
            throws SQLException {

        if (claveJuzgado <= 0) {

            throw new IllegalArgumentException(
                    "El juzgado no es válido."
            );
        }

        return bitacoraDAO.listarPorJuzgado(
                claveJuzgado
        );
    }

    public void registrar(Integer idUsuario,
                          String tipoAccion,
                          String operacion,
                          String referencia)
            throws SQLException {

        Bitacora bitacora = prepararRegistro(
                idUsuario,
                tipoAccion,
                operacion,
                referencia
        );

        if (!bitacoraDAO.registrar(bitacora)) {

            throw new SQLException(
                    "No se pudo registrar la acción en la bitácora."
            );
        }
    }

    public void registrar(Connection con,
                          Integer idUsuario,
                          String tipoAccion,
                          String operacion,
                          String referencia)
            throws SQLException {

        Bitacora bitacora = prepararRegistro(
                idUsuario,
                tipoAccion,
                operacion,
                referencia
        );

        if (!bitacoraDAO.registrar(con, bitacora)) {

            throw new SQLException(
                    "No se pudo registrar la acción en la bitácora."
            );
        }
    }

    private Bitacora prepararRegistro(
            Integer idUsuario,
            String tipoAccion,
            String operacion,
            String referencia) {

        if (idUsuario == null || idUsuario <= 0) {

            throw new IllegalArgumentException(
                    "El usuario no es válido."
            );
        }

        if (tipoAccion == null ||
                tipoAccion.isBlank() ||
                tipoAccion.length() > 100) {

            throw new IllegalArgumentException(
                    "El tipo de acción no es válido."
            );
        }

        if (!"CONSULTA".equals(operacion) &&
                !"CREACION".equals(operacion) &&
                !"EDICION".equals(operacion) &&
                !"FINALIZACION".equals(operacion)) {

            throw new IllegalArgumentException(
                    "La operación no es válida."
            );
        }

        if (referencia == null ||
                referencia.isBlank() ||
                referencia.length() > 100) {

            throw new IllegalArgumentException(
                    "La referencia no es válida."
            );
        }

        Bitacora bitacora = new Bitacora();

        bitacora.setIdUsuario(idUsuario);
        bitacora.setTipoAccion(tipoAccion.trim());
        bitacora.setOperacion(operacion);
        bitacora.setReferencia(referencia.trim());

        return bitacora;
    }

    public long contarPorOperacion(
            List<Bitacora> registros,
            String operacion) {

        return registros.stream()
                .filter(b -> operacion.equals(b.getOperacion()))
                .count();
    }
}