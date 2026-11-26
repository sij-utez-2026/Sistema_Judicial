package mx.edu.utez.sij.oficialia.model;

import java.io.Serializable;

public class MesaDisponible implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idMesa;
    private String nombreMesa;
    private String claveJuzgado;
    private String claveMateria;
    private int cargaActiva;

    public MesaDisponible(int idMesa, String nombreMesa, String claveJuzgado, String claveMateria, int cargaActiva) {
        this.idMesa = idMesa;
        this.nombreMesa = nombreMesa;
        this.claveJuzgado = claveJuzgado;
        this.claveMateria = claveMateria;
        this.cargaActiva = cargaActiva;
    }

    public int getIdMesa() {
        return idMesa;
    }

    public String getNombreMesa() {
        return nombreMesa;
    }

    public String getClaveJuzgado() {
        return claveJuzgado;
    }

    public String getClaveMateria() {
        return claveMateria;
    }

    public int getCargaActiva() {
        return cargaActiva;
    }
}

