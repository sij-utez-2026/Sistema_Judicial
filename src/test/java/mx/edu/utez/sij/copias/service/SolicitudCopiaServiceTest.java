package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.copias.dto.ArchivoSubido;
import mx.edu.utez.sij.copias.model.ArchivoIne;
import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.temporal.ExpedienteApi.TipoExpediente;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SolicitudCopiaServiceTest {

    private final CopiasPrueba p = new CopiasPrueba();

    @Test
    void publicaPasaDirectoAlPagoConDatosNormalizadosYEsenciales() {
        SolicitudCopia s = p.solicitudService.registrar(CopiasPrueba.form("exp-2026-001"), null, CopiasPrueba.USUARIO);

        assertEquals(EstadoSolicitud.LISTO_PARA_PAGO, s.getEstado());
        assertEquals(TipoExpediente.PUBLICO, s.getTipo());
        assertEquals("EXP-2026-001", s.getNumeroExpediente());
        assertEquals("Juzgado Primero Civil de Cuernavaca", s.getJuzgado());
        assertEquals("Civil", s.getMateria());
        assertEquals("Andrea Castro Ruiz", s.getSolicitanteNombre());
        assertEquals("CARA900721MZ4", s.getSolicitanteRfc());
        assertEquals("andrea@example.com", s.getSolicitanteCorreo());
        assertEquals(CopiasPrueba.USUARIO, s.getCapturadoPor());
        assertFalse(s.isTieneIne());
        assertNull(s.getSolicitanteIne());
        assertTrue(s.getFolio().matches("CC-\\d{4}-[A-Z2-9]{6}"));
    }

    @Test
    void publicaIgnoraLaIneAunqueLaAdjunten() {
        SolicitudCopia s = p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-003"), CopiasPrueba.inePng(), CopiasPrueba.USUARIO);
        assertFalse(s.isTieneIne());
        assertNull(s.getSolicitanteIne());
    }

    @Test
    void privadaExigeIneYQuedaEnEsperaDeValidacion() {
        assertThrows(ReglaNegocioException.class,
                () -> p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-002"), null, CopiasPrueba.USUARIO));
        assertEquals(0, p.solicitudService.total());

        SolicitudCopia s = p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-002"), CopiasPrueba.inePng(), CopiasPrueba.USUARIO);
        assertEquals(EstadoSolicitud.EN_ESPERA_VALIDACION, s.getEstado());
        assertTrue(s.isTieneIne());
    }

    @Test
    void ineSoloPdfJpgPngHasta5Mb() {
        ArchivoSubido texto = CopiasPrueba.archivo("ine.txt", "hola".getBytes(StandardCharsets.UTF_8));
        assertThrows(ReglaNegocioException.class,
                () -> p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-004"), texto, CopiasPrueba.USUARIO));

        byte[] grandeBytes = new byte[(int) ArchivoIne.TAMANO_MAXIMO_BYTES + 1];
        grandeBytes[0] = '%';
        grandeBytes[1] = 'P';
        grandeBytes[2] = 'D';
        grandeBytes[3] = 'F';
        ArchivoSubido grande = CopiasPrueba.archivo("ine.pdf", grandeBytes);
        assertThrows(ReglaNegocioException.class,
                () -> p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-004"), grande, CopiasPrueba.USUARIO));

        SolicitudCopia conJpeg = p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-004"), CopiasPrueba.ineJpg(), CopiasPrueba.USUARIO);
        assertTrue(conJpeg.isTieneIne());

        SolicitudCopia conPdf = p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-004"), CopiasPrueba.inePdf(), CopiasPrueba.USUARIO);
        assertTrue(conPdf.isTieneIne());
    }

    @Test
    void expedienteInexistente() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-999"), null, CopiasPrueba.USUARIO));
        assertEquals("El expediente no fue encontrado", e.getMessage());
    }

    @Test
    void elCostoSeCongelaConLaTarifaVigente() {
        SolicitudCopia antes = p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-001"), null, CopiasPrueba.USUARIO);
        p.tarifaService.registrar(new BigDecimal("400.00"), LocalDate.of(2026, 2, 1), 1L);
        SolicitudCopia despues = p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-001"), null, CopiasPrueba.USUARIO);

        assertEquals(new BigDecimal("320.00"), antes.getCosto());
        assertEquals(new BigDecimal("400.00"), despues.getCosto());
        assertNotEquals(antes.getFolio(), despues.getFolio());
    }

    @Test
    void registroFiltraPorTextoYEstado() {
        p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-001"), null, CopiasPrueba.USUARIO);
        SolicitudCopia privada = p.solicitudService.registrar(CopiasPrueba.form("EXP-2026-002"), CopiasPrueba.inePng(), CopiasPrueba.USUARIO);

        assertEquals(2, p.solicitudService.listar(" ", null, 0, 10).getTotalElements());
        assertEquals(1, p.solicitudService.listar(null, EstadoSolicitud.EN_ESPERA_VALIDACION, 0, 10).getTotalElements());
        assertEquals(1, p.solicitudService.listar("exp-2026-002", null, 0, 10).getTotalElements());
        assertEquals(1, p.solicitudService.listar(privada.getFolio().toLowerCase(), null, 0, 10).getTotalElements());
        assertEquals(2, p.solicitudService.listar("castro", null, 0, 10).getTotalElements());
        // Un tamaño de página que no está en la lista usa el de 10
        assertEquals(10, p.solicitudService.listar(null, null, 0, 7).getSize());
        assertEquals(1L, p.solicitudService.totalesPorEstado().get(EstadoSolicitud.LISTO_PARA_PAGO));
        assertFalse(p.solicitudService.totalesPorEstado().isEmpty());
    }
}
