package mx.edu.utez.sij.audiencias.model;

import java.time.LocalDateTime;

public class HistorialAudiencia {

    private AudienciaRecibida audiencia;
    private String estadoExpediente;
    private LocalDateTime fechaHoraInicioReal;
    private LocalDateTime fechaHoraFinReal;
    private String motivoReprogramacion;
    private boolean puedeConsultarPdf;

    public HistorialAudiencia() {
    }

    public AudienciaRecibida getAudiencia() {
        return audiencia;
    }

    public void setAudiencia(AudienciaRecibida audiencia) {
        this.audiencia = audiencia;
    }

    public String getEstadoExpediente() {
        return estadoExpediente;
    }

    public void setEstadoExpediente(String estadoExpediente) {
        this.estadoExpediente = estadoExpediente;
    }

    public LocalDateTime getFechaHoraInicioReal() {
        return fechaHoraInicioReal;
    }

    public void setFechaHoraInicioReal(LocalDateTime fechaHoraInicioReal) {
        this.fechaHoraInicioReal = fechaHoraInicioReal;
    }

    public LocalDateTime getFechaHoraFinReal() {
        return fechaHoraFinReal;
    }

    public void setFechaHoraFinReal(LocalDateTime fechaHoraFinReal) {
        this.fechaHoraFinReal = fechaHoraFinReal;
    }

    public String getMotivoReprogramacion() {
        return motivoReprogramacion;
    }

    public void setMotivoReprogramacion(String motivoReprogramacion) {
        this.motivoReprogramacion = motivoReprogramacion;
    }

    public boolean isPuedeConsultarPdf() {
        return puedeConsultarPdf;
    }

    public void setPuedeConsultarPdf(boolean puedeConsultarPdf) {
        this.puedeConsultarPdf = puedeConsultarPdf;
    }
}