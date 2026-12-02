package mx.edu.utez.sij.copias.dao;

import mx.edu.utez.sij.copias.model.EstadoSolicitud;
import mx.edu.utez.sij.copias.model.SolicitudCopia;
import mx.edu.utez.sij.copias.model.TraductorEstadoSolicitud;
import mx.edu.utez.sij.copias.temporal.ExpedienteApi.TipoExpediente;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;
import mx.edu.utez.sij.nucleo.web.Pagina;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación JDBC de {@link SolicitudCopiaDao} contra {@code sistema_judicial.solicitud_copia_Cop}.
 *
 * Lee de forma solo lectura los datos del expediente ({@code expediente_Ofc}, {@code demanda_Ofc},
 * {@code oficialia_Ofc}, {@code juzgado_Ofc}, {@code materia_Ofc}), la última revisión
 * ({@code revision_solicitud_Cop}) y los nombres del personal ({@code user_Ofc}).
 * La columna {@code solicitante_ine} (MEDIUMBLOB) no se transfiere en listados; solo se consulta con {@link #findIneById(Long)}.
 */
public class SolicitudCopiaDaoJdbc implements SolicitudCopiaDao {

    private static final String ULTIMA_REVISION =
            "(SELECT MAX(r2.id_revision) FROM revision_solicitud_Cop r2 WHERE r2.id_solicitud = s.id_solicitud)";

    private static final String DESDE_COMPLETO = " FROM solicitud_copia_Cop s"
            + " JOIN expediente_Ofc e ON e.num_expediente = s.num_expediente"
            + " JOIN demanda_Ofc d ON d.folio = e.folio"
            + " JOIN materia_Ofc m ON m.id_materia = d.id_materia"
            + " JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia"
            + " JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado"
            + " LEFT JOIN user_Ofc ucap ON ucap.id_usuario = s.id_usuario_solicitante"
            + " LEFT JOIN user_Ofc uent ON uent.id_usuario = s.id_usuario_entrega"
            + " LEFT JOIN revision_solicitud_Cop r ON r.id_revision = " + ULTIMA_REVISION
            + " LEFT JOIN user_Ofc urev ON urev.id_usuario = r.id_usuario_revisor";

    private static final String SELECT_COMPLETO = "SELECT s.id_solicitud, s.folio_solicitud, s.num_expediente,"
            + " s.id_usuario_solicitante, s.fecha_solicitud, s.estado_solicitud,"
            + " s.solicitante_nombre, s.solicitante_rfc, s.solicitante_correo,"
            + " (s.solicitante_ine IS NOT NULL) AS tiene_ine,"
            + " s.id_tarifa, s.costo, s.id_usuario_entrega, s.fecha_entrega,"
            + " e.clasificacion,"
            + " j.id_juzgado, j.nombre AS juzgado,"
            + " m.id_materia, m.nombre AS materia,"
            + " CONCAT_WS(' ', ucap.nombre, ucap.apellido_paterno, ucap.apellido_materno) AS capturado_por_nombre,"
            + " CONCAT_WS(' ', uent.nombre, uent.apellido_paterno, uent.apellido_materno) AS entregado_por_nombre,"
            + " r.id_usuario_revisor, r.fecha_revision, r.resultado AS resultado_revision, r.motivo_rechazo,"
            + " CONCAT_WS(' ', urev.nombre, urev.apellido_paterno, urev.apellido_materno) AS validado_por_nombre"
            + DESDE_COMPLETO;

    @Override
    public Optional<SolicitudCopia> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SELECT_COMPLETO + " WHERE s.id_solicitud = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo consultar la solicitud", e);
        }
    }

    @Override
    public SolicitudCopia save(SolicitudCopia solicitud) {
        String sql = "INSERT INTO solicitud_copia_Cop ("
                + " folio_solicitud, num_expediente, id_usuario_solicitante, fecha_solicitud,"
                + " estado_solicitud, solicitante_nombre, solicitante_rfc, solicitante_correo,"
                + " solicitante_ine, id_tarifa, costo"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, solicitud.getFolio());
            ps.setString(2, solicitud.getNumeroExpediente());
            ps.setLong(3, solicitud.getCapturadoPor());
            ps.setObject(4, solicitud.getFechaSolicitud());
            ps.setString(5, TraductorEstadoSolicitud.aBaseDatos(solicitud.getEstado()));
            ps.setString(6, solicitud.getSolicitanteNombre());
            ps.setString(7, solicitud.getSolicitanteRfc());
            ps.setString(8, solicitud.getSolicitanteCorreo());
            byte[] ine = solicitud.getSolicitanteIne();
            if (ine != null && ine.length > 0) {
                ps.setBytes(9, ine);
            } else {
                ps.setNull(9, Types.LONGVARBINARY);
            }
            ps.setLong(10, solicitud.getTarifaId());
            ps.setBigDecimal(11, solicitud.getCosto());
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    solicitud.setId(llaves.getLong(1));
                }
            }
            return solicitud;
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo guardar la solicitud de copia", e);
        }
    }

    @Override
    public void actualizarEstado(Long id, EstadoSolicitud nuevoEstado) {
        if (nuevoEstado == EstadoSolicitud.ENTREGADO) {
            throw new IllegalArgumentException("Para entregar use registrarEntrega con usuario y fecha de entrega");
        }
        String sql = "UPDATE solicitud_copia_Cop SET estado_solicitud = ? WHERE id_solicitud = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, TraductorEstadoSolicitud.aBaseDatos(nuevoEstado));
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo actualizar el estado de la solicitud", e);
        }
    }

    @Override
    public void registrarEntrega(Long id, Long usuarioEntregaId, LocalDateTime fechaEntrega) {
        String sql = "UPDATE solicitud_copia_Cop"
                + " SET estado_solicitud = 'ENTREGADA', id_usuario_entrega = ?, fecha_entrega = ?"
                + " WHERE id_solicitud = ? AND estado_solicitud IN ('PAGADA', 'LISTA_PARA_RECOGER')";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, usuarioEntregaId);
            ps.setObject(2, fechaEntrega);
            ps.setLong(3, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new ReglaNegocioException("La solicitud ya no está pendiente de entrega");
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo registrar la entrega física", e);
        }
    }

    @Override
    public Optional<byte[]> findIneById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        String sql = "SELECT solicitante_ine FROM solicitud_copia_Cop WHERE id_solicitud = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                byte[] bytes = rs.getBytes("solicitante_ine");
                return (bytes == null || bytes.length == 0) ? Optional.empty() : Optional.of(bytes);
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo consultar la identificación de la solicitud", e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM solicitud_copia_Cop";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudieron contar las solicitudes", e);
        }
    }

    @Override
    public boolean existsByFolio(String folio) {
        String sql = "SELECT 1 FROM solicitud_copia_Cop WHERE folio_solicitud = ? LIMIT 1";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, folio);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo verificar el folio de la solicitud", e);
        }
    }

    @Override
    public long countByEstado(EstadoSolicitud estado) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM solicitud_copia_Cop s"
                + " JOIN expediente_Ofc e ON e.num_expediente = s.num_expediente"
                + " WHERE s.estado_solicitud = ?");
        List<Object> parametros = new ArrayList<>();
        parametros.add(TraductorEstadoSolicitud.aBaseDatos(estado));
        TipoExpediente clasificacion = TraductorEstadoSolicitud.clasificacionRequerida(estado);
        if (clasificacion != null) {
            sql.append(" AND e.clasificacion = ?");
            parametros.add(clasificacion.name());
        }
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            JdbcCopias.asignar(ps, parametros);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudieron contar las solicitudes por estado", e);
        }
    }

    @Override
    public Map<EstadoSolicitud, Long> totalesPorEstado() {
        Map<EstadoSolicitud, Long> totales = new LinkedHashMap<>();
        for (EstadoSolicitud estado : EstadoSolicitud.values()) {
            totales.put(estado, 0L);
        }
        String sql = "SELECT s.estado_solicitud, e.clasificacion, COUNT(*)"
                + " FROM solicitud_copia_Cop s"
                + " JOIN expediente_Ofc e ON e.num_expediente = s.num_expediente"
                + " GROUP BY s.estado_solicitud, e.clasificacion";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EstadoSolicitud estado = TraductorEstadoSolicitud.desdeBaseDatos(rs.getString(1), rs.getString(2));
                totales.merge(estado, rs.getLong(3), Long::sum);
            }
            return totales;
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudieron calcular los totales por estado", e);
        }
    }

    @Override
    public List<SolicitudCopia> findByEstadoInOrderByFechaSolicitudAsc(Collection<EstadoSolicitud> estados) {
        if (estados == null || estados.isEmpty()) {
            return List.of();
        }
        StringBuilder where = new StringBuilder(" WHERE (");
        List<Object> parametros = new ArrayList<>();
        int indice = 0;
        for (EstadoSolicitud estado : estados) {
            if (indice++ > 0) {
                where.append(" OR ");
            }
            TipoExpediente clasificacion = TraductorEstadoSolicitud.clasificacionRequerida(estado);
            if (clasificacion != null) {
                where.append("(s.estado_solicitud = ? AND e.clasificacion = ?)");
                parametros.add(TraductorEstadoSolicitud.aBaseDatos(estado));
                parametros.add(clasificacion.name());
            } else {
                where.append("(s.estado_solicitud = ?)");
                parametros.add(TraductorEstadoSolicitud.aBaseDatos(estado));
            }
        }
        where.append(")");

        String sql = SELECT_COMPLETO + where + " ORDER BY s.fecha_solicitud ASC, s.id_solicitud ASC";
        List<SolicitudCopia> resultado = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            JdbcCopias.asignar(ps, parametros);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(leer(rs));
                }
            }
            return resultado;
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudieron consultar las solicitudes pendientes", e);
        }
    }

    @Override
    public Pagina<SolicitudCopia> buscar(String texto, EstadoSolicitud estado, int pagina, int tamano) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            String patron = "%" + texto.trim().toLowerCase(Locale.ROOT) + "%";
            where.append(" AND (LOWER(s.folio_solicitud) LIKE ? OR LOWER(s.num_expediente) LIKE ?"
                    + " OR LOWER(s.solicitante_nombre) LIKE ?)");
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
        }
        if (estado != null) {
            where.append(" AND s.estado_solicitud = ?");
            parametros.add(TraductorEstadoSolicitud.aBaseDatos(estado));
            TipoExpediente clasificacion = TraductorEstadoSolicitud.clasificacionRequerida(estado);
            if (clasificacion != null) {
                where.append(" AND e.clasificacion = ?");
                parametros.add(clasificacion.name());
            }
        }

        int numero = Math.max(pagina, 0);
        String sqlConteo = "SELECT COUNT(*) FROM solicitud_copia_Cop s"
                + " JOIN expediente_Ofc e ON e.num_expediente = s.num_expediente" + where;
        String sqlLista = SELECT_COMPLETO + where
                + " ORDER BY s.fecha_solicitud DESC, s.id_solicitud DESC LIMIT ? OFFSET ?";
        List<SolicitudCopia> contenido = new ArrayList<>();
        try (Connection con = ConexionBD.obtener()) {
            long total;
            try (PreparedStatement ps = con.prepareStatement(sqlConteo)) {
                JdbcCopias.asignar(ps, parametros);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getLong(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlLista)) {
                int siguiente = JdbcCopias.asignar(ps, parametros);
                ps.setInt(siguiente++, tamano);
                ps.setInt(siguiente, Pagina.offset(numero, tamano));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        contenido.add(leer(rs));
                    }
                }
            }
            return new Pagina<>(contenido, numero, tamano, total);
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo consultar el registro de solicitudes", e);
        }
    }

    private SolicitudCopia leer(ResultSet rs) throws SQLException {
        SolicitudCopia s = new SolicitudCopia();
        TipoExpediente tipo = TraductorEstadoSolicitud.clasificacionDesdeBaseDatos(rs.getString("clasificacion"));
        s.setId(rs.getLong("id_solicitud"));
        s.setFolio(rs.getString("folio_solicitud"));
        s.setNumeroExpediente(rs.getString("num_expediente"));
        s.setTipo(tipo);
        s.setJuzgadoId(rs.getLong("id_juzgado"));
        s.setJuzgado(rs.getString("juzgado"));
        s.setMateriaId(rs.getLong("id_materia"));
        s.setMateria(rs.getString("materia"));
        s.setSolicitanteNombre(rs.getString("solicitante_nombre"));
        s.setSolicitanteRfc(rs.getString("solicitante_rfc"));
        s.setSolicitanteCorreo(rs.getString("solicitante_correo"));
        s.setTieneIne(rs.getBoolean("tiene_ine"));
        s.setEstado(TraductorEstadoSolicitud.desdeBaseDatos(rs.getString("estado_solicitud"), tipo));
        s.setTarifaId(rs.getLong("id_tarifa"));
        s.setCosto(rs.getBigDecimal("costo"));
        s.setCapturadoPor(rs.getLong("id_usuario_solicitante"));
        s.setCapturadoPorNombre(JdbcCopias.textoNoVacio(rs.getString("capturado_por_nombre")));
        s.setFechaSolicitud(JdbcCopias.fechaHora(rs, "fecha_solicitud"));
        s.setValidadoPor(JdbcCopias.largo(rs, "id_usuario_revisor"));
        s.setValidadoPorNombre(JdbcCopias.textoNoVacio(rs.getString("validado_por_nombre")));
        s.setFechaValidacion(JdbcCopias.fechaHora(rs, "fecha_revision"));
        s.setResultadoRevision(JdbcCopias.textoNoVacio(rs.getString("resultado_revision")));
        s.setMotivoRechazo(JdbcCopias.textoNoVacio(rs.getString("motivo_rechazo")));
        s.setEntregadoPor(JdbcCopias.largo(rs, "id_usuario_entrega"));
        s.setEntregadoPorNombre(JdbcCopias.textoNoVacio(rs.getString("entregado_por_nombre")));
        s.setFechaEntrega(JdbcCopias.fechaHora(rs, "fecha_entrega"));
        return s;
    }
}
