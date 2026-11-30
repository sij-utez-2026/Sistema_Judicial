package mx.edu.utez.sij.oficialia.model;

import java.io.Serializable;

public class SalaDisponible implements Serializable {
    private static final long serialVersionUID = 1L;

    private long idSala;
    private String nombre;
    private String direccion;
    private String claveDistrito;
    private String distrito;

    public SalaDisponible(long idSala, String nombre, String direccion, String claveDistrito, String distrito) {
        this.idSala = idSala;
        this.nombre = nombre;
        this.direccion = direccion;
        this.claveDistrito = claveDistrito;
        this.distrito = distrito;
    }

    public long getIdSala() {
        return idSala;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getClaveDistrito() {
        return claveDistrito;
    }

    public String getDistrito() {
        return distrito;
    }
}

