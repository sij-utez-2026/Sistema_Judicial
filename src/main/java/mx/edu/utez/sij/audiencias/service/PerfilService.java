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
                           int idAdministrador)
            throws SQLException {

        perfil.setIdUsuario(idAdministrador);

        buscarPorId(idAdministrador);

        validarDatos(perfil);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                if (!perfilDAO.actualizar(con, perfil)) {

                    throw new SQLException(
                            "No se pudo actualizar el perfil."
                    );
                }

                bitacoraService.registrar(
                        con,
                        idAdministrador,
                        "Actualización de perfil",
                        "EDICION",
                        "Usuario #" + idAdministrador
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

        if (perfil.getTelefono() == null ||
                !perfil.getTelefono().matches("[0-9]{10}")) {

            throw new IllegalArgumentException(
                    "El teléfono debe contener 10 dígitos."
            );
        }
    }
}