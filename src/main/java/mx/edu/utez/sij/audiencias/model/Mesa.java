package mx.edu.utez.sij.audiencias.model;

public class Mesa {

    private int idMesa;
    private String nombreMesa;
    private int claveJuzgado;
    private int claveMateria;
    private int idAbogadoAsignado;
    private int idDistrito;
    private String estado;

    private String nombreJuzgado;
    private String nombreMateria;
    private String nombreDistrito;
    private String nombreAbogado;

    public Mesa() {
    }

    public int getIdMesa() {
        return idMesa;
    }

    public void setIdMesa(int idMesa) {
        this.idMesa = idMesa;
    }

    public String getNombreMesa() {
        return nombreMesa;
    }

    public void setNombreMesa(String nombreMesa) {
        this.nombreMesa = nombreMesa;
    }

    public int getClaveJuzgado() {
        return claveJuzgado;
    }

    public void setClaveJuzgado(int claveJuzgado) {
        this.claveJuzgado = claveJuzgado;
    }

    public int getClaveMateria() {
        return claveMateria;
    }

    public void setClaveMateria(int claveMateria) {
        this.claveMateria = claveMateria;
    }

    public int getIdAbogadoAsignado() {
        return idAbogadoAsignado;
    }

    public void setIdAbogadoAsignado(int idAbogadoAsignado) {
        this.idAbogadoAsignado = idAbogadoAsignado;
    }

    public int getIdDistrito() {
        return idDistrito;
    }

    public void setIdDistrito(int idDistrito) {
        this.idDistrito = idDistrito;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNombreJuzgado() {
        return nombreJuzgado;
    }

    public void setNombreJuzgado(String nombreJuzgado) {
        this.nombreJuzgado = nombreJuzgado;
    }

    public String getNombreMateria() {
        return nombreMateria;
    }

    public void setNombreMateria(String nombreMateria) {
        this.nombreMateria = nombreMateria;
    }

    public String getNombreDistrito() {
        return nombreDistrito;
    }

    public void setNombreDistrito(String nombreDistrito) {
        this.nombreDistrito = nombreDistrito;
    }

    public String getNombreAbogado() {
        return nombreAbogado;
    }

    public void setNombreAbogado(String nombreAbogado) {
        this.nombreAbogado = nombreAbogado;
    }
}