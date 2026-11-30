package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.copias.model.ArchivoIne.TipoArchivoIne;
import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.RevisionSolicitud;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.service.ValidacionService.IneDescarga;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Validación (RF 3.1) y entrega (RF 5.1). El pago (RF 4.1) lo hace la parte de pagos del equipo:
 * aquí solo se simula el estado PAGADO_EN_PREPARACION con {@link CopiasPrueba#marcarPagada}.
 */
class FlujoCopiasTest {

    private final CopiasPrueba p = new CopiasPrueba();

    private SolicitudCopia privada() {
        return p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-002"), CopiasPrueba.inePng(), CopiasPrueba.USUARIO);
    }

    private SolicitudCopia publica() {
        return p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-001"), null, CopiasPrueba.USUARIO);
    }

    @Test
    void aprobarHabilitaElPagoRegistraRevisionYSoloUnaVez() {
        SolicitudCopia s = privada();
        assertFalse(s.getEstado().sePuedePagar());

        SolicitudCopia aprobada = p.validacionService.aprobar(s.getId(), CopiasPrueba.USUARIO);
        assertEquals(EstadoSolicitud.APROBADO, aprobada.getEstado());
        assertTrue(aprobada.getEstado().sePuedePagar());
        assertEquals(RevisionSolicitud.RESULTADO_APROBADA,
                p.validacionService.ultimaRevision(s.getId()).orElseThrow().getResultado());
        assertThrows(ReglaNegocioException.class, () -> p.validacionService.aprobar(s.getId(), CopiasPrueba.USUARIO));
    }

    @Test
    void rechazarPideMotivoYBloqueaElPago() {
        SolicitudCopia s = privada();
        assertThrows(ReglaNegocioException.class, () -> p.validacionService.rechazar(s.getId(), "  ", CopiasPrueba.USUARIO));

        SolicitudCopia rechazada = p.validacionService.rechazar(s.getId(), "No es parte del expediente", CopiasPrueba.USUARIO);
        assertEquals(EstadoSolicitud.CANCELADO, rechazada.getEstado());
        assertEquals("No es parte del expediente", rechazada.getMotivoRechazo());
        assertEquals(RevisionSolicitud.RESULTADO_RECHAZADA,
                p.validacionService.ultimaRevision(s.getId()).orElseThrow().getResultado());
        assertFalse(rechazada.getEstado().sePuedePagar());
    }

    @Test
    void publicaNoPasaPorValidacionNiTieneRevision() {
        SolicitudCopia s = publica();
        assertThrows(ReglaNegocioException.class, () -> p.validacionService.aprobar(s.getId(), CopiasPrueba.USUARIO));
        assertTrue(p.validacionService.pendientes().isEmpty());
        assertTrue(p.validacionService.ultimaRevision(s.getId()).isEmpty());
    }

    @Test
    void elRfcDelSolicitanteSeComparaConLasPartes() {
        // El formulario de prueba usa el RFC de la demandante de EXP-2026-002
        assertEquals(1, p.validacionService.partesQueCoinciden(privada()).size());
    }

    @Test
    void laIneSoloSeConsultaEnPrivadasYDetectaTipoPorBytes() {
        SolicitudCopia priv = privada();
        IneDescarga descarga = p.validacionService.ine(priv.getId());
        assertEquals(TipoArchivoIne.PNG, descarga.tipo());
        assertEquals("INE-" + priv.getFolio() + ".png", descarga.nombreDescarga());

        assertThrows(ReglaNegocioException.class, () -> p.validacionService.ine(publica().getId()));
    }

    @Test
    void noSeEntregaSinPagar() {
        SolicitudCopia s = publica();
        assertThrows(ReglaNegocioException.class, () -> p.entregaService.entregar(s.getId(), CopiasPrueba.USUARIO));
        assertThrows(ReglaNegocioException.class, () -> p.entregaService.avisarListaParaRecoger(s.getId(), CopiasPrueba.USUARIO));
    }

    @Test
    void entregaAlMomentoInhabilitaElFolio() {
        SolicitudCopia s = publica();
        p.marcarPagada(s);
        SolicitudCopia entregada = p.entregaService.entregar(s.getId(), CopiasPrueba.USUARIO);

        assertEquals(EstadoSolicitud.ENTREGADO, entregada.getEstado());
        assertEquals(CopiasPrueba.USUARIO, entregada.getEntregadoPor());
        assertNotNull(entregada.getFechaEntrega());
        assertThrows(ReglaNegocioException.class, () -> p.entregaService.entregar(s.getId(), CopiasPrueba.USUARIO));
        assertThrows(ReglaNegocioException.class, () -> p.entregaService.avisarListaParaRecoger(s.getId(), CopiasPrueba.USUARIO));
        assertTrue(p.entregaService.pendientes().isEmpty());
    }

    @Test
    void sinCopiaDisponibleSeAvisaPorCorreoYDespuesSeEntrega() {
        SolicitudCopia s = publica();
        p.marcarPagada(s);
        assertEquals(1, p.entregaService.pendientes().size());

        p.entregaService.avisarListaParaRecoger(s.getId(), CopiasPrueba.USUARIO);
        assertEquals(EstadoSolicitud.LISTO_PARA_RECOGER, p.solicitudService.obtener(s.getId()).getEstado());
        // Se puede reenviar el aviso
        p.entregaService.avisarListaParaRecoger(s.getId(), CopiasPrueba.USUARIO);
        assertEquals(2, p.correo.enviados);

        SolicitudCopia entregada = p.entregaService.entregar(s.getId(), CopiasPrueba.USUARIO);
        assertEquals(EstadoSolicitud.ENTREGADO, entregada.getEstado());
    }

    @Test
    void siFallaElCorreoDelAvisoNoCambiaElEstado() {
        SolicitudCopia s = publica();
        p.marcarPagada(s);
        p.correo.falla = true;

        assertThrows(ReglaNegocioException.class, () -> p.entregaService.avisarListaParaRecoger(s.getId(), CopiasPrueba.USUARIO));
        assertEquals(EstadoSolicitud.PAGADO_EN_PREPARACION, p.solicitudService.obtener(s.getId()).getEstado());
    }

    @Test
    void elAvisoEsHtmlConLosDatosCapturadosEscapados() {
        SolicitudCopia s = publica();
        s.setSolicitanteNombre("Ana <b>Ruiz</b> & Cía");
        p.correoService.enviarListaParaRecoger(s);

        assertTrue(p.correo.ultimoHtml.contains("Ana &lt;b&gt;Ruiz&lt;/b&gt; &amp; Cía"));
        assertTrue(p.correo.ultimoHtml.contains(s.getFolio()));
        assertFalse(p.correo.ultimoHtml.contains("<b>Ruiz"));
    }
}
