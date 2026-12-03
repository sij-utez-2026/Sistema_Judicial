package mx.edu.utez.sij.audiencias.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DesarrolloAudiencia {

    private AudienciaRecibida audiencia;
    private LocalDateTime fechaHoraInicioReal;
    private LocalDateTime fechaHoraFinReal;
    private String declaracionDemandante;
    private String declaracionDemandado;
    private String declaracionRepresentantes;
    private String actaAudiencia;
    private String motivoReprogramacion;

    private List<ParticipanteAudiencia> participantes =
            new ArrayList<>();

    public DesarrolloAudiencia() {
    }

    public AudienciaRecibida getAudiencia() {
        return audiencia;
    }

    public void setAudiencia(AudienciaRecibida audiencia) {
        this.audiencia = audiencia;
    }

    public LocalDateTime getFechaHoraInicioReal() {
        return fechaHoraInicioReal;
    }

    public void setFechaHoraInicioReal(
            LocalDateTime fechaHoraInicioReal) {
        this.fechaHoraInicioReal = fechaHoraInicioReal;
    }

    public LocalDateTime getFechaHoraFinReal() {
        return fechaHoraFinReal;
    }

    public void setFechaHoraFinReal(
            LocalDateTime fechaHoraFinReal) {
        this.fechaHoraFinReal = fechaHoraFinReal;
    }

    public String getDeclaracionDemandante() {
        return declaracionDemandante;
    }

    public void setDeclaracionDemandante(
            String declaracionDemandante) {
        this.declaracionDemandante = declaracionDemandante;
    }

    public String getDeclaracionDemandado() {
        return declaracionDemandado;
    }

    public void setDeclaracionDemandado(
            String declaracionDemandado) {
        this.declaracionDemandado = declaracionDemandado;
    }

    public String getDeclaracionRepresentantes() {
        return declaracionRepresentantes;
    }

    public void setDeclaracionRepresentantes(
            String declaracionRepresentantes) {
        this.declaracionRepresentantes =
                declaracionRepresentantes;
    }

    public String getActaAudiencia() {
        return actaAudiencia;
    }

    public void setActaAudiencia(String actaAudiencia) {
        this.actaAudiencia = actaAudiencia;
    }

    public String getMotivoReprogramacion() {
        return motivoReprogramacion;
    }

    public void setMotivoReprogramacion(
            String motivoReprogramacion) {
        this.motivoReprogramacion = motivoReprogramacion;
    }

    public List<ParticipanteAudiencia> getParticipantes() {
        return participantes;
    }

    public void setParticipantes(
            List<ParticipanteAudiencia> participantes) {
        this.participantes = participantes;
    }
}