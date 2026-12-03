package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mx.edu.utez.sij.audiencias.model.Mesa;
import mx.edu.utez.sij.audiencias.service.MesaService;
import mx.edu.utez.sij.audiencias.service.MateriaCatalogoService;
import mx.edu.utez.sij.audiencias.service.CatalogoJudicialService;

import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/audiencias/mesas")
public class MesasServlet extends HttpServlet {

    private final MesaService mesaService =
            new MesaService();

    private final MateriaCatalogoService materiaService =
            new MateriaCatalogoService();

    private final CatalogoJudicialService catalogoService =
            new CatalogoJudicialService();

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
                (!"AUDIENCIAS_ADMIN".equals(usuario.getRol()) &&
                        !"AUDIENCIAS_ADMIN".equals(usuario.getRol()))) {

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

        UsuarioSesion usuario = Acceso.usuario(request);

        try {

            if (usuario.isAdministradorGeneral()) {
                // No tiene juzgado: ve las mesas de todos los juzgados, sin poder registrar ni editar
                request.setAttribute("mesas", mesaService.listarTodas());
                request.setAttribute("materias", materiaService.listarActivas());
                request.setAttribute("abogados", catalogoService.listarAbogadosActivos());
            } else {
                cargarDatos(request, Math.toIntExact(usuario.getId()));
            }

            Vistas.mostrar(
                    request,
                    response,
                    "audiencias/AbogadosAudiencias/mesas"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    e.getMessage()
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Error al consultar las mesas.",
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
                    "Error en la gestión de mesas.",
                    e
            );

            FlashMessage.error(
                    request,
                    "No se pudo completar la operación."
            );
        }

        response.sendRedirect(
                request.getContextPath() +
                        "/audiencias/mesas"
        );
    }

    private void cargarDatos(
            HttpServletRequest request,
            int idAdministrador)
            throws SQLException {

        Mesa asignacion =
                mesaService.obtenerJuzgadoAdministrador(
                        idAdministrador
                );

        request.setAttribute(
                "mesas",
                mesaService.listar(idAdministrador)
        );

        request.setAttribute(
                "materias",
                materiaService.listarActivas()
        );

        request.setAttribute(
                "idDistrito",
                asignacion.getIdDistrito()
        );

        request.setAttribute(
                "nombreDistrito",
                asignacion.getNombreDistrito()
        );

        request.setAttribute(
                "claveJuzgado",
                asignacion.getClaveJuzgado()
        );

        request.setAttribute(
                "nombreJuzgado",
                asignacion.getNombreJuzgado()
        );

        request.setAttribute(
                "abogados",
                catalogoService.listarAbogadosActivos()
        );
    }

    private void registrar(
            HttpServletRequest request,
            int idAdministrador)
            throws SQLException {

        Mesa mesa = obtenerDatosMesa(request);

        mesaService.registrar(
                mesa,
                idAdministrador
        );

        FlashMessage.exito(
                request,
                "Mesa registrada correctamente.",
                null
        );
    }

    private void editar(
            HttpServletRequest request,
            int idAdministrador)
            throws SQLException {

        Mesa mesa = obtenerDatosMesa(request);

        mesa.setIdMesa(
                obtenerEntero(
                        request.getParameter("idMesa"),
                        "La mesa no es válida."
                )
        );

        mesaService.actualizar(
                mesa,
                idAdministrador
        );

        FlashMessage.exito(
                request,
                "Mesa actualizada correctamente.",
                null
        );
    }

    private void cambiarEstado(
            HttpServletRequest request,
            int idAdministrador)
            throws SQLException {

        int idMesa = obtenerEntero(
                request.getParameter("idMesa"),
                "La mesa no es válida."
        );

        String estado = request.getParameter("estado");

        mesaService.cambiarEstado(
                idMesa,
                estado,
                idAdministrador
        );

        FlashMessage.exito(
                request,
                "ACTIVO".equals(estado)
                        ? "Mesa activada correctamente."
                        : "Mesa desactivada correctamente.",
                null
        );
    }

    private Mesa obtenerDatosMesa(
            HttpServletRequest request) {

        Mesa mesa = new Mesa();

        mesa.setNombreMesa(
                obtenerTexto(request, "nombreMesa")
        );

        mesa.setClaveMateria(
                obtenerEntero(
                        request.getParameter("claveMateria"),
                        "Debes seleccionar una materia."
                )
        );

        mesa.setIdAbogadoAsignado(
                obtenerEntero(
                        request.getParameter("idAbogadoAsignado"),
                        "Debes seleccionar un abogado."
                )
        );

        return mesa;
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