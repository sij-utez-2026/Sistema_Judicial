package mx.edu.utez.sij.copias.model;

import java.time.LocalDateTime;

/**
 * Dictamen de revisión de una solicitud privada (tabla {@code revision_solicitud_Cop}).
 * Las solicitudes públicas no generan fila en esta tabla.
 */
public class RevisionSolicitud {

    public static final String RESULTADO_APROBADA = "APROBADA";
    public static final String RESULTADO_RECHAZADA = "RECHAZADA";

    private Long id;
    private Long solicitudId;
    private Long revisorId;
    private String revisorNombre;
    private LocalDateTime fechaRevision;
    private String resultado;
    private String motivoRechazo;

    public String getFechaRevisionTexto() {
        return Formatos.fechaHora(fechaRevision);
    }

    public String getResultadoTexto() {
        if (RESULTADO_APROBADA.equals(resultado)) {
            return "Aprobada";
        }
        if (RESULTADO_RECHAZADA.equals(resultado)) {
            return "Rechazada";
        }
        return "";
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

    public Long getRevisorId() {
        return revisorId;
    }

    public void setRevisorId(Long revisorId) {
        this.revisorId = revisorId;
    }

    public String getRevisorNombre() {
        return revisorNombre;
    }

    public void setRevisorNombre(String revisorNombre) {
        this.revisorNombre = revisorNombre;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public void setMotivoRechazo(String motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
    }
}
