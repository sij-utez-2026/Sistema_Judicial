package mx.edu.utez.sij.copias.model;

import mx.edu.utez.sij.copias.temporal.ExpedienteApi.TipoExpediente;

import java.util.Locale;

/**
 * Traductor entre el enum de negocio {@link EstadoSolicitud} y la columna
 * {@code solicitud_copia_Cop.estado_solicitud} en MySQL.
 *
 * En la base, tanto una solicitud pública lista para pago como una privada aprobada
 * se guardan como {@code APROBADA}; se distinguen con {@code expediente_Ofc.clasificacion}
 * ({@code PUBLICO} → {@link EstadoSolicitud#LISTO_PARA_PAGO},
 * {@code PRIVADO} → {@link EstadoSolicitud#APROBADO}).
 * El valor {@code REGISTRADA} no se escribe al crear solicitudes.
 */
public final class TraductorEstadoSolicitud {

    public static final String BD_REGISTRADA = "REGISTRADA";
    public static final String BD_EN_REVISION = "EN_REVISION";
    public static final String BD_APROBADA = "APROBADA";
    public static final String BD_RECHAZADA = "RECHAZADA";
    public static final String BD_PAGADA = "PAGADA";
    public static final String BD_LISTA_PARA_RECOGER = "LISTA_PARA_RECOGER";
    public static final String BD_ENTREGADA = "ENTREGADA";

    private TraductorEstadoSolicitud() {
    }

    /** Convierte un estado Java al valor del ENUM {@code solicitud_copia_Cop.estado_solicitud}. */
    public static String aBaseDatos(EstadoSolicitud estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la solicitud no puede ser nulo");
        }
        return switch (estado) {
            case EN_ESPERA_VALIDACION -> BD_EN_REVISION;
            case APROBADO, LISTO_PARA_PAGO -> BD_APROBADA;
            case CANCELADO -> BD_RECHAZADA;
            case PAGADO_EN_PREPARACION -> BD_PAGADA;
            case LISTO_PARA_RECOGER -> BD_LISTA_PARA_RECOGER;
            case ENTREGADO -> BD_ENTREGADA;
        };
    }

    /** Convierte el valor de BD y la clasificación del expediente al enum Java {@link EstadoSolicitud}. */
    public static EstadoSolicitud desdeBaseDatos(String estadoBd, TipoExpediente clasificacion) {
        if (estadoBd == null || estadoBd.isBlank()) {
            throw new IllegalArgumentException("El estado de la base de datos no puede estar vacío");
        }
        String valor = estadoBd.trim().toUpperCase(Locale.ROOT);
        return switch (valor) {
            case BD_EN_REVISION -> EstadoSolicitud.EN_ESPERA_VALIDACION;
            case BD_APROBADA -> {
                if (clasificacion == null) {
                    throw new IllegalArgumentException("Se requiere la clasificación del expediente para traducir APROBADA");
                }
                yield clasificacion == TipoExpediente.PRIVADO
                        ? EstadoSolicitud.APROBADO
                        : EstadoSolicitud.LISTO_PARA_PAGO;
            }
            case BD_RECHAZADA -> EstadoSolicitud.CANCELADO;
            case BD_PAGADA -> EstadoSolicitud.PAGADO_EN_PREPARACION;
            case BD_LISTA_PARA_RECOGER -> EstadoSolicitud.LISTO_PARA_RECOGER;
            case BD_ENTREGADA -> EstadoSolicitud.ENTREGADO;
            case BD_REGISTRADA -> {
                if (clasificacion == null) {
                    throw new IllegalArgumentException("Se requiere la clasificación del expediente para traducir REGISTRADA");
                }
                yield clasificacion == TipoExpediente.PRIVADO
                        ? EstadoSolicitud.EN_ESPERA_VALIDACION
                        : EstadoSolicitud.LISTO_PARA_PAGO;
            }
            default -> throw new IllegalArgumentException("Estado de solicitud desconocido en BD: " + estadoBd);
        };
    }

    /** Sobrecarga conveniente para leer {@code expediente_Ofc.clasificacion} directamente como texto. */
    public static EstadoSolicitud desdeBaseDatos(String estadoBd, String clasificacionBd) {
        return desdeBaseDatos(estadoBd, clasificacionDesdeBaseDatos(clasificacionBd));
    }

    /** Convierte {@code expediente_Ofc.clasificacion} ({@code PUBLICO} / {@code PRIVADO}) a {@link TipoExpediente}. */
    public static TipoExpediente clasificacionDesdeBaseDatos(String clasificacionBd) {
        if (clasificacionBd == null || clasificacionBd.isBlank()) {
            return null;
        }
        String valor = clasificacionBd.trim().toUpperCase(Locale.ROOT);
        return switch (valor) {
            case "PUBLICO" -> TipoExpediente.PUBLICO;
            case "PRIVADO" -> TipoExpediente.PRIVADO;
            default -> throw new IllegalArgumentException("Clasificación de expediente desconocida en BD: " + clasificacionBd);
        };
    }

    /**
     * Clasificación de expediente necesaria para distinguir el estado en consultas SQL.
     * Solo {@link EstadoSolicitud#APROBADO} ({@code PRIVADO}) y {@link EstadoSolicitud#LISTO_PARA_PAGO}
     * ({@code PUBLICO}) comparten el valor {@code APROBADA} en BD; para los demás devuelve {@code null}.
     */
    public static TipoExpediente clasificacionRequerida(EstadoSolicitud estado) {
        if (estado == EstadoSolicitud.APROBADO) {
            return TipoExpediente.PRIVADO;
        }
        if (estado == EstadoSolicitud.LISTO_PARA_PAGO) {
            return TipoExpediente.PUBLICO;
        }
        return null;
    }
}
