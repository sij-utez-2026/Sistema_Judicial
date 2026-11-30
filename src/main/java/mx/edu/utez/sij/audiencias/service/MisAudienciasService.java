package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.MisAudienciasDAO;
import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public class MisAudienciasService {

    private final MisAudienciasDAO misAudienciasDAO =
            new MisAudienciasDAO();

    private final BitacoraService bitacoraService =
            new BitacoraService();

    public List<AudienciaRecibida> listar(int idAbogado)
            throws SQLException {

        validarAbogado(idAbogado);

        return misAudienciasDAO.listar(idAbogado);
    }

    public AudienciaRecibida buscarPorExpediente(
            String numExpediente,
            int idAbogado)
            throws SQLException {

        validarAbogado(idAbogado);

        if (numExpediente == null ||
                numExpediente.isBlank()) {

            throw new IllegalArgumentException(
                    "El número de expediente es obligatorio."
            );
        }

        return misAudienciasDAO.buscarPorExpediente(
                numExpediente.trim(),
                idAbogado
        );
    }

    public int programarAudiencia(
            String numExpediente,
            LocalDateTime fechaHoraInicio,
            int idAbogado)
            throws SQLException {

        validarAbogado(idAbogado);

        if (numExpediente == null ||
                numExpediente.isBlank()) {

            throw new IllegalArgumentException(
                    "El número de expediente es obligatorio."
            );
        }

        if (fechaHoraInicio == null) {

            throw new IllegalArgumentException(
                    "La fecha y hora son obligatorias."
            );
        }

        validarFechaHora(fechaHoraInicio);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                if (!misAudienciasDAO.bloquearAbogado(
                        con,
                        idAbogado)) {

                    throw new IllegalArgumentException(
                            "El abogado no existe o no está activo."
                    );
                }

                String folio =
                        misAudienciasDAO.obtenerFolioPendiente(
                                con,
                                numExpediente.trim(),
                                idAbogado
                        );

                if (folio == null) {

                    throw new IllegalArgumentException(
                            "El expediente no está disponible para programar."
                    );
                }

                if (misAudienciasDAO.existeEmpalme(
                        con,
                        idAbogado,
                        fechaHoraInicio)) {

                    throw new IllegalArgumentException(
                            "Ya tienes una audiencia en ese horario."
                    );
                }

                validarFechaHora(fechaHoraInicio);

                int idAudiencia =
                        misAudienciasDAO.programarAudiencia(
                                con,
                                folio,
                                fechaHoraInicio,
                                idAbogado
                        );

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Programación de audiencia",
                        "CREACION",
                        "Audiencia #" + idAudiencia
                );

                con.commit();

                return idAudiencia;

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public long contarTotal(
            List<AudienciaRecibida> audiencias) {

        return audiencias.size();
    }

    public long contarPorEstado(
            List<AudienciaRecibida> audiencias,
            String estado) {

        return audiencias.stream()
                .filter(audiencia ->
                        estado.equals(audiencia.getEstado()))
                .count();
    }

    private void validarAbogado(int idAbogado) {

        if (idAbogado <= 0) {

            throw new IllegalArgumentException(
                    "El abogado no es válido."
            );
        }
    }

    private void validarFechaHora(
            LocalDateTime fechaHoraInicio) {

        LocalDateTime ahora = LocalDateTime.now(
                ZoneId.of("America/Mexico_City")
        );

        if (!fechaHoraInicio.isAfter(ahora)) {

            throw new IllegalArgumentException(
                    "La fecha y hora deben ser posteriores a las actuales."
            );
        }
    }
}