package mx.edu.utez.sij.copias.dao;

import mx.edu.utez.sij.copias.model.Pago;

import java.util.Optional;

/** Acceso a los pagos simulados (tabla {@code pago_Cop}). */
public interface PagoDao {

    /** Inserta el pago en {@code pago_Cop} y le asigna su {@code id_pago}. */
    Pago save(Pago pago);

    /** Pago {@code CONFIRMADO} de la solicitud, si lo tiene (una solicitud se paga una sola vez). */
    Optional<Pago> findConfirmadoBySolicitudId(Long solicitudId);

    boolean existsByFolioPago(String folioPago);
}
