package mx.edu.utez.sij.copias.service;

import mx.edu.utez.sij.copias.dao.SolicitudCopiaDao;
import mx.edu.utez.sij.copias.dto.ArchivoSubido;
import mx.edu.utez.sij.copias.dto.SolicitudForm;
import mx.edu.utez.sij.copias.model.ArchivoIne;
import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.Formatos;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.model.Tarifa;
import mx.edu.utez.sij.copias.temporal.ExpedienteApi;
import mx.edu.utez.sij.copias.temporal.ExpedienteApi.ExpedienteDto;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;
import mx.edu.utez.sij.nucleo.web.Pagina;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Captura y consulta de solicitudes (RF 2.1, 2.2 y 2.3). El trabajador captura los datos que le da el solicitante:
 * - expediente público → "Listo para pago" (en BD: APROBADA; no pide INE),
 * - expediente privado → "En espera de validación" (en BD: EN_REVISION; exige INE en MEDIUMBLOB;
 *   no se puede pagar hasta el visto bueno, RN-01).
 * El tipo no lo elige nadie: lo dice {@code expediente_Ofc.clasificacion} vía {@link ExpedienteApi}.
 */
public class SolicitudCopiaService {

    public static final String MODULO = "COPIAS";
    public static final List<String> TIPOS_INE = ArchivoIne.TIPOS_PERMITIDOS;
    public static final int TAMANO_MAXIMO_INE_MB = ArchivoIne.TAMANO_MAXIMO_MB;

    public static final int TAMANO_PAGINA = 10;
    public static final List<Integer> TAMANOS_PAGINA = List.of(10, 25, 50);

    private final SolicitudCopiaDao solicitudDao;
    private final ExpedienteApi expedienteApi;
    private final TarifaService tarifaService;
    private final FolioService folioService;

    public SolicitudCopiaService(SolicitudCopiaDao solicitudDao, ExpedienteApi expedienteApi,
                                 TarifaService tarifaService, FolioService folioService) {
        this.solicitudDao = solicitudDao;
        this.expedienteApi = expedienteApi;
        this.tarifaService = tarifaService;
        this.folioService = folioService;
    }

    /** Paso 1: buscar el expediente para saber si es público o privado. */
    public ExpedienteDto buscarExpediente(String numeroExpediente) {
        if (numeroExpediente == null || numeroExpediente.isBlank()) {
            throw new ReglaNegocioException("Escriba el número de expediente");
        }
        return expedienteApi.buscar(numeroExpediente.trim())
                .orElseThrow(() -> new ReglaNegocioException("El expediente no fue encontrado"));
    }

    /**
     * Paso 2: registrar la solicitud con los datos del solicitante (y la INE si es privado).
     * {@code usuarioId}: id de {@code user_Ofc} que captura la solicitud (lo pasa el servlet).
     */
    public SolicitudCopia registrar(SolicitudForm form, ArchivoSubido ine, Long usuarioId) {
        ExpedienteDto expediente = buscarExpediente(form.getNumeroExpediente());
        boolean privado = expediente.tipo() == ExpedienteApi.TipoExpediente.PRIVADO;
        Tarifa tarifa = tarifaService.vigente();

        SolicitudCopia solicitud = new SolicitudCopia();
        solicitud.setFolio(folioService.folioSolicitud());
        // Datos del expediente de Oficialía
        solicitud.setNumeroExpediente(expediente.numeroExpediente());
        solicitud.setTipo(expediente.tipo());
        solicitud.setJuzgadoId(expediente.juzgadoId());
        solicitud.setJuzgado(expediente.juzgado());
        solicitud.setMateriaId(expediente.materiaId());
        solicitud.setMateria(expediente.materia());
        // Solicitante
        solicitud.setSolicitanteNombre(form.getSolicitanteNombre().trim().replaceAll("\\s+", " "));
        solicitud.setSolicitanteRfc(form.getSolicitanteRfc().trim().toUpperCase(Locale.ROOT));
        solicitud.setSolicitanteCorreo(form.getSolicitanteCorreo().trim().toLowerCase(Locale.ROOT));
        // Costo congelado con la tarifa vigente
        solicitud.setTarifaId(tarifa.getId());
        solicitud.setCosto(tarifa.getMonto());
        solicitud.setCapturadoPor(usuarioId);
        solicitud.setFechaSolicitud(Formatos.ahora());

        if (privado) {
            byte[] ineBytes = ArchivoIne.leerYValidar(ine);
            solicitud.setSolicitanteIne(ineBytes);
            solicitud.setEstado(EstadoSolicitud.EN_ESPERA_VALIDACION);
        } else {
            solicitud.setSolicitanteIne(null);
            solicitud.setEstado(EstadoSolicitud.LISTO_PARA_PAGO);
        }

        return solicitudDao.save(solicitud);
    }

    public Optional<SolicitudCopia> buscar(Long id) {
        return solicitudDao.findById(id);
    }

    /** Para los services: la solicitud o un error de negocio. */
    public SolicitudCopia obtener(Long id) {
        return buscar(id).orElseThrow(() -> new ReglaNegocioException("No se encontraron registros"));
    }

    /** Registro de solicitudes con filtros opcionales (null o vacío = no filtra). */
    public Pagina<SolicitudCopia> listar(String texto, EstadoSolicitud estado, int pagina, int tamano) {
        int tamanoValido = TAMANOS_PAGINA.contains(tamano) ? tamano : TAMANO_PAGINA;
        String filtro = (texto == null || texto.isBlank()) ? null : texto.trim();
        return solicitudDao.buscar(filtro, estado, Math.max(pagina, 0), tamanoValido);
    }

    /** Cuántas solicitudes hay en cada estado, en el orden del enum (para el inicio y los filtros). */
    public Map<EstadoSolicitud, Long> totalesPorEstado() {
        return solicitudDao.totalesPorEstado();
    }

    public long total() {
        return solicitudDao.count();
    }
}
