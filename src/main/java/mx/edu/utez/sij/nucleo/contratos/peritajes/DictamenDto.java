package mx.edu.utez.sij.nucleo.contratos.peritajes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Dictamen entregado por un perito (DictamenConsultaApi). En la JSP los campos se leen como métodos:
 * ${d.peritoNombre()}, ${d.fechaEntregaTexto()}...
 *
 * @param folioPeritaje    folio del peritaje en Peritajes
 * @param numeroExpediente expediente de Oficialía
 * @param materia          materia de la solicitud de perito
 * @param peritoNombre     perito que lo entregó
 * @param fechaEntrega     cuándo se entregó
 * @param contenidoHtml    contenido del dictamen, YA LIMPIO con Jsoup (sin scripts ni atributos peligrosos)
 * @param archivos         nombres de los archivos anexos (el contenido solo lo descarga Peritajes)
 */
public record DictamenDto(String folioPeritaje, String numeroExpediente, String materia, String peritoNombre,
                          LocalDateTime fechaEntrega, String contenidoHtml, List<String> archivos) {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm 'h'", Locale.forLanguageTag("es-MX"));

    /** "3 dic 2026 · 10:20 h" (vacío si no tiene fecha). */
    public String fechaEntregaTexto() {
        return fechaEntrega == null ? "" : fechaEntrega.format(FORMATO);
    }
}
