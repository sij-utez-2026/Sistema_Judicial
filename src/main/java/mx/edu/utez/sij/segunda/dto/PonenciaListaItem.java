package mx.edu.utez.sij.segunda.dto;

import mx.edu.utez.sij.segunda.model.EstadoPonencia;
import mx.edu.utez.sij.segunda.model.Ponencia;
import mx.edu.utez.sij.segunda.model.Toca;

/** Proyección de ponencia y datos de la toca para la pantalla de listado. */
public final class PonenciaListaItem {

    private final Long id;
    private final Long tocaId;
    private final String folioToca;
    private final String numeroExpediente;
    private final String horarioTexto;
    private final EstadoPonencia estado;
    private final boolean tocaFinalizada;

    public PonenciaListaItem(Ponencia ponencia, Toca toca) {
        this.id = ponencia.getId();
        this.tocaId = ponencia.getTocaId();
        this.folioToca = toca.getFolioToca();
        this.numeroExpediente = toca.getNumeroExpediente();
        this.horarioTexto = ponencia.getHorarioTexto();
        this.estado = ponencia.getEstado();
        this.tocaFinalizada = toca.getEstado() != null && toca.getEstado().esFinal();
    }

    public Long getId() { return id; }
    public Long getTocaId() { return tocaId; }
    public String getFolioToca() { return folioToca; }
    public String getNumeroExpediente() { return numeroExpediente; }
    public String getHorarioTexto() { return horarioTexto; }
    public EstadoPonencia getEstado() { return estado; }

    /** Una resolución cierra la toca aunque la ponencia histórica siga registrada. */
    public String getEstadoEtiqueta() {
        if (tocaFinalizada) return "Toca finalizada";
        return estado == null ? "" : estado.getEtiqueta();
    }
}
