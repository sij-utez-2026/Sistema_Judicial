package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.model.Abogado;
import mx.edu.utez.sij.audiencias.service.AbogadoService;
import mx.edu.utez.sij.audiencias.service.MateriaCatalogoService;

import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/audiencias/abogados")
public class AbogadosServlet extends HttpServlet {

    private final AbogadoService abogadoService =
            new AbogadoService();

    private final MateriaCatalogoService materiaService =
            new MateriaCatalogoService();

    private boolean verificarPermisos(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        UsuarioSesion usuario = Acceso.usuario(request);

        if (usuario == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return false;
        }

        if (!"user_Aud".equals(usuario.getTabla()) ||
                !"AUDIENCIAS_ADMIN".equals(usuario.getRol())) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN
            );

            return false;
        }

        return true;
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Consulta: también el administrador general (solo ve)
        if (!AudienciasPermisos.verificarConsulta(request, response)) {
            return;
        }

        response.setHeader("Cache-Control", "no-store");

        try {

            cargarDatos(request);

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/AbogadosAudiencias/abogados"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al consultar los abogados.",
                    e
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        if (!verificarPermisos(request, response)) {
            return;
        }

        request.setCharacterEncoding("UTF-8");

        response.setHeader("Cache-Control", "no-store");

        UsuarioSesion usuario = Acceso.usuario(request);

        int idAdministrador =
                Math.toIntExact(usuario.getId());

        String accion = request.getParameter("accion");

        try {

            if (accion == null) {

                throw new IllegalArgumentException(
                        "La acción no es válida."
                );
            }

            switch (accion) {

                case "registrar":

                    registrar(request, idAdministrador);

                    break;

                case "editar":

                    editar(request, idAdministrador);

                    break;

                case "cambiarEstado":

                    cambiarEstado(request, idAdministrador);

                    break;

                default:

                    throw new IllegalArgumentException(
                            "La acción no es válida."
                    );
            }

        } catch (IllegalArgumentException e) {

            FlashMessage.error(
                    request,
                    e.getMessage()
            );

        } catch (SQLException e) {

            getServletContext().log(
                    "Error en la gestión de abogados.",
                    e
            );

            FlashMessage.error(
                    request,
                    "No se pudo completar la operación."
            );
        }

        response.sendRedirect(
                request.getContextPath() +
                        "/audiencias/abogados"
        );
    }

    private void cargarDatos(
            HttpServletRequest request)
            throws SQLException {

        request.setAttribute(
                "abogados",
                abogadoService.listar()
        );

        request.setAttribute(
                "materias",
                materiaService.listarActivas()
        );
    }

    private void registrar(
            HttpServletRequest request,
            int idAdministrador)
            throws SQLException {

        Abogado abogado = obtenerDatosAbogado(request);

        String contrasenaTemporal =
                abogadoService.generarContrasenaTemporal();

        String contrasenaHash =
                abogadoService.cifrarContrasena(
                        contrasenaTemporal
                );

        abogadoService.registrar(
                abogado,
                contrasenaHash,
                idAdministrador
        );

        FlashMessage.exito(
                request,
                "Abogado registrado correctamente.",
                abogado.getNombreCompleto()
        );

        FlashMessage.agregar(
                request,
                "contrasenaTemporal",
                contrasenaTemporal
        );
    }

    private void editar(
            HttpServletRequest request,
            int idAdministrador)
            throws SQLException {

        Abogado abogado = obtenerDatosAbogado(request);

        abogado.setIdUsuario(
                obtenerEntero(
                        request.getParameter("idUsuario"),
                        "El abogado no es válido."
                )
        );

        abogadoService.actualizar(
                abogado,
                idAdministrador
        );

        FlashMessage.exito(
                request,
                "Abogado actualizado correctamente.",
                abogado.getNombreCompleto()
        );
    }

    private void cambiarEstado(
            HttpServletRequest request,
            int idAdministrador)
            throws SQLException {

        int idUsuario = obtenerEntero(
                request.getParameter("idUsuario"),
                "El abogado no es válido."
        );

        String estado = request.getParameter("status");

        if (!"true".equals(estado) &&
                !"false".equals(estado)) {

            throw new IllegalArgumentException(
                    "El estado no es válido."
            );
        }

        boolean status = Boolean.parseBoolean(estado);

        abogadoService.cambiarEstado(
                idUsuario,
                status,
                idAdministrador
        );

        FlashMessage.exito(
                request,
                status
                        ? "Abogado activado correctamente."
                        : "Abogado desactivado correctamente.",
                null
        );
    }

    private Abogado obtenerDatosAbogado(
            HttpServletRequest request) {

        Abogado abogado = new Abogado();

        abogado.setNombre(
                obtenerTexto(request, "nombre")
        );

        abogado.setApellidoPaterno(
                obtenerTexto(request, "apellidoPaterno")
        );

        abogado.setApellidoMaterno(
                obtenerTexto(request, "apellidoMaterno")
        );

        abogado.setCorreo(
                obtenerTexto(request, "correo")
        );

        abogado.setTelefono(
                obtenerTexto(request, "telefono")
        );

        abogado.setCedulaProfesional(
                obtenerTexto(request, "cedulaProfesional")
        );

        abogado.setClaveMateria(
                obtenerEntero(
                        request.getParameter("claveMateria"),
                        "Debes seleccionar una materia."
                )
        );

        String fecha = obtenerTexto(
                request,
                "fechaNombramiento"
        );

        if (!fecha.isBlank()) {

            try {

                abogado.setFechaNombramiento(
                        LocalDate.parse(fecha)
                );

            } catch (DateTimeParseException e) {

                throw new IllegalArgumentException(
                        "La fecha de nombramiento no es válida."
                );
            }
        }

        return abogado;
    }

    private String obtenerTexto(
            HttpServletRequest request,
            String parametro) {

        String valor = request.getParameter(parametro);

        return valor == null ? "" : valor.trim();
    }

    private int obtenerEntero(
            String valor,
            String mensajeError) {

        try {

            int numero = Integer.parseInt(valor);

            if (numero <= 0) {

                throw new IllegalArgumentException(
                        mensajeError
                );
            }

            return numero;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    mensajeError
            );
        }
    }
}