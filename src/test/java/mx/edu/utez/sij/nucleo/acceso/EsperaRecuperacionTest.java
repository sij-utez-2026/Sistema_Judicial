package mx.edu.utez.sij.nucleo.acceso;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Un correo de recuperación por cuenta cada minuto
class EsperaRecuperacionTest {

    /** Reloj que se puede adelantar a mano. */
    private static final class RelojPrueba extends Clock {
        private Instant ahora = Instant.parse("2026-12-01T10:00:00Z");

        void adelantar(Duration tiempo) {
            ahora = ahora.plus(tiempo);
        }

        @Override
        public Instant instant() {
            return ahora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return this;
        }
    }

    private final RelojPrueba reloj = new RelojPrueba();
    private final EsperaRecuperacion espera = new EsperaRecuperacion(reloj);

    @Test
    void laPrimeraSolicitudSePermite() {
        assertTrue(espera.permitir("ana@pj.mx"));
    }

    @Test
    void otraSolicitudAntesDeUnMinutoNoSeEnvia() {
        assertTrue(espera.permitir("ana@pj.mx"));
        reloj.adelantar(Duration.ofSeconds(59));
        assertFalse(espera.permitir("ana@pj.mx"));
    }

    @Test
    void despuesDeUnMinutoSePuedePedirOtra() {
        assertTrue(espera.permitir("ana@pj.mx"));
        reloj.adelantar(EsperaRecuperacion.ESPERA);
        assertTrue(espera.permitir("ana@pj.mx"));
    }

    @Test
    void noImportanMayusculasNiEspacios() {
        assertTrue(espera.permitir("Ana@PJ.mx"));
        assertFalse(espera.permitir("  ana@pj.mx "));
    }

    @Test
    void cadaCorreoLlevaSuPropiaEspera() {
        assertTrue(espera.permitir("ana@pj.mx"));
        assertTrue(espera.permitir("luis@pj.mx"));
    }

    @Test
    void correoVacioNoSePermite() {
        assertFalse(espera.permitir(null));
        assertFalse(espera.permitir("  "));
    }
}
