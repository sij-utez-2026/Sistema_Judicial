package mx.edu.utez.sij.segunda.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Renglón del historial de una toca (RF 6.2). Es inalterable.
 */
public class HistorialToca {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Long id;
    private Long tocaId;
    private LocalDateTime fecha;
    private Long usuarioId;
    private String usuarioNombre;
    private String accion;
    private String detalle;

    private static final Pattern OBJETO_JSON = Pattern.compile("\\{([^{}]*)\\}");
    private static final Pattern PAR_JSON = Pattern.compile("\\\"([^\\\"]+)\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"");

    public String getFechaTexto() {
        return fecha == null ? "" : fecha.format(FORMATO_FECHA);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTocaId() { return tocaId; }
    public void setTocaId(Long tocaId) { this.tocaId = tocaId; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }

    /** Presenta los objetos JSON heredados del historial como campos legibles. */
    public String getAccionPresentacion() {
        if (accion == null || accion.isBlank()) return "";
        Matcher objetos = OBJETO_JSON.matcher(accion);
        StringBuffer salida = new StringBuffer();
        while (objetos.find()) {
            Matcher pares = PAR_JSON.matcher(objetos.group(1));
            StringBuilder campos = new StringBuilder();
            while (pares.find()) {
                if (campos.length() > 0) campos.append("\n");
                campos.append(etiqueta(pares.group(1))).append(": ").append(pares.group(2));
            }
            String reemplazo = campos.length() == 0 ? objetos.group() : campos.toString();
            objetos.appendReplacement(salida, Matcher.quoteReplacement(reemplazo));
        }
        objetos.appendTail(salida);
        return salida.toString();
    }

    private static String etiqueta(String clave) {
        return switch (clave) {
            case "estado" -> "Estado";
            case "salaId" -> "Sala";
            case "folioToca" -> "Folio de toca";
            case "expediente" -> "Expediente";
            default -> clave;
        };
    }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
}
