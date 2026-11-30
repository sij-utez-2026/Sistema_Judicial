package mx.edu.utez.sij.oficialia.model;

import java.io.Serializable;

public class Persona implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String tipoPersona; // "FISICA" o "MORAL"
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String rfc;
    private String curp;

    public Persona() {
        this.tipoPersona = "FISICA";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTipoPersona() {
        return tipoPersona != null ? tipoPersona : "FISICA";
    }

    public void setTipoPersona(String tipoPersona) {
        this.tipoPersona = tipoPersona;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public String getRfc() {
        return rfc;
    }

    public void setRfc(String rfc) {
        this.rfc = rfc;
    }

    public String getCurp() {
        return curp;
    }

    public void setCurp(String curp) {
        this.curp = curp;
    }

    public boolean tieneNombre() {
        return nombre != null && !nombre.isBlank();
    }

    public boolean tieneRfcOCurp() {
        return (rfc != null && !rfc.isBlank()) || (curp != null && !curp.isBlank());
    }

    public boolean tieneAlgunDato() {
        return tieneNombre() || tieneRfcOCurp();
    }

    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder();
        if (nombre != null && !nombre.isBlank()) sb.append(nombre.trim());
        if (apellidoPaterno != null && !apellidoPaterno.isBlank()) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(apellidoPaterno.trim());
        }
        if (apellidoMaterno != null && !apellidoMaterno.isBlank()) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(apellidoMaterno.trim());
        }
        return sb.toString();
    }

    public String getRfcOCurpTexto() {
        if (curp != null && !curp.isBlank() && rfc != null && !rfc.isBlank()) {
            return rfc + " / " + curp;
        }
        if (curp != null && !curp.isBlank()) {
            return curp;
        }
        if (rfc != null && !rfc.isBlank()) {
            return rfc;
        }
        return "";
    }
}

