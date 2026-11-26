package mx.edu.utez.sij.copias.dao;

import mx.edu.utez.sij.copias.model.TraductorEstadoSolicitud;
import mx.edu.utez.sij.copias.temporal.ExpedienteApi;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implementación JDBC de solo lectura de {@link ExpedienteApi} contra las tablas de Oficialía de Partes
 * en el esquema compartido {@code sistema_judicial}.
 *
 * Relación verificada en el esquema real ({@code SHOW CREATE TABLE}):
 * <ul>
 *   <li>{@code expediente_Ofc.folio} → {@code demanda_Ofc.folio} (FK NOT NULL UNIQUE)</li>
 *   <li>{@code demanda_Ofc.id_materia} → {@code materia_Ofc.id_materia} (FK NOT NULL)</li>
 *   <li>{@code demanda_Ofc.id_oficialia} → {@code oficialia_Ofc.id_oficialia} (FK NOT NULL)</li>
 *   <li>{@code oficialia_Ofc.id_juzgado} → {@code juzgado_Ofc.id_juzgado} (FK NOT NULL UNIQUE)</li>
 *   <li>{@code demanda_Ofc.id_demandante} y {@code id_demandado} → {@code persona_Ofc.id_persona} (LEFT JOIN)</li>
 * </ul>
 *
 * La clasificación pública o privada del expediente se obtiene de {@code expediente_Ofc.clasificacion}
 * ({@code PUBLICO} / {@code PRIVADO}). Nunca se escribe en tablas {@code *_Ofc}.
 */
public class ExpedienteApiJdbc implements ExpedienteApi {

    private static final String SQL_BUSCAR = "SELECT e.num_expediente, e.clasificacion, e.fecha_creacion,"
            + " m.id_materia, m.nombre AS materia,"
            + " j.id_juzgado, j.nombre AS juzgado,"
            + " d.id_demandante,"
            + " CONCAT_WS(' ', dte.nombre, dte.apellido_paterno, dte.apellido_materno) AS demandante_nombre,"
            + " dte.rfc AS demandante_rfc,"
            + " d.id_demandado,"
            + " CONCAT_WS(' ', ddo.nombre, ddo.apellido_paterno, ddo.apellido_materno) AS demandado_nombre,"
            + " ddo.rfc AS demandado_rfc"
            + " FROM expediente_Ofc e"
            + " JOIN demanda_Ofc d ON d.folio = e.folio"
            + " JOIN materia_Ofc m ON m.id_materia = d.id_materia"
            + " JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia"
            + " JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado"
            + " LEFT JOIN persona_Ofc dte ON dte.id_persona = d.id_demandante"
            + " LEFT JOIN persona_Ofc ddo ON ddo.id_persona = d.id_demandado"
            + " WHERE e.num_expediente = ?";

    @Override
    public Optional<ExpedienteDto> buscar(String numeroExpediente) {
        if (numeroExpediente == null || numeroExpediente.isBlank()) {
            return Optional.empty();
        }
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, numeroExpediente.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                List<ParteDto> partes = new ArrayList<>();
                agregarParte(partes, JdbcCopias.largo(rs, "id_demandante"),
                        rs.getString("demandante_nombre"), rs.getString("demandante_rfc"), RolParte.DEMANDANTE);
                agregarParte(partes, JdbcCopias.largo(rs, "id_demandado"),
                        rs.getString("demandado_nombre"), rs.getString("demandado_rfc"), RolParte.DEMANDADO);

                TipoExpediente tipo = TraductorEstadoSolicitud.clasificacionDesdeBaseDatos(rs.getString("clasificacion"));
                ExpedienteDto dto = new ExpedienteDto(
                        rs.getString("num_expediente"),
                        rs.getLong("id_materia"),
                        rs.getString("materia"),
                        tipo,
                        rs.getLong("id_juzgado"),
                        rs.getString("juzgado"),
                        JdbcCopias.fechaHora(rs, "fecha_creacion"),
                        List.copyOf(partes));
                return Optional.of(dto);
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo consultar el expediente en Oficialía", e);
        }
    }

    private void agregarParte(List<ParteDto> partes, Long personaId, String nombre, String rfc, RolParte rol) {
        if (personaId == null) {
            return;
        }
        String nombreLimpio = JdbcCopias.textoNoVacio(nombre);
        String rfcLimpio = JdbcCopias.textoNoVacio(rfc);
        partes.add(new ParteDto(
                nombreLimpio == null ? "" : nombreLimpio,
                rfcLimpio == null ? null : rfcLimpio.toUpperCase(Locale.ROOT),
                rol));
    }
}
