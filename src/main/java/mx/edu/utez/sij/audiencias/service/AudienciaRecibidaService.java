package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.AudienciaRecibidaDAO;
import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;

import java.sql.SQLException;
import java.util.List;

public class AudienciaRecibidaService {

    private final AudienciaRecibidaDAO audienciaDAO =
            new AudienciaRecibidaDAO();

    public List<AudienciaRecibida> listar()
            throws SQLException {

        return audienciaDAO.listar();
    }

    public List<AudienciaRecibida> listarPorJuzgado(
            int claveJuzgado)
            throws SQLException {

        if (claveJuzgado <= 0) {

            throw new IllegalArgumentException(
                    "El juzgado no es válido."
            );
        }

        return audienciaDAO.listarPorJuzgado(
                claveJuzgado
        );
    }

    public AudienciaRecibida buscarPorExpediente(
            String numExpediente)
            throws SQLException {

        if (numExpediente == null ||
                numExpediente.isBlank()) {

            throw new IllegalArgumentException(
                    "El número de expediente no es válido."
            );
        }

        AudienciaRecibida audiencia =
                audienciaDAO.buscarPorExpediente(
                        numExpediente.trim()
                );

        if (audiencia == null) {

            throw new IllegalArgumentException(
                    "El expediente no existe."
            );
        }

        return audiencia;
    }

    public long contarPorEstado(
            List<AudienciaRecibida> audiencias,
            String estado) {

        return audiencias.stream()
                .filter(a -> estado.equals(a.getEstado()))
                .count();
    }

    public int contarTotal(
            List<AudienciaRecibida> audiencias) {

        return audiencias.size();
    }
}