package mx.edu.utez.sij.copias.dao;

import mx.edu.utez.sij.copias.model.Tarifa;

import java.time.LocalDate;
import java.util.Optional;

/** Acceso a tarifas de copias certificadas (tabla {@code tarifa_Cop}). */
public interface TarifaDao {

    /** SQL: {@code INSERT INTO tarifa_Cop (monto, vigente_desde, id_usuario) VALUES (?, ?, ?)} */
    Tarifa save(Tarifa tarifa);

    /** SQL: {@code SELECT COUNT(*) FROM tarifa_Cop} */
    long count();

    /**
     * Tarifa vigente en la fecha indicada: la de {@code vigente_desde} más reciente menor o igual a {@code fecha}.
     * SQL: {@code SELECT id_tarifa, monto, vigente_desde, id_usuario FROM tarifa_Cop
     *       WHERE vigente_desde <= ? ORDER BY vigente_desde DESC, id_tarifa DESC LIMIT 1}
     */
    Optional<Tarifa> findVigente(LocalDate fecha);
}
