package mx.edu.utez.sij.segunda.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.contratos.ReglaNegocioException;
import mx.edu.utez.sij.nucleo.contratos.segunda.SolicitudTocaDto;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.segunda.Segunda;
import mx.edu.utez.sij.segunda.dto.RecepcionPendienteDto;
import mx.edu.utez.sij.segunda.model.Sala;
import mx.edu.utez.sij.segunda.service.RecepcionTocaService;
import mx.edu.utez.sij.segunda.service.SalaService;
import mx.edu.utez.sij.segunda.service.TocaService;
import mx.edu.utez.sij.segunda.dao.RecepcionPendienteDaoMySql;
import mx.edu.utez.sij.segunda.dao.BitacoraDaoMySql;
import mx.edu.utez.sij.segunda.model.Toca;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** El magistrado de la sala acepta las solicitudes que Oficialía dejó enviadas. */
@WebServlet("/segunda/tocas/recibir")
public class RecibirTocaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = exigirMagistrado(request, response);
        if (usuario == null) return;

        request.setAttribute("pendientes", pendientesDeUsuario(usuario));
        request.setAttribute("usuario", usuario);
        request.getRequestDispatcher("/WEB-INF/jsp/segunda/tocas/recibir.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        UsuarioSesion usuario = exigirMagistrado(request, response);
        if (usuario == null) return;

        String numero = texto(request.getParameter("numeroExpediente"));
        try {
            if (numero == null) throw new IllegalArgumentException("Seleccione una solicitud pendiente.");
            RecepcionPendienteDto origen = pendienteDelMagistrado(numero, usuario);
            String folio = Segunda.recepcionTocaService().recibir(new SolicitudTocaDto(
                    origen.getNumeroExpediente(), origen.getMateriaId(), origen.getJuzgadoOrigenId(),
                    origen.getDistritoId(), origen.getSalaId(), null));

            Segunda.bitacoraDao().registrar("SEGUNDA", "toca_Seg", null, "Aceptación de toca",
                    usuario.getId(), null,
                    Map.of("folioToca", folio, "expediente", origen.getNumeroExpediente(),
                            "salaId", origen.getSalaId(), "estado", "Nueva"),
                    "Aceptada por el magistrado de " + origen.getSalaNombre(), "green");
            FlashMessage.exito(request, "Toca aceptada",
                    "La toca " + folio + " quedó asignada a su sala.");
            response.sendRedirect(request.getContextPath() + "/segunda/tocas");
        } catch (ReglaNegocioException | IllegalArgumentException e) {
            FlashMessage.error(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/segunda/tocas/recibir");
        } catch (RuntimeException e) {
            FlashMessage.error(request, "No fue posible aceptar la solicitud. Intente nuevamente.");
            response.sendRedirect(request.getContextPath() + "/segunda/tocas/recibir");
        }
    }

    private UsuarioSesion exigirMagistrado(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        UsuarioSesion usuario = Segunda.usuarioActual(request);
        if (!SegundaPermisos.esMagistrado(usuario)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Solo el magistrado asignado a la sala puede aceptar la solicitud.");
            return null;
        }
        return usuario;
    }

    private List<RecepcionPendienteDto> pendientesDeUsuario(UsuarioSesion usuario) {
        return Segunda.recepcionPendienteDao().listar().stream()
                .filter(p -> esSalaDelMagistrado(p.getSalaId(), usuario.getId()))
                .toList();
    }

    private RecepcionPendienteDto pendienteDelMagistrado(String numero, UsuarioSesion usuario) {
        RecepcionPendienteDto pendiente = Segunda.recepcionPendienteDao().buscarPendiente(numero)
                .orElseThrow(() -> new IllegalArgumentException("La solicitud no está pendiente o ya fue aceptada."));
        if (!esSalaDelMagistrado(pendiente.getSalaId(), usuario.getId())) {
            throw new IllegalArgumentException("La solicitud no corresponde a su sala.");
        }
        return pendiente;
    }

    private boolean esSalaDelMagistrado(Long salaId, Long usuarioId) {
        if (salaId == null || usuarioId == null) return false;
        return Segunda.salaService().buscar(salaId)
                .map(Sala::getMagistradoUsuarioId)
                .map(usuarioId::equals)
                .orElse(false);
    }

    private String texto(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
