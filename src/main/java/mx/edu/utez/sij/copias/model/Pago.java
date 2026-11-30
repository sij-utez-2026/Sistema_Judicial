package mx.edu.utez.sij.copias.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pago simulado de una solicitud de copias certificadas (tabla {@code pago_Cop}, RF 4.1).
 * No realiza cargos reales; genera un folio de comprobante CP-AAAA-XXXXXX.
 * Autor original: Sergio (Corona_Ethan), adaptado a {@code pago_Cop} y JDBC.
 */
public class Pago {

    public static final String CONFIRMADO = "CONFIRMADO";
    public static final String FALLIDO = "FALLIDO";

    private Long id;
    private Long solicitudId;
    private String folioPago;
    private BigDecimal monto;
    private Long registradoPor;
    private LocalDateTime fecha;
    private String estado = CONFIRMADO;

    public String getMontoTexto() {
        return Formatos.dinero(monto);
    }

    public String getFechaTexto() {
        return Formatos.fechaHora(fecha);
    }

    public boolean isConfirmado() {
        return CONFIRMADO.equals(estado);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    public String getFolioPago() {
        return folioPago;
    }

    public void setFolioPago(String folioPago) {
        this.folioPago = folioPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    /** {@code pago_Cop.id_usuario_pago}: trabajador que registró el cobro. */
    public Long getRegistradoPor() {
        return registradoPor;
    }

    public void setRegistradoPor(Long registradoPor) {
        this.registradoPor = registradoPor;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    /** {@code pago_Cop.estado_pago}: {@link #CONFIRMADO} o {@link #FALLIDO}. */
    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
