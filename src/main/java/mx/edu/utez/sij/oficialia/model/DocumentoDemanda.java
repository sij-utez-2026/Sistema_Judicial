package mx.edu.utez.sij.oficialia.model;

import java.io.Serializable;

public class DocumentoDemanda implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String folio;
    private String nombreMostrar;
    private int tamanoBytes;
    private byte[] contenido;

    public DocumentoDemanda() {
    }

    public DocumentoDemanda(long id, String folio, String nombreMostrar, int tamanoBytes) {
        this.id = id;
        this.folio = folio;
        this.nombreMostrar = nombreMostrar;
        this.tamanoBytes = tamanoBytes;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getNombreMostrar() {
        return nombreMostrar;
    }

    public void setNombreMostrar(String nombreMostrar) {
        this.nombreMostrar = nombreMostrar;
    }

    public int getTamanoBytes() {
        return tamanoBytes;
    }

    public void setTamanoBytes(int tamanoBytes) {
        this.tamanoBytes = tamanoBytes;
    }

    public byte[] getContenido() {
        return contenido;
    }

    public void setContenido(byte[] contenido) {
        this.contenido = contenido;
    }
}

