package mx.edu.utez.sij.nucleo.acceso;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Límite de solicitudes de recuperación de contraseña (INTEGRADORES): un correo de recuperación por cuenta
 * cada {@link #ESPERA}. Evita que alguien llene la bandeja de otra persona pidiendo enlaces una y otra vez.
 *
 * Se guarda en memoria (igual que TokenRecuperacion): si se reinicia Tomcat, se reinicia el conteo.
 * RecuperarServlet muestra el mismo aviso aunque no se envíe nada, para no revelar qué cuentas existen.
 */
final class EsperaRecuperacion {

    static final Duration ESPERA = Duration.ofMinutes(1);

    private final Clock reloj;

    // correo en minúsculas -> cuándo se envió el último enlace
    private final Map<String, Instant> ultimos = new ConcurrentHashMap<>();

    EsperaRecuperacion() {
        this(Clock.systemUTC());
    }

    EsperaRecuperacion(Clock reloj) {
        this.reloj = reloj;
    }

    /**
     * true si ya se puede mandar otro enlace a este correo, y lo anota como enviado ahora.
     * false si el último se mandó hace menos de {@link #ESPERA}.
     */
    boolean permitir(String correo) {
        if (correo == null || correo.isBlank()) {
            return false;
        }
        Instant ahora = reloj.instant();
        ultimos.values().removeIf(enviado -> !ahora.isBefore(enviado.plus(ESPERA)));
        return ultimos.putIfAbsent(correo.trim().toLowerCase(Locale.ROOT), ahora) == null;
    }
}
