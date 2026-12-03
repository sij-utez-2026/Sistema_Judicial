package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.AbogadoDAO;
import mx.edu.utez.sij.audiencias.model.Abogado;
import mx.edu.utez.sij.nucleo.acceso.Contrasena;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class AbogadoService {

    private final AbogadoDAO abogadoDAO =
            new AbogadoDAO();

    private final BitacoraService bitacoraService =
            new BitacoraService();

    public int obtenerRolAbogado()
            throws SQLException {

        return abogadoDAO.obtenerRolAbogado();
    }

    public List<Abogado> listar()
            throws SQLException {

        return abogadoDAO.listar(
                obtenerRolAbogado()
        );
    }

    public Abogado buscarPorId(int idUsuario)
            throws SQLException {

        return abogadoDAO.buscarPorId(
                idUsuario,
                obtenerRolAbogado()
        );
    }

    public String generarContrasenaTemporal() {

        return Contrasena.generarTemporal();
    }

    public String cifrarContrasena(String contrasena) {

        return Contrasena.cifrar(contrasena);
    }

    public void registrar(Abogado abogado,
                          String contrasenaHash,
                          int idAdministrador)
            throws SQLException {

        abogado.setIdUsuario(0);
        abogado.setIdRol(obtenerRolAbogado());
        abogado.setStatus(true);

        validarDatos(abogado);

        if (contrasenaHash == null ||
                contrasenaHash.isBlank()) {

            throw new IllegalArgumentException(
                    "La contraseña no es válida."
            );
        }

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                if (!abogadoDAO.registrar(
                        con, abogado, contrasenaHash)) {

                    throw new SQLException(
                            "No se pudo registrar el abogado."
                    );
                }

                bitacoraService.registrar(
                        con,
                        idAdministrador,
                        "Registro de abogado",
                        "CREACION",
                        "Abogado #" + abogado.getIdUsuario()
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public void actualizar(Abogado abogado,
                           int idAdministrador)
            throws SQLException {

        int idRolAbogado = obtenerRolAbogado();

        Abogado abogadoActual = abogadoDAO.buscarPorId(
                abogado.getIdUsuario(),
                idRolAbogado
        );

        if (abogadoActual == null) {

            throw new IllegalArgumentException(
                    "El abogado no existe."
            );
        }

        validarDatos(abogado);

        if (!Objects.equals(
                abogadoActual.getClaveMateria(),
                abogado.getClaveMateria())
                && abogadoDAO.tieneMesaAsignada(
                abogado.getIdUsuario())) {

            throw new IllegalArgumentException(
                    "No se puede cambiar la materia de un abogado "
                            + "que tiene una mesa asignada."
            );
        }

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                if (!abogadoDAO.actualizar(
                        con, abogado, idRolAbogado)) {

                    throw new SQLException(
                            "No se pudo actualizar el abogado."
                    );
                }

                bitacoraService.registrar(
                        con,
                        idAdministrador,
                        "Edición de abogado",
                        "EDICION",
                        "Abogado #" + abogado.getIdUsuario()
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public void cambiarEstado(int idUsuario,
                              boolean status,
                              int idAdministrador)
            throws SQLException {

        int idRolAbogado = obtenerRolAbogado();

        Abogado abogado = abogadoDAO.buscarPorId(
                idUsuario,
                idRolAbogado
        );

        if (abogado == null) {

            throw new IllegalArgumentException(
                    "El abogado no existe."
            );
        }

        if (abogado.isStatus() == status) {

            throw new IllegalArgumentException(
                    "El abogado ya tiene ese estado."
            );
        }

        if (!status &&
                abogadoDAO.tieneMesaAsignada(idUsuario)) {

            throw new IllegalArgumentException(
                    "No se puede desactivar un abogado "
                            + "que tiene una mesa asignada."
            );
        }

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                if (!abogadoDAO.cambiarEstado(
                        con,
                        idUsuario,
                        status,
                        idRolAbogado)) {

                    throw new SQLException(
                            "No se pudo cambiar el estado del abogado."
                    );
                }

                bitacoraService.registrar(
                        con,
                        idAdministrador,
                        status
                                ? "Activación de abogado"
                                : "Desactivación de abogado",
                        "EDICION",
                        "Abogado #" + idUsuario
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    private void validarDatos(Abogado abogado)
            throws SQLException {

        if (abogado.getNombre() == null ||
                abogado.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre es obligatorio."
            );
        }

        if (abogado.getNombre().length() > 50) {

            throw new IllegalArgumentException(
                    "El nombre no puede superar los 50 caracteres."
            );
        }

        if (abogado.getApellidoPaterno() == null ||
                abogado.getApellidoPaterno().isBlank()) {

            throw new IllegalArgumentException(
                    "El apellido paterno es obligatorio."
            );
        }

        if (abogado.getApellidoPaterno().length() > 50) {

            throw new IllegalArgumentException(
                    "El apellido paterno no puede superar los 50 caracteres."
            );
        }

        if (abogado.getApellidoMaterno() != null &&
                abogado.getApellidoMaterno().length() > 50) {

            throw new IllegalArgumentException(
                    "El apellido materno no puede superar los 50 caracteres."
            );
        }

        if (abogado.getCorreo() == null ||
                abogado.getCorreo().isBlank()) {

            throw new IllegalArgumentException(
                    "El correo es obligatorio."
            );
        }

        if (abogado.getCorreo().length() > 150 ||
                !abogado.getCorreo().matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "El correo electrónico no es válido."
            );
        }

        if (abogadoDAO.existeCorreo(
                abogado.getCorreo(),
                abogado.getIdUsuario())) {

            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado."
            );
        }

        if (abogado.getTelefono() == null ||
                !abogado.getTelefono().matches("[0-9]{10}")) {

            throw new IllegalArgumentException(
                    "El teléfono debe contener 10 dígitos."
            );
        }

        if (abogado.getCedulaProfesional() == null ||
                abogado.getCedulaProfesional().isBlank()) {

            throw new IllegalArgumentException(
                    "La cédula profesional es obligatoria."
            );
        }

        if (abogado.getCedulaProfesional().length() > 20) {

            throw new IllegalArgumentException(
                    "La cédula profesional no puede superar los 20 caracteres."
            );
        }

        if (abogado.getClaveMateria() == null ||
                abogado.getClaveMateria() <= 0) {

            throw new IllegalArgumentException(
                    "Debes seleccionar una materia."
            );
        }

        if (!abogadoDAO.existeMateriaActiva(
                abogado.getClaveMateria())) {

            throw new IllegalArgumentException(
                    "La materia seleccionada no está disponible."
            );
        }
    }
}