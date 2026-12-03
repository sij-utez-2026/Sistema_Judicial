package mx.edu.utez.sij.audiencias.model;

import java.util.ArrayList;
import java.util.List;

public class DashboardAbogado {

    private long audienciasRecibidas;
    private long audienciasPendientes;
    private long audienciasProgramadas;
    private long audienciasCelebradas;

    private List<AudienciaRecibida> proximasAudiencias =
            new ArrayList<>();

    public long getAudienciasRecibidas() {
        return audienciasRecibidas;
    }

    public void setAudienciasRecibidas(long audienciasRecibidas) {
        this.audienciasRecibidas = audienciasRecibidas;
    }

    public long getAudienciasPendientes() {
        return audienciasPendientes;
    }

    public void setAudienciasPendientes(long audienciasPendientes) {
        this.audienciasPendientes = audienciasPendientes;
    }

    public long getAudienciasProgramadas() {
        return audienciasProgramadas;
    }

    public void setAudienciasProgramadas(long audienciasProgramadas) {
        this.audienciasProgramadas = audienciasProgramadas;
    }

    public long getAudienciasCelebradas() {
        return audienciasCelebradas;
    }

    public void setAudienciasCelebradas(long audienciasCelebradas) {
        this.audienciasCelebradas = audienciasCelebradas;
    }

    public List<AudienciaRecibida> getProximasAudiencias() {
        return proximasAudiencias;
    }

    public void setProximasAudiencias(
            List<AudienciaRecibida> proximasAudiencias) {

        this.proximasAudiencias = proximasAudiencias;
    }
}