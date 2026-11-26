package mx.edu.utez.sij.oficialia.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Demanda implements Serializable {
    private static final long serialVersionUID = 1L;

    private long idDemanda;
    private int anio;
    private int consecutivo;
    private String folio;
    private String claveMateria;
    private String materia;
    private String tipo; // "PUBLICA" o "PRIVADA"
    private String claveOficialia;
    private String oficialia;
    private String claveJuzgado;
    private String juzgado;
    private String fechaTexto;
    private String estado; // "PENDIENTE", "PROCEDENTE", "IMPROCEDENTE"
    private String motivoNoProcedencia;
    private String descripcion;

    private Persona demandante;
    private Persona demandado;

    private String numExpediente;
    private String estadoExpediente;
    private String nombreMesa;

    private List<DocumentoDemanda> documentos = new ArrayList<>();

    public long getIdDemanda() {
        return idDemanda;
    }

    public void setIdDemanda(long idDemanda) {
        this.idDemanda = idDemanda;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public int getConsecutivo() {
        return consecutivo;
    }

    public void setConsecutivo(int consecutivo) {
        this.consecutivo = consecutivo;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getClaveMateria() {
        return claveMateria;
    }

    public void setClaveMateria(String claveMateria) {
        this.claveMateria = claveMateria;
    }

    public String getMateria() {
        return materia;
    }

    public void setMateria(String materia) {
        this.materia = materia;
    }

    public String getTipo() {
        return tipo != null ? tipo : "PUBLICA";
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getTipoTexto() {
        return ("PRIVADA".equalsIgnoreCase(getTipo()) || "PRIVADO".equalsIgnoreCase(getTipo()))
                ? "Privada" : "Pública";
    }

    public String getClaveOficialia() {
        return claveOficialia;
    }

    public void setClaveOficialia(String claveOficialia) {
        this.claveOficialia = claveOficialia;
    }

    public String getOficialia() {
        return oficialia;
    }

    public void setOficialia(String oficialia) {
        this.oficialia = oficialia;
    }

    public String getClaveJuzgado() {
        return claveJuzgado;
    }

    public void setClaveJuzgado(String claveJuzgado) {
        this.claveJuzgado = claveJuzgado;
    }

    public String getJuzgado() {
        return juzgado;
    }

    public void setJuzgado(String juzgado) {
        this.juzgado = juzgado;
    }

    public String getFechaTexto() {
        return fechaTexto;
    }

    public void setFechaTexto(String fechaTexto) {
        this.fechaTexto = fechaTexto;
    }

    public String getEstado() {
        return estado != null ? estado : "PENDIENTE";
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getEstadoTexto() {
        if ("PROCEDENTE".equalsIgnoreCase(estado)) return "Procedente";
        if ("IMPROCEDENTE".equalsIgnoreCase(estado)) return "Improcedente";
        return "Pendiente";
    }

    public boolean isPendiente() {
        return "PENDIENTE".equalsIgnoreCase(getEstado());
    }

    public boolean isProcedente() {
        return "PROCEDENTE".equalsIgnoreCase(getEstado());
    }

    public boolean isImprocedente() {
        return "IMPROCEDENTE".equalsIgnoreCase(getEstado());
    }

    public String getMotivoNoProcedencia() {
        return motivoNoProcedencia;
    }

    public void setMotivoNoProcedencia(String motivoNoProcedencia) {
        this.motivoNoProcedencia = motivoNoProcedencia;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Persona getDemandante() {
        return demandante;
    }

    public void setDemandante(Persona demandante) {
        this.demandante = demandante;
    }

    public Persona getDemandado() {
        return demandado;
    }

    public void setDemandado(Persona demandado) {
        this.demandado = demandado;
    }

    public String getDemandanteTexto() {
        if (demandante == null) return "Sin especificar";
        String nom = demandante.getNombreCompleto();
        if (!nom.isBlank()) return nom;
        String id = demandante.getRfcOCurpTexto();
        return id.isBlank() ? "Sin especificar" : id;
    }

    public String getDemandadoTexto() {
        if (demandado == null) return "Sin especificar";
        String nom = demandado.getNombreCompleto();
        if (!nom.isBlank()) return nom;
        String id = demandado.getRfcOCurpTexto();
        return id.isBlank() ? "Sin especificar" : id;
    }

    public String getNumExpediente() {
        return numExpediente;
    }

    public void setNumExpediente(String numExpediente) {
        this.numExpediente = numExpediente;
    }

    public String getEstadoExpediente() {
        return estadoExpediente;
    }

    public void setEstadoExpediente(String estadoExpediente) {
        this.estadoExpediente = estadoExpediente;
    }

    public String getNombreMesa() {
        return nombreMesa;
    }

    public void setNombreMesa(String nombreMesa) {
        this.nombreMesa = nombreMesa;
    }

    public List<DocumentoDemanda> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<DocumentoDemanda> documentos) {
        this.documentos = documentos;
    }
}

