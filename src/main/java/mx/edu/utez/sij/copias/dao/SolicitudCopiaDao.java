package mx.edu.utez.sij.copias.dao;

import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.nucleo.web.Pagina;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Acceso a solicitudes de copias certificadas (tabla {@code solicitud_copia_Cop}).
 * En producción lo implementa {@link SolicitudCopiaDaoJdbc}; en pruebas unitarias, {@link SolicitudCopiaDaoMemoria}.
 */
public interface SolicitudCopiaDao {

    Optional<SolicitudCopia> findById(Long id);

    /** Inserta una nueva solicitud en {@code solicitud_copia_Cop} (incluida la INE en MEDIUMBLOB si es privada). */
    SolicitudCopia save(SolicitudCopia solicitud);

    /** Actualiza el estado de la solicitud (p. ej. de {@code PAGADA} a {@code LISTA_PARA_RECOGER}). */
    void actualizarEstado(Long id, EstadoSolicitud nuevoEstado);

    /** Registra la entrega física: actualiza {@code id_usuario_entrega}, {@code fecha_entrega} y {@code estado_solicitud = 'ENTREGADA'}. */
    void registrarEntrega(Long id, Long usuarioEntregaId, LocalDateTime fechaEntrega);

    /** Lee los bytes de {@code solicitud_copia_Cop.solicitante_ine} bajo demanda (solo para validación). */
    Optional<byte[]> findIneById(Long id);

    long count();

    boolean existsByFolio(String folio);

    long countByEstado(EstadoSolicitud estado);

    /** Totales agrupados por {@link EstadoSolicitud} en el orden del enum (todos presentes, 0 si no hay registros). */
    Map<EstadoSolicitud, Long> totalesPorEstado();

    /** Bandejas de validación y entregas: las más antiguas primero. */
    List<SolicitudCopia> findByEstadoInOrderByFechaSolicitudAsc(Collection<EstadoSolicitud> estados);

    /** Registro paginado de solicitudes con filtro opcional por texto (folio, expediente o nombre) y estado. */
    Pagina<SolicitudCopia> buscar(String texto, EstadoSolicitud estado, int pagina, int tamano);
}
