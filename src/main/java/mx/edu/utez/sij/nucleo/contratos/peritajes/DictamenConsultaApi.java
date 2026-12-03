package mx.edu.utez.sij.nucleo.contratos.peritajes;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de Peritajes (docs/CONTRATOS.md 5.2): leer los dictámenes ENTREGADOS por los peritos.
 * Lo implementa Peritajes (DictamenConsultaDao) y lo registra al arrancar; lo usan Audiencias (RF 6.3)
 * y Segunda Instancia (RF 6.1) con Contratos.dictamenConsulta().
 *
 * Nunca regresa borradores: solo dictámenes con el peritaje en "Dictamen Entregado".
 * contenidoHtml ya viene limpio (Jsoup): se puede mostrar sin c:out.
 */
public interface DictamenConsultaApi {

    /** El dictamen entregado de un peritaje (folio del peritaje); vacío = "Dictamen pendiente". */
    Optional<DictamenDto> dictamen(String folioPeritaje);

    /** Los dictámenes entregados de un expediente, del más reciente al más antiguo. Lista vacía si no hay. */
    List<DictamenDto> dictamenesDeExpediente(String numeroExpediente);
}
