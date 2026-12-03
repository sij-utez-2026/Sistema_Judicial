package mx.edu.utez.sij.segunda.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;
import mx.edu.utez.sij.segunda.Segunda;
import mx.edu.utez.sij.segunda.model.Toca;
import mx.edu.utez.sij.segunda.service.TocaService;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Detalle de la toca con información integrada del expediente (RF 6.1).
 * URL: GET /segunda/tocas/detalle?id=5
 * Vista: WEB-INF/jsp/segunda/tocas/detalle.jsp
 *
 * Un magistrado solo puede ver las tocas de su sala. Un admin puede ver todas.
 *
 */
@WebServlet("/segunda/tocas/detalle")
public class TocaDetalleServlet extends HttpServlet {

    private final TocaService tocaService = Segunda.tocaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // El administrador general solo consulta: no ve ponencias, resoluciones, documentos ni el expediente
        if (SegundaPermisos.bloqueaAdministradorGeneral(request, response)) return;
        Long id = Parametros.numero(request, "id");
        if (id == null) {
            Vistas.noEncontrado(response);
            return;
        }
        Optional<Toca> toca = tocaService.buscar(id);
        if (toca.isEmpty()) {
            Vistas.noEncontrado(response);
            return;
        }

        UsuarioSesion usuario = Segunda.usuarioActual(request);
        if (SegundaPermisos.esMagistrado(usuario)
                && !usuario.getId().equals(toca.get().getMagistradoUsuarioId())) {
            Vistas.noEncontrado(response);
            return;
        }

        request.setAttribute("toca", toca.get());
        request.setAttribute("usuario", usuario);
        // El documento de apelación es opcional. No debe impedir que se muestre
        // el detalle si el dump todavía no contiene documentos_Seg o el registro.
        boolean apelacionPdfDisponible = false;
        try {
            apelacionPdfDisponible = Segunda.documentoDao()
                    .buscarUltimo(toca.get().getId(), "Escrito de apelación").isPresent();
        } catch (RuntimeException ignored) {
            // La toca y sus datos principales siguen siendo consultables.
        }
        request.setAttribute("apelacionPdfDisponible", apelacionPdfDisponible);
        request.setAttribute("expediente", tocaService.expedienteDe(toca.get()));
        request.setAttribute("audiencias", tocaService.audienciasDe(toca.get()));
        request.setAttribute("resolucionPrimera", tocaService.resolucionPrimeraDe(toca.get()));
        request.setAttribute("dictamenes", tocaService.dictamenesDe(toca.get()));
        List<?> ponencias = List.of();
        boolean ponenciaHoy = false;
        Object resolucionVigente = null;
        try {
            ponencias = Segunda.ponenciaService().deToca(id);
            ponenciaHoy = Segunda.ponenciaService().tienePonenciaHoy(id);
        } catch (RuntimeException ignored) {
            // Las ponencias son información complementaria del detalle.
        }
        try {
            resolucionVigente = Segunda.resolucionService().deToca(id).stream()
                    .filter(r -> "VIGENTE".equals(r.getEstado().name()))
                    .findFirst().orElse(null);
        } catch (RuntimeException ignored) {
            // La resolución es información complementaria del detalle.
        }
        request.setAttribute("ponencias", ponencias);
        request.setAttribute("ponenciaHoy", ponenciaHoy);
        request.setAttribute("resolucionVigente", resolucionVigente);

        Vistas.mostrar(request, response, "segunda/tocas/detalle");
    }
}
