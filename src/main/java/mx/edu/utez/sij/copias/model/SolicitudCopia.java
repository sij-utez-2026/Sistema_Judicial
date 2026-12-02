package mx.edu.utez.sij.copias.model;

import mx.edu.utez.sij.copias.temporal.ExpedienteApi.TipoExpediente;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Solicitud de copia certificada (tabla {@code solicitud_copia_Cop}, docs/modulos/copias-diccionario-datos.md).
 *
 * En MySQL se complementa con lectura de {@code expediente_Ofc}, {@code demanda_Ofc}, {@code oficialia_Ofc},
 * {@code juzgado_Ofc}, {@code materia_Ofc}, {@code revision_solicitud_Cop} y {@code user_Ofc}.
 * La INE se guarda en {@code solicitud_copia_Cop.solicitante_ine} (MEDIUMBLOB) solo para privadas;
 * las consultas de listado solo cargan {@code tieneIne} y los bytes completos se leen bajo demanda.
 */
public class SolicitudCopia {

    private Long id;

    // CC-AAAA-XXXXXX, con parte aleatoria para que no se pueda adivinar
    private String folio;

    // Expediente de Oficialía (FK a expediente_Ofc.num_expediente)
    private String numeroExpediente;

    private TipoExpediente tipo;

    private Long juzgadoId;

    private String juzgado;

    private Long materiaId;

    private String materia;

    // Solicitante (no tiene cuenta: el trabajador captura sus datos)
    private String solicitanteNombre;

    private String solicitanteRfc;

    private String solicitanteCorreo;

    // INE en bytes (MEDIUMBLOB). Solo en expedientes privados
    private byte[] solicitanteIne;

    private boolean tieneIne;

    private EstadoSolicitud estado;

    private Long tarifaId;

    // Costo congelado al crear la solicitud
    private BigDecimal costo;

    // Captura (user_Ofc.id_usuario)
    private Long capturadoPor;

    private String capturadoPorNombre;

    private LocalDateTime fechaSolicitud;

    // Revisión (revision_solicitud_Cop, solo privadas)
    private Long validadoPor;

    private String validadoPorNombre;

    private LocalDateTime fechaValidacion;

    private String resultadoRevision;

    private String motivoRechazo;

    // Entrega física (columnas id_usuario_entrega y fecha_entrega de solicitud_copia_Cop)
    private Long entregadoPor;

    private String entregadoPorNombre;

    private LocalDateTime fechaEntrega;

    public boolean isPrivada() {
        return tipo == TipoExpediente.PRIVADO;
    }

    public boolean isTieneIne() {
        return tieneIne || (solicitanteIne != null && solicitanteIne.length > 0);
    }

    public String getTipoTexto() {
        return isPrivada() ? "Privado" : "Público";
    }

    public String getCostoTexto() {
        return Formatos.dinero(costo);
    }

    public String getFechaSolicitudTexto() {
        return Formatos.fechaHora(fechaSolicitud);
    }

    public String getFechaValidacionTexto() {
        return Formatos.fechaHora(fechaValidacion);
    }

    public String getFechaEntregaTexto() {
        return Formatos.fechaHora(fechaEntrega);
    }

    public String getResultadoRevisionTexto() {
        if (RevisionSolicitud.RESULTADO_APROBADA.equals(resultadoRevision)) {
            return "Aprobada";
        }
        if (RevisionSolicitud.RESULTADO_RECHAZADA.equals(resultadoRevision)) {
            return "Rechazada";
        }
        return "";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getNumeroExpediente() {
        return numeroExpediente;
    }

    public void setNumeroExpediente(String numeroExpediente) {
        this.numeroExpediente = numeroExpediente;
    }

    public TipoExpediente getTipo() {
        return tipo;
    }

    public void setTipo(TipoExpediente tipo) {
        this.tipo = tipo;
    }

    public Long getJuzgadoId() {
        return juzgadoId;
    }

    public void setJuzgadoId(Long juzgadoId) {
        this.juzgadoId = juzgadoId;
    }

    public String getJuzgado() {
        return juzgado;
    }

    public void setJuzgado(String juzgado) {
        this.juzgado = juzgado;
    }

    public Long getMateriaId() {
        return materiaId;
    }

    public void setMateriaId(Long materiaId) {
        this.materiaId = materiaId;
    }

    public String getMateria() {
        return materia;
    }

    public void setMateria(String materia) {
        this.materia = materia;
    }

    public String getSolicitanteNombre() {
        return solicitanteNombre;
    }

    public void setSolicitanteNombre(String solicitanteNombre) {
        this.solicitanteNombre = solicitanteNombre;
    }

    public String getSolicitanteRfc() {
        return solicitanteRfc;
    }

    public void setSolicitanteRfc(String solicitanteRfc) {
        this.solicitanteRfc = solicitanteRfc;
    }

    public String getSolicitanteCorreo() {
        return solicitanteCorreo;
    }

    public void setSolicitanteCorreo(String solicitanteCorreo) {
        this.solicitanteCorreo = solicitanteCorreo;
    }

    public byte[] getSolicitanteIne() {
        return solicitanteIne;
    }

    public void setSolicitanteIne(byte[] solicitanteIne) {
        this.solicitanteIne = solicitanteIne;
        this.tieneIne = solicitanteIne != null && solicitanteIne.length > 0;
    }

    public void setTieneIne(boolean tieneIne) {
        this.tieneIne = tieneIne;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    public Long getTarifaId() {
        return tarifaId;
    }

    public void setTarifaId(Long tarifaId) {
        this.tarifaId = tarifaId;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }

    public Long getCapturadoPor() {
        return capturadoPor;
    }

    public void setCapturadoPor(Long capturadoPor) {
        this.capturadoPor = capturadoPor;
    }

    public String getCapturadoPorNombre() {
        return capturadoPorNombre;
    }

    public void setCapturadoPorNombre(String capturadoPorNombre) {
        this.capturadoPorNombre = capturadoPorNombre;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDateTime fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public Long getValidadoPor() {
        return validadoPor;
    }

    public void setValidadoPor(Long validadoPor) {
        this.validadoPor = validadoPor;
    }

    public String getValidadoPorNombre() {
        return validadoPorNombre;
    }

    public void setValidadoPorNombre(String validadoPorNombre) {
        this.validadoPorNombre = validadoPorNombre;
    }

    public LocalDateTime getFechaValidacion() {
        return fechaValidacion;
    }

    public void setFechaValidacion(LocalDateTime fechaValidacion) {
        this.fechaValidacion = fechaValidacion;
    }

    public String getResultadoRevision() {
        return resultadoRevision;
    }

    public void setResultadoRevision(String resultadoRevision) {
        this.resultadoRevision = resultadoRevision;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public void setMotivoRechazo(String motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
    }

    public Long getEntregadoPor() {
        return entregadoPor;
    }

    public void setEntregadoPor(Long entregadoPor) {
        this.entregadoPor = entregadoPor;
    }

    public String getEntregadoPorNombre() {
        return entregadoPorNombre;
    }

    public void setEntregadoPorNombre(String entregadoPorNombre) {
        this.entregadoPorNombre = entregadoPorNombre;
    }

    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDateTime fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }
}
