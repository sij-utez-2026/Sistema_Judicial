package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.copias.dao.PagoDaoMemoria;
import mx.edu.utez.sij.copias.dao.RevisionSolicitudDaoMemoria;
import mx.edu.utez.sij.copias.dao.SolicitudCopiaDaoMemoria;
import mx.edu.utez.sij.copias.dao.TarifaDaoMemoria;
import mx.edu.utez.sij.copias.dto.ArchivoSubido;
import mx.edu.utez.sij.copias.dto.SolicitudForm;
import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.temporal.ExpedienteApiTemporal;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * Arma los services de Copias con los DAO en memoria (sin conectarse a MySQL), nuevos para cada prueba.
 * {@code correo.falla = true} simula que el servidor de correo no responde.
 */
class CopiasPrueba {

    static class CorreoDePrueba implements EnvioCorreo {
        boolean falla;
        int enviados;
        String ultimoHtml;

        @Override
        public boolean enviar(String destinatario, String asunto, String html) {
            if (falla) {
                return false;
            }
            enviados++;
            ultimoHtml = html;
            return true;
        }
    }

    // Id de usuario de prueba (en producción corresponde a user_Ofc.id_usuario)
    static final Long USUARIO = 7L;

    final SolicitudCopiaDaoMemoria solicitudes = new SolicitudCopiaDaoMemoria();
    final RevisionSolicitudDaoMemoria revisiones = new RevisionSolicitudDaoMemoria(solicitudes);
    final CorreoDePrueba correo = new CorreoDePrueba();

    final TarifaService tarifaService = new TarifaService(new TarifaDaoMemoria());
    final FolioService folioService = new FolioService(solicitudes);
    final ExpedienteApiTemporal expedienteApi = new ExpedienteApiTemporal();
    final SolicitudCopiaService solicitudService = new SolicitudCopiaService(
            solicitudes, expedienteApi, tarifaService, folioService);
    final ValidacionService validacionService = new ValidacionService(
            solicitudes, revisiones, solicitudService, expedienteApi);
    final CorreoCopiasService correoService = new CorreoCopiasService(correo);
    final PagoDaoMemoria pagos = new PagoDaoMemoria();
    final PagoService pagoService = new PagoService(pagos, solicitudes, solicitudService, correoService);
    final EntregaService entregaService = new EntregaService(solicitudes, solicitudService, correoService);

    CopiasPrueba() {
        tarifaService.registrar(new BigDecimal("320.00"), LocalDate.of(2026, 1, 1), 1L);
    }

    // EXP-2026-001 y 003 son públicos; EXP-2026-002 y 004 privados (ExpedienteApiTemporal)
    static SolicitudForm form(String expediente) {
        SolicitudForm form = new SolicitudForm();
        form.setNumeroExpediente(expediente);
        form.setSolicitanteNombre("  Andrea   Castro Ruiz ");
        form.setSolicitanteRfc(" cara900721mz4 ");
        form.setSolicitanteCorreo(" Andrea@Example.com ");
        return form;
    }

    static ArchivoSubido archivo(String nombre, byte[] bytes) {
        return new ArchivoSubido(nombre, bytes.length, new ByteArrayInputStream(bytes));
    }

    static ArchivoSubido inePng() {
        return archivo("ine.png", new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});
    }

    static ArchivoSubido ineJpg() {
        return archivo("INE.JPEG", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0});
    }

    static ArchivoSubido inePdf() {
        return archivo("ine.pdf", "%PDF-1.7\nprueba".getBytes(StandardCharsets.US_ASCII));
    }

    /** La parte de pagos la hace otro compañero: aquí solo se simula el estado PAGADO_EN_PREPARACION. */
    void marcarPagada(SolicitudCopia solicitud) {
        solicitudes.actualizarEstado(solicitud.getId(), EstadoSolicitud.PAGADO_EN_PREPARACION);
    }
}
