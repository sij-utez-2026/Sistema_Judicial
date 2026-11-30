package mx.edu.utez.sij.copias.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.copias.Copias;
import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.service.SolicitudCopiaService;
import mx.edu.utez.sij.copias.sesion.UsuarioCopias;
import mx.edu.utez.sij.copias.temporal.AccesoTemporal;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.util.Map;

/**
 * Inicio del módulo (/copias): resumen de solicitudes por estado y últimas solicitudes
 * (WEB-INF/jsp/copias/inicio.jsp).
 */
@WebServlet("/copias")
public class InicioCopiasServlet extends HttpServlet {

    private final SolicitudCopiaService solicitudService = Copias.solicitudService();
    private final AccesoTemporal acceso = Copias.acceso();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        UsuarioCopias usuario = acceso.exigirAcceso(request, response);
        if (usuario == null) {
            return;
        }
        Map<EstadoSolicitud, Long> totales = solicitudService.totalesPorEstado();
        long totalSolicitudes = totales.values().stream().mapToLong(Long::longValue).sum();
        long porValidar = totales.getOrDefault(EstadoSolicitud.EN_ESPERA_VALIDACION, 0L);
        long sinPagar = totales.getOrDefault(EstadoSolicitud.LISTO_PARA_PAGO, 0L)
                + totales.getOrDefault(EstadoSolicitud.APROBADO, 0L);
        long porEntregar = totales.getOrDefault(EstadoSolicitud.PAGADO_EN_PREPARACION, 0L)
                + totales.getOrDefault(EstadoSolicitud.LISTO_PARA_RECOGER, 0L);

        request.setAttribute("totales", totales);
        request.setAttribute("estados", EstadoSolicitud.values());
        request.setAttribute("totalSolicitudes", totalSolicitudes);
        request.setAttribute("porValidar", porValidar);
        request.setAttribute("porEntregar", porEntregar);
        request.setAttribute("sinPagar", sinPagar);
        request.setAttribute("recientes", solicitudService.listar(null, null, 0, 10).getContent());
        Vistas.mostrar(request, response, "copias/inicio");
    }
}
