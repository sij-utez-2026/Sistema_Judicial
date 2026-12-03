package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.HistorialAudienciasDAO;
import mx.edu.utez.sij.audiencias.model.HistorialAudiencia;
import mx.edu.utez.sij.audiencias.model.DesarrolloAudiencia;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HistorialAudienciasService {

    private final HistorialAudienciasDAO historialDAO =
            new HistorialAudienciasDAO();

    private final BitacoraService bitacoraService =
            new BitacoraService();

    public List<HistorialAudiencia> listarHistorial(
            int idAbogado) throws SQLException {

        validarAbogado(idAbogado);

        return historialDAO.listarHistorial(idAbogado);
    }

    public DesarrolloAudiencia obtenerDetalles(
            int idAudiencia,
            int idAbogado) throws SQLException {

        validarAbogado(idAbogado);

        if (idAudiencia <= 0) {

            throw new IllegalArgumentException(
                    "El identificador de la audiencia no es válido."
            );
        }

        DesarrolloAudiencia desarrollo =
                historialDAO.buscarDetalles(
                        idAudiencia,
                        idAbogado
                );

        if (desarrollo == null) {

            throw new IllegalArgumentException(
                    "La audiencia no está disponible en el historial."
            );
        }

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Consulta de historial de audiencia",
                        "CONSULTA",
                        "Audiencia #" + idAudiencia
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }

        return desarrollo;
    }

    public int contarCelebradas(
            List<HistorialAudiencia> historial) {

        int total = 0;

        for (HistorialAudiencia registro : historial) {

            if ("CELEBRADA".equals(
                    registro.getAudiencia().getEstado())) {

                total++;
            }
        }

        return total;
    }

    public int contarSuspendidas(
            List<HistorialAudiencia> historial) {

        int total = 0;

        for (HistorialAudiencia registro : historial) {

            if ("SUSPENDIDA_POR_INASISTENCIA".equals(
                    registro.getAudiencia().getEstado())) {

                total++;
            }
        }

        return total;
    }

    public int contarReprogramadas(
            List<HistorialAudiencia> historial) {

        int total = 0;

        for (HistorialAudiencia registro : historial) {

            if ("REPROGRAMADA".equals(
                    registro.getAudiencia().getEstado())) {

                total++;
            }
        }

        return total;
    }

    public int contarConcluidos(
            List<HistorialAudiencia> historial) {

        Set<String> expedientesConcluidos =
                new HashSet<>();

        for (HistorialAudiencia registro : historial) {

            if ("CONCLUIDA".equals(
                    registro.getEstadoExpediente())) {

                expedientesConcluidos.add(
                        registro.getAudiencia()
                                .getNumExpediente()
                );
            }
        }

        return expedientesConcluidos.size();
    }

    public List<String> obtenerMaterias(
            List<HistorialAudiencia> historial) {

        Set<String> materiasUnicas =
                new HashSet<>();

        for (HistorialAudiencia registro : historial) {

            String materia =
                    registro.getAudiencia().getMateria();

            if (materia != null && !materia.isBlank()) {

                materiasUnicas.add(materia);
            }
        }

        List<String> materias =
                new ArrayList<>(materiasUnicas);

        materias.sort(String.CASE_INSENSITIVE_ORDER);

        return materias;
    }

    private void validarAbogado(int idAbogado) {

        if (idAbogado <= 0) {

            throw new IllegalArgumentException(
                    "El identificador del abogado no es válido."
            );
        }
    }
}