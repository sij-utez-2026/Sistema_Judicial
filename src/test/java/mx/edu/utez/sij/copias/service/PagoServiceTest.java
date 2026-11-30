package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.Pago;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.service.PagoService.PagoRegistrado;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas unitarias del pago simulado y comprobante (RF 4.1). Autor original: Sergio (Corona_Ethan). */
class PagoServiceTest {

    private final CopiasPrueba p = new CopiasPrueba();

    private SolicitudCopia publica() {
        return p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-001"), null, CopiasPrueba.USUARIO);
    }

    private SolicitudCopia privada() {
        return p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-002"), CopiasPrueba.inePng(), CopiasPrueba.USUARIO);
    }

    @Test
    void pagaSolicitudPublicaCambiaEstadoYEnviaComprobante() {
        SolicitudCopia s = publica();

        PagoRegistrado registro = p.pagoService.registrarPago(s.getId(), CopiasPrueba.USUARIO);
        Pago pago = registro.pago();

        assertTrue(pago.getFolioPago().matches("^CP-\\d{4}-[A-Z2-9]{6}$"));
        assertEquals(Pago.CONFIRMADO, pago.getEstado());
        assertEquals(new BigDecimal("320.00"), pago.getMonto());
        assertEquals(CopiasPrueba.USUARIO, pago.getRegistradoPor());
        assertTrue(registro.correoEnviado());

        assertEquals(EstadoSolicitud.PAGADO_EN_PREPARACION, p.solicitudService.obtener(s.getId()).getEstado());
        assertEquals(1, p.correo.enviados);
        assertTrue(p.correo.ultimoHtml.contains(pago.getFolioPago()));
    }

    @Test
    void pagaSolicitudPrivadaDespuesDeAprobar() {
        SolicitudCopia s = privada();
        p.validacionService.aprobar(s.getId(), CopiasPrueba.USUARIO);

        Pago pago = p.pagoService.registrarPago(s.getId(), CopiasPrueba.USUARIO).pago();

        assertEquals(EstadoSolicitud.PAGADO_EN_PREPARACION, p.solicitudService.obtener(s.getId()).getEstado());
        assertEquals(pago.getFolioPago(), p.pagoService.obtenerComprobante(s.getId()).getFolioPago());
    }

    @Test
    void noPermitePagarSiEstaEnEsperaOCancelada() {
        SolicitudCopia enEspera = privada();
        ReglaNegocioException exEspera = assertThrows(ReglaNegocioException.class,
                () -> p.pagoService.registrarPago(enEspera.getId(), CopiasPrueba.USUARIO));
        assertEquals("Debe esperar la aprobación antes de pagar", exEspera.getMessage());

        p.validacionService.rechazar(enEspera.getId(), "No coincide con las partes", CopiasPrueba.USUARIO);
        ReglaNegocioException exCancelada = assertThrows(ReglaNegocioException.class,
                () -> p.pagoService.registrarPago(enEspera.getId(), CopiasPrueba.USUARIO));
        assertEquals("La solicitud fue cancelada y no se puede pagar", exCancelada.getMessage());
    }

    @Test
    void impidePagosDobles() {
        SolicitudCopia s = publica();
        p.pagoService.registrarPago(s.getId(), CopiasPrueba.USUARIO);

        assertThrows(ReglaNegocioException.class,
                () -> p.pagoService.registrarPago(s.getId(), CopiasPrueba.USUARIO));
    }

    @Test
    void folioEntregadoInhabilitaComprobanteYReenvio() {
        SolicitudCopia s = publica();
        p.pagoService.registrarPago(s.getId(), CopiasPrueba.USUARIO);
        p.entregaService.entregar(s.getId(), CopiasPrueba.USUARIO);

        assertThrows(ReglaNegocioException.class, () -> p.pagoService.obtenerComprobante(s.getId()));
        assertThrows(ReglaNegocioException.class, () -> p.pagoService.reenviarComprobante(s.getId()));
    }

    @Test
    void reenviaComprobantePorCorreo() {
        SolicitudCopia s = publica();
        p.pagoService.registrarPago(s.getId(), CopiasPrueba.USUARIO);

        assertTrue(p.pagoService.reenviarComprobante(s.getId()));
        assertEquals(2, p.correo.enviados);
    }

    @Test
    void siFallaElCorreoElPagoQuedaRegistrado() {
        SolicitudCopia s = publica();
        p.correo.falla = true;

        PagoRegistrado registro = p.pagoService.registrarPago(s.getId(), CopiasPrueba.USUARIO);

        assertFalse(registro.correoEnviado());
        assertEquals(EstadoSolicitud.PAGADO_EN_PREPARACION, p.solicitudService.obtener(s.getId()).getEstado());
        assertFalse(p.pagoService.reenviarComprobante(s.getId()));
    }

    @Test
    void elComprobanteEscapaLosDatosCapturados() {
        SolicitudCopia s = publica();
        s.setSolicitanteNombre("Ana <script>x</script>");
        p.solicitudes.save(s);

        p.pagoService.registrarPago(s.getId(), CopiasPrueba.USUARIO);

        assertTrue(p.correo.ultimoHtml.contains("Ana &lt;script&gt;x&lt;/script&gt;"));
        assertFalse(p.correo.ultimoHtml.contains("<script>"));
    }
}
