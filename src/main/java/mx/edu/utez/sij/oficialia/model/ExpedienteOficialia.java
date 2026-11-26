package mx.edu.utez.sij.oficialia.model;

import java.io.Serializable;

public class ExpedienteOficialia implements Serializable {
    private static final long serialVersionUID = 1L;

    private String numExpediente;
    private String folio;
    private String fechaTexto;
    private String estado; // "ACTIVA" o "CONCLUIDA"
    private String clasificacion; // "PUBLICO" o "PRIVADO"
    private int idMesa;
    private String nombreMesa;
    private String claveMateria;
    private String materia;
    private String claveDistrito;
    private String juzgado;
    private String demandante;
    private String demandado;
    private String descripcion;

    private Long segundaInstanciaId;
    private String salaSegunda;
    private String estadoSegunda;
    private String fechaSegundaTexto;

    public String getNumExpediente() {
        return numExpediente;
    }

    public void setNumExpediente(String numExpediente) {
        this.numExpediente = numExpediente;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getFechaTexto() {
        return fechaTexto;
    }

    public void setFechaTexto(String fechaTexto) {
        this.fechaTexto = fechaTexto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isConcluido() {
        return "CONCLUIDA".equalsIgnoreCase(estado);
    }

    public String getEstadoTexto() {
        return isConcluido() ? "Concluida" : "Activa";
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        this.clasificacion = clasificacion;
    }

    public String getClasificacionTexto() {
        return "PRIVADO".equalsIgnoreCase(clasificacion) ? "Privada" : "Pública";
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

    public String getClaveDistrito() {
        return claveDistrito;
    }

    public void setClaveDistrito(String claveDistrito) {
        this.claveDistrito = claveDistrito;
    }

    public String getJuzgado() {
        return juzgado;
    }

    public void setJuzgado(String juzgado) {
        this.juzgado = juzgado;
    }

    public String getDemandante() {
        return demandante;
    }

    public void setDemandante(String demandante) {
        this.demandante = demandante;
    }

    public String getDemandado() {
        return demandado;
    }

    public void setDemandado(String demandado) {
        this.demandado = demandado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getSegundaInstanciaId() {
        return segundaInstanciaId;
    }

    public void setSegundaInstanciaId(Long segundaInstanciaId) {
        this.segundaInstanciaId = segundaInstanciaId;
    }

    public boolean isEnSegundaInstancia() {
        return segundaInstanciaId != null;
    }

    public String getSalaSegunda() {
        return salaSegunda;
    }

    public void setSalaSegunda(String salaSegunda) {
        this.salaSegunda = salaSegunda;
    }

    public String getEstadoSegunda() {
        return estadoSegunda;
    }

    public void setEstadoSegunda(String estadoSegunda) {
        this.estadoSegunda = estadoSegunda;
    }

    public String getFechaSegundaTexto() {
        return fechaSegundaTexto;
    }

    public void setFechaSegundaTexto(String fechaSegundaTexto) {
        this.fechaSegundaTexto = fechaSegundaTexto;
    }
}

