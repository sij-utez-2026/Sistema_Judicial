package mx.edu.utez.sij.copias;

import mx.edu.utez.sij.copias.dao.ExpedienteApiJdbc;
import mx.edu.utez.sij.copias.dao.PagoDao;
import mx.edu.utez.sij.copias.dao.PagoDaoJdbc;
import mx.edu.utez.sij.copias.dao.RevisionSolicitudDao;
import mx.edu.utez.sij.copias.dao.RevisionSolicitudDaoJdbc;
import mx.edu.utez.sij.copias.dao.SolicitudCopiaDao;
import mx.edu.utez.sij.copias.dao.SolicitudCopiaDaoJdbc;
import mx.edu.utez.sij.copias.dao.TarifaDao;
import mx.edu.utez.sij.copias.dao.TarifaDaoJdbc;
import mx.edu.utez.sij.copias.service.CorreoCopiasService;
import mx.edu.utez.sij.copias.service.EntregaService;
import mx.edu.utez.sij.copias.service.FolioService;
import mx.edu.utez.sij.copias.service.PagoService;
import mx.edu.utez.sij.copias.service.SolicitudCopiaService;
import mx.edu.utez.sij.copias.service.TarifaService;
import mx.edu.utez.sij.copias.service.ValidacionService;
import mx.edu.utez.sij.copias.sesion.SesionCopias;
import mx.edu.utez.sij.copias.temporal.AccesoTemporal;
import mx.edu.utez.sij.copias.service.CorreoNucleo;
import mx.edu.utez.sij.copias.temporal.ExpedienteApi;
import mx.edu.utez.sij.copias.temporal.UsuarioServiceTemporal;

/**
 * Cableado del módulo de Copias Certificadas (EQUIPO 5). Hay UNA sola instancia de cada DAO y service.
 *
 * Conectado a la base de datos MySQL real ({@code sistema_judicial}) mediante {@code ConexionBD} del núcleo:
 * - {@link SolicitudCopiaDaoJdbc} ({@code solicitud_copia_Cop})
 * - {@link RevisionSolicitudDaoJdbc} ({@code revision_solicitud_Cop})
 * - {@link TarifaDaoJdbc} ({@code tarifa_Cop})
 * - {@link PagoDaoJdbc} ({@code pago_Cop}, pago simulado de Sergio)
 * - {@link ExpedienteApiJdbc} (lectura de {@code expediente_Ofc}, {@code demanda_Ofc}, {@code persona_Ofc},
 *   {@code oficialia_Ofc}, {@code juzgado_Ofc} y {@code materia_Ofc})
 *
 * Las pruebas unitarias arman los services con los {@code *DaoMemoria} y {@code ExpedienteApiTemporal} sin
 * conectarse a la base compartida.
 */
public final class Copias {

    // DAOs JDBC (MySQL real vía ConexionBD)
    private static final SolicitudCopiaDao SOLICITUD_DAO = new SolicitudCopiaDaoJdbc();
    private static final RevisionSolicitudDao REVISION_DAO = new RevisionSolicitudDaoJdbc();
    private static final TarifaDao TARIFA_DAO = new TarifaDaoJdbc();
    private static final PagoDao PAGO_DAO = new PagoDaoJdbc();
    private static final ExpedienteApi EXPEDIENTE_API = new ExpedienteApiJdbc();

    // Correo del núcleo (correo.properties; apagado = se escribe en la consola de Tomcat)
    private static final CorreoNucleo CORREO = new CorreoNucleo();

    // Sesión real del núcleo ("usuarioSesion"); el modo de prueba solo actúa si no hay sesión real
    private static final UsuarioServiceTemporal USUARIOS_PRUEBA = new UsuarioServiceTemporal();
    private static final SesionCopias SESION = new SesionCopias(USUARIOS_PRUEBA);
    private static final AccesoTemporal ACCESO = new AccesoTemporal(SESION);

    // Services
    private static final TarifaService TARIFAS = new TarifaService(TARIFA_DAO);
    private static final FolioService FOLIOS = new FolioService(SOLICITUD_DAO);
    private static final CorreoCopiasService CORREOS = new CorreoCopiasService(CORREO);
    private static final SolicitudCopiaService SOLICITUDES = new SolicitudCopiaService(
            SOLICITUD_DAO, EXPEDIENTE_API, TARIFAS, FOLIOS);
    private static final ValidacionService VALIDACION = new ValidacionService(
            SOLICITUD_DAO, REVISION_DAO, SOLICITUDES, EXPEDIENTE_API);
    private static final PagoService PAGOS = new PagoService(PAGO_DAO, SOLICITUD_DAO, SOLICITUDES, CORREOS);
    private static final EntregaService ENTREGAS = new EntregaService(
            SOLICITUD_DAO, SOLICITUDES, CORREOS);

    private Copias() {
    }

    public static SesionCopias sesion() {
        return SESION;
    }

    public static AccesoTemporal acceso() {
        return ACCESO;
    }

    public static TarifaService tarifaService() {
        return TARIFAS;
    }

    public static CorreoCopiasService correoService() {
        return CORREOS;
    }

    public static SolicitudCopiaService solicitudService() {
        return SOLICITUDES;
    }

    public static ValidacionService validacionService() {
        return VALIDACION;
    }

    public static PagoService pagoService() {
        return PAGOS;
    }

    public static EntregaService entregaService() {
        return ENTREGAS;
    }
}
