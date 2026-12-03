package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.MesaDAO;
import mx.edu.utez.sij.audiencias.model.Mesa;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class MesaService {

    private final MesaDAO mesaDAO =
            new MesaDAO();

    private final BitacoraService bitacoraService =
            new BitacoraService();

    public Mesa obtenerJuzgadoAdministrador(int idAdministrador)
            throws SQLException {

        Mesa asignacion = mesaDAO.obtenerJuzgadoAdministrador(
                idAdministrador
        );

        if (asignacion == null) {

            throw new IllegalArgumentException(
                    "El administrador no tiene un juzgado activo asignado."
            );
        }

        return asignacion;
    }

    public List<Mesa> listar(int idAdministrador)
            throws SQLException {

        Mesa asignacion = obtenerJuzgadoAdministrador(
                idAdministrador
        );

        List<Mesa> mesas = mesaDAO.listar(
                asignacion.getClaveJuzgado()
        );

        bitacoraService.registrar(
                idAdministrador,
                "Consulta de mesas",
                "CONSULTA",
                "Juzgado #" + asignacion.getClaveJuzgado()
        );

        return mesas;
    }

    /** Las mesas de todos los juzgados (consulta del administrador general). */
    public List<Mesa> listarTodas() throws SQLException {
        return mesaDAO.listarTodas();
    }

    public Mesa buscarPorId(int idMesa,
                            int idAdministrador)
            throws SQLException {

        Mesa asignacion = obtenerJuzgadoAdministrador(
                idAdministrador
        );

        return mesaDAO.buscarPorId(
                idMesa,
                asignacion.getClaveJuzgado()
        );
    }

    public void registrar(Mesa mesa,
                          int idAdministrador)
            throws SQLException {

        Mesa asignacion = obtenerJuzgadoAdministrador(
                idAdministrador
        );

        mesa.setIdMesa(0);
        mesa.setEstado("ACTIVO");

        mesa.setClaveJuzgado(
                asignacion.getClaveJuzgado()
        );

        mesa.setIdDistrito(
                asignacion.getIdDistrito()
        );

        validarDatos(mesa);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                if (!mesaDAO.registrar(
                        con,
                        mesa,
                        asignacion.getClaveJuzgado())) {

                    throw new SQLException(
                            "No se pudo registrar la mesa."
                    );
                }

                bitacoraService.registrar(
                        con,
                        idAdministrador,
                        "Registro de mesa",
                        "CREACION",
                        "Mesa #" + mesa.getIdMesa()
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public void actualizar(Mesa mesa,
                           int idAdministrador)
            throws SQLException {

        Mesa asignacion = obtenerJuzgadoAdministrador(
                idAdministrador
        );

        Mesa mesaActual = mesaDAO.buscarPorId(
                mesa.getIdMesa(),
                asignacion.getClaveJuzgado()
        );

        if (mesaActual == null) {

            throw new IllegalArgumentException(
                    "La mesa no existe o no pertenece a tu juzgado."
            );
        }

        mesa.setClaveJuzgado(
                asignacion.getClaveJuzgado()
        );

        mesa.setIdDistrito(
                asignacion.getIdDistrito()
        );

        validarDatos(mesa);

        boolean cambioAbogado =
                mesaActual.getIdAbogadoAsignado()
                        != mesa.getIdAbogadoAsignado();

        boolean cambioMateria =
                mesaActual.getClaveMateria()
                        != mesa.getClaveMateria();

        if ((cambioAbogado || cambioMateria)
                && mesaDAO.tieneExpedientesActivos(
                mesa.getIdMesa())) {

            throw new IllegalArgumentException(
                    "No se puede cambiar el abogado o la materia "
                            + "de una mesa que tiene expedientes activos."
            );
        }

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                if (!mesaDAO.actualizar(
                        con,
                        mesa,
                        asignacion.getClaveJuzgado())) {

                    throw new SQLException(
                            "No se pudo actualizar la mesa."
                    );
                }

                bitacoraService.registrar(
                        con,
                        idAdministrador,
                        "Edición de mesa",
                        "EDICION",
                        "Mesa #" + mesa.getIdMesa()
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public void cambiarEstado(int idMesa,
                              String estado,
                              int idAdministrador)
            throws SQLException {

        if (!"ACTIVO".equals(estado) &&
                !"INACTIVO".equals(estado)) {

            throw new IllegalArgumentException(
                    "El estado de la mesa no es válido."
            );
        }

        Mesa asignacion = obtenerJuzgadoAdministrador(
                idAdministrador
        );

        Mesa mesa = mesaDAO.buscarPorId(
                idMesa,
                asignacion.getClaveJuzgado()
        );

        if (mesa == null) {

            throw new IllegalArgumentException(
                    "La mesa no existe o no pertenece a tu juzgado."
            );
        }

        if (estado.equals(mesa.getEstado())) {

            throw new IllegalArgumentException(
                    "La mesa ya tiene ese estado."
            );
        }

        if ("INACTIVO".equals(estado) &&
                mesaDAO.tieneExpedientesActivos(idMesa)) {

            throw new IllegalArgumentException(
                    "No se puede desactivar una mesa "
                            + "que tiene expedientes activos."
            );
        }

        if ("ACTIVO".equals(estado)) {

            validarDatos(mesa);
        }

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                if (!mesaDAO.cambiarEstado(
                        con,
                        idMesa,
                        estado,
                        asignacion.getClaveJuzgado())) {

                    throw new SQLException(
                            "No se pudo cambiar el estado de la mesa."
                    );
                }

                bitacoraService.registrar(
                        con,
                        idAdministrador,
                        "ACTIVO".equals(estado)
                                ? "Activación de mesa"
                                : "Desactivación de mesa",
                        "EDICION",
                        "Mesa #" + idMesa
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    private void validarDatos(Mesa mesa)
            throws SQLException {

        if (mesa.getNombreMesa() == null ||
                mesa.getNombreMesa().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la mesa es obligatorio."
            );
        }

        if (mesa.getNombreMesa().length() > 100) {

            throw new IllegalArgumentException(
                    "El nombre de la mesa no puede "
                            + "superar los 100 caracteres."
            );
        }

        if (mesa.getClaveMateria() <= 0) {

            throw new IllegalArgumentException(
                    "Debes seleccionar una materia."
            );
        }

        if (!mesaDAO.existeMateriaActiva(
                mesa.getClaveMateria())) {

            throw new IllegalArgumentException(
                    "La materia seleccionada no está disponible."
            );
        }

        if (mesa.getIdDistrito() <= 0) {

            throw new IllegalArgumentException(
                    "El administrador no tiene un distrito asignado."
            );
        }

        if (mesa.getClaveJuzgado() <= 0) {

            throw new IllegalArgumentException(
                    "El administrador no tiene un juzgado asignado."
            );
        }

        if (!mesaDAO.existeJuzgadoActivo(
                mesa.getClaveJuzgado(),
                mesa.getIdDistrito())) {

            throw new IllegalArgumentException(
                    "El juzgado asignado no está disponible "
                            + "o no pertenece al distrito correspondiente."
            );
        }

        if (mesa.getIdAbogadoAsignado() <= 0) {

            throw new IllegalArgumentException(
                    "Debes seleccionar un abogado."
            );
        }

        if (!mesaDAO.abogadoDisponible(
                mesa.getIdAbogadoAsignado(),
                mesa.getClaveMateria(),
                mesa.getIdMesa())) {

            throw new IllegalArgumentException(
                    "El abogado no está disponible, "
                            + "pertenece a otra materia "
                            + "o ya tiene una mesa asignada."
            );
        }

        if (mesaDAO.existeNombreMesa(
                mesa.getNombreMesa(),
                mesa.getClaveJuzgado(),
                mesa.getIdMesa())) {

            throw new IllegalArgumentException(
                    "Ya existe una mesa con ese nombre "
                            + "en el juzgado asignado."
            );
        }
    }
}