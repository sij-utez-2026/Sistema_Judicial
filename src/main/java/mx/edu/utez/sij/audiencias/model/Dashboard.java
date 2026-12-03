package mx.edu.utez.sij.audiencias.model;

import java.util.ArrayList;
import java.util.List;

public class Dashboard {

    private long abogadosActivos;
    private long mesasActivas;
    private long audienciasRecibidas;
    private long audienciasPendientes;

    private List<AudienciaRecibida> ultimasAudiencias =
            new ArrayList<>();

    private List<Bitacora> actividadesRecientes =
            new ArrayList<>();

    public long getAbogadosActivos() {
        return abogadosActivos;
    }

    public void setAbogadosActivos(long abogadosActivos) {
        this.abogadosActivos = abogadosActivos;
    }

    public long getMesasActivas() {
        return mesasActivas;
    }

    public void setMesasActivas(long mesasActivas) {
        this.mesasActivas = mesasActivas;
    }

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

    public List<AudienciaRecibida> getUltimasAudiencias() {
        return ultimasAudiencias;
    }

    public void setUltimasAudiencias(
            List<AudienciaRecibida> ultimasAudiencias) {

        this.ultimasAudiencias = ultimasAudiencias;
    }

    public List<Bitacora> getActividadesRecientes() {
        return actividadesRecientes;
    }

    public void setActividadesRecientes(
            List<Bitacora> actividadesRecientes) {

        this.actividadesRecientes = actividadesRecientes;
    }
}