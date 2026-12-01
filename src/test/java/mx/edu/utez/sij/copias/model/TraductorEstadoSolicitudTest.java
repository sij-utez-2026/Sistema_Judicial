package mx.edu.utez.sij.copias.model;

import mx.edu.utez.sij.copias.temporal.ExpedienteApi.TipoExpediente;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Pruebas unitarias en ambos sentidos de {@link TraductorEstadoSolicitud}. */
class TraductorEstadoSolicitudTest {

    @Test
    void traduceTodosLosEstadosJavaHaciaBaseDeDatosSinUsarRegistrada() {
        assertEquals("EN_REVISION", TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.EN_ESPERA_VALIDACION));
        assertEquals("APROBADA", TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.APROBADO));
        assertEquals("APROBADA", TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.LISTO_PARA_PAGO));
        assertEquals("RECHAZADA", TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.CANCELADO));
        assertEquals("PAGADA", TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.PAGADO_EN_PREPARACION));
        assertEquals("LISTA_PARA_RECOGER", TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.LISTO_PARA_RECOGER));
        assertEquals("ENTREGADA", TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.ENTREGADO));

        for (EstadoSolicitud estado : EstadoSolicitud.values()) {
            assertNotEquals(TraductorEstadoSolicitud.BD_REGISTRADA, TraductorEstadoSolicitud.aBaseDatos(estado));
        }
        assertThrows(IllegalArgumentException.class, () -> TraductorEstadoSolicitud.aBaseDatos(null));
    }

    @Test
    void traduceDesdeBaseDeDatosDistinguendoPublicaYPrivadaEnAprobada() {
        assertEquals(EstadoSolicitud.EN_ESPERA_VALIDACION,
                TraductorEstadoSolicitud.desdeBaseDatos("EN_REVISION", TipoExpediente.PRIVADO));
        assertEquals(EstadoSolicitud.APROBADO,
                TraductorEstadoSolicitud.desdeBaseDatos("APROBADA", TipoExpediente.PRIVADO));
        assertEquals(EstadoSolicitud.LISTO_PARA_PAGO,
                TraductorEstadoSolicitud.desdeBaseDatos("APROBADA", TipoExpediente.PUBLICO));
        assertEquals(EstadoSolicitud.CANCELADO,
                TraductorEstadoSolicitud.desdeBaseDatos("RECHAZADA", TipoExpediente.PRIVADO));
        assertEquals(EstadoSolicitud.PAGADO_EN_PREPARACION,
                TraductorEstadoSolicitud.desdeBaseDatos("PAGADA", TipoExpediente.PUBLICO));
        assertEquals(EstadoSolicitud.PAGADO_EN_PREPARACION,
                TraductorEstadoSolicitud.desdeBaseDatos("PAGADA", TipoExpediente.PRIVADO));
        assertEquals(EstadoSolicitud.LISTO_PARA_RECOGER,
                TraductorEstadoSolicitud.desdeBaseDatos("LISTA_PARA_RECOGER", TipoExpediente.PUBLICO));
        assertEquals(EstadoSolicitud.ENTREGADO,
                TraductorEstadoSolicitud.desdeBaseDatos("ENTREGADA", TipoExpediente.PRIVADO));

        // Sobrecarga que recibe la columna clasificacion de expediente_Ofc como texto
        assertEquals(EstadoSolicitud.APROBADO, TraductorEstadoSolicitud.desdeBaseDatos("APROBADA", "PRIVADO"));
        assertEquals(EstadoSolicitud.LISTO_PARA_PAGO, TraductorEstadoSolicitud.desdeBaseDatos("APROBADA", "PUBLICO"));

        // Lectura defensiva si existiera una fila heredada en REGISTRADA
        assertEquals(EstadoSolicitud.EN_ESPERA_VALIDACION,
                TraductorEstadoSolicitud.desdeBaseDatos("REGISTRADA", TipoExpediente.PRIVADO));
        assertEquals(EstadoSolicitud.LISTO_PARA_PAGO,
                TraductorEstadoSolicitud.desdeBaseDatos("REGISTRADA", TipoExpediente.PUBLICO));
    }

    @Test
    void idaYVueltaConservaElEstadoSegunLaClasificacion() {
        assertEquals(EstadoSolicitud.EN_ESPERA_VALIDACION, TraductorEstadoSolicitud.desdeBaseDatos(
                TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.EN_ESPERA_VALIDACION), TipoExpediente.PRIVADO));
        assertEquals(EstadoSolicitud.APROBADO, TraductorEstadoSolicitud.desdeBaseDatos(
                TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.APROBADO), TipoExpediente.PRIVADO));
        assertEquals(EstadoSolicitud.LISTO_PARA_PAGO, TraductorEstadoSolicitud.desdeBaseDatos(
                TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.LISTO_PARA_PAGO), TipoExpediente.PUBLICO));
        assertEquals(EstadoSolicitud.CANCELADO, TraductorEstadoSolicitud.desdeBaseDatos(
                TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.CANCELADO), TipoExpediente.PRIVADO));
        assertEquals(EstadoSolicitud.PAGADO_EN_PREPARACION, TraductorEstadoSolicitud.desdeBaseDatos(
                TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.PAGADO_EN_PREPARACION), TipoExpediente.PUBLICO));
        assertEquals(EstadoSolicitud.LISTO_PARA_RECOGER, TraductorEstadoSolicitud.desdeBaseDatos(
                TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.LISTO_PARA_RECOGER), TipoExpediente.PRIVADO));
        assertEquals(EstadoSolicitud.ENTREGADO, TraductorEstadoSolicitud.desdeBaseDatos(
                TraductorEstadoSolicitud.aBaseDatos(EstadoSolicitud.ENTREGADO), TipoExpediente.PUBLICO));
    }

    @Test
    void clasificacionRequeridaSoloAplicaAAprobadoYListoParaPago() {
        assertEquals(TipoExpediente.PRIVADO, TraductorEstadoSolicitud.clasificacionRequerida(EstadoSolicitud.APROBADO));
        assertEquals(TipoExpediente.PUBLICO, TraductorEstadoSolicitud.clasificacionRequerida(EstadoSolicitud.LISTO_PARA_PAGO));
        assertNull(TraductorEstadoSolicitud.clasificacionRequerida(EstadoSolicitud.EN_ESPERA_VALIDACION));
        assertNull(TraductorEstadoSolicitud.clasificacionRequerida(EstadoSolicitud.CANCELADO));
        assertNull(TraductorEstadoSolicitud.clasificacionRequerida(EstadoSolicitud.PAGADO_EN_PREPARACION));
        assertNull(TraductorEstadoSolicitud.clasificacionRequerida(EstadoSolicitud.LISTO_PARA_RECOGER));
        assertNull(TraductorEstadoSolicitud.clasificacionRequerida(EstadoSolicitud.ENTREGADO));
    }

    @Test
    void rechazaValoresInvalidosOFaltaDeClasificacionEnAprobada() {
        assertThrows(IllegalArgumentException.class,
                () -> TraductorEstadoSolicitud.desdeBaseDatos("APROBADA", (TipoExpediente) null));
        assertThrows(IllegalArgumentException.class,
                () -> TraductorEstadoSolicitud.desdeBaseDatos("OTRO_ESTADO", TipoExpediente.PUBLICO));
        assertThrows(IllegalArgumentException.class,
                () -> TraductorEstadoSolicitud.desdeBaseDatos(" ", TipoExpediente.PUBLICO));
        assertThrows(IllegalArgumentException.class,
                () -> TraductorEstadoSolicitud.clasificacionDesdeBaseDatos("RESERVADO"));
    }
}
