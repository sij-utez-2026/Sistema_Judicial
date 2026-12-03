package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.PerfilDAO;
import mx.edu.utez.sij.audiencias.model.Perfil;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.SQLException;

public class PerfilService {

    private final PerfilDAO perfilDAO =
            new PerfilDAO();

    private final BitacoraService bitacoraService =
            new BitacoraService();

    public Perfil buscarPorId(int idUsuario)
            throws SQLException {

        Perfil perfil = perfilDAO.buscarPorId(idUsuario);

        if (perfil == null) {
            throw new IllegalArgumentException(
                    "El perfil no está disponible."
            );
        }

        return perfil;
    }

    public void actualizar(Perfil perfil,
                           int idUsuario)
            throws SQLException {

        perfil.setIdUsuario(idUsuario);

        Perfil perfilActual = buscarPorId(idUsuario);

        String rol = perfilActual.getRol();

        if ("AUDIENCIAS_ADMIN".equals(rol)) {

            validarDatos(perfil);

        } else if ("AUDIENCIAS_ABOGADO".equals(rol)) {

            validarTelefono(perfil);

        } else {

            throw new IllegalArgumentException(
                    "No tienes permisos para actualizar el perfil."
            );
        }

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                boolean actualizado;

                if ("AUDIENCIAS_ADMIN".equals(rol)) {

                    actualizado = perfilDAO.actualizar(
                            con,
                            perfil
                    );

                } else {

                    actualizado = perfilDAO.actualizarTelefono(
                            con,
                            perfil
                    );
                }

                if (!actualizado) {

                    throw new SQLException(
                            "No se pudo actualizar el perfil."
                    );
                }

                bitacoraService.registrar(
                        con,
                        idUsuario,
                        "Actualización de perfil",
                        "EDICION",
                        "Usuario #" + idUsuario
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    private void validarDatos(Perfil perfil) {

        if (perfil.getNombre() == null ||
                perfil.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre es obligatorio."
            );
        }

        if (perfil.getNombre().length() > 50) {

            throw new IllegalArgumentException(
                    "El nombre no puede superar los 50 caracteres."
            );
        }

        if (perfil.getApellidoPaterno() == null ||
                perfil.getApellidoPaterno().isBlank()) {

            throw new IllegalArgumentException(
                    "El apellido paterno es obligatorio."
            );
        }

        if (perfil.getApellidoPaterno().length() > 50) {

            throw new IllegalArgumentException(
                    "El apellido paterno no puede superar "
                            + "los 50 caracteres."
            );
        }

        if (perfil.getApellidoMaterno() != null &&
                perfil.getApellidoMaterno().length() > 50) {

            throw new IllegalArgumentException(
                    "El apellido materno no puede superar "
                            + "los 50 caracteres."
            );
        }

        validarTelefono(perfil);
    }

    private void validarTelefono(Perfil perfil) {

        if (perfil.getTelefono() == null ||
                !perfil.getTelefono().matches("[0-9]{10}")) {

            throw new IllegalArgumentException(
                    "El teléfono debe contener 10 dígitos."
            );
        }
    }
}