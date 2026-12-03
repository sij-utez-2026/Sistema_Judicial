package mx.edu.utez.sij.peritajes.model.dao;

import mx.edu.utez.sij.nucleo.bd.ConexionBD;
import mx.edu.utez.sij.nucleo.contratos.peritajes.DictamenConsultaApi;
import mx.edu.utez.sij.nucleo.contratos.peritajes.DictamenDto;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Contrato DictamenConsultaApi (docs/CONTRATOS.md 5.2): Peritajes deja leer a Audiencias y a Segunda Instancia
// los dictámenes ENTREGADOS (peritaje en "Dictamen Entregado" y dictamen finalizado). Nunca los borradores.
// El HTML del editor (Quill) se limpia con Jsoup antes de salir: quien lo muestra no tiene que escaparlo.
// Lo registra ArranquePeritajes al iniciar la aplicación.
public class DictamenConsultaDao implements DictamenConsultaApi {

    private static final String SELECT = "SELECT pe.id_peritaje, e.num_expediente, m.nombre AS materia, pe.fecha_entrega,"
            + " d.id_dictamen, d.contenido_texto,"
            + " CONCAT_WS(' ', u.nombre, u.apellido_paterno, NULLIF(u.apellido_materno, '')) AS perito"
            + " FROM peritaje_Per pe"
            + " JOIN solicitud_perito_Aud s ON s.id_solicitud_perito = pe.id_solicitud_perito"
            + " JOIN dictamen_Per d ON d.id_peritaje = pe.id_peritaje AND d.es_finalizado = TRUE"
            + " JOIN materia_Ofc m ON m.id_materia = s.clave_materia"
            + " LEFT JOIN expediente_Ofc e ON e.folio = s.folio"
            // Perito de la asignación vigente (la última)
            + " LEFT JOIN user_Per u ON u.id_usuario = (SELECT a.id_perito_asignado FROM asignacion_Per a"
            + "     WHERE a.id_peritaje = pe.id_peritaje ORDER BY a.id_asignacion DESC LIMIT 1)"
            + " WHERE pe.estado_peritaje = 'Dictamen Entregado'";

    @Override
    public Optional<DictamenDto> dictamen(String folioPeritaje) {
        Long id = numero(folioPeritaje);
        if (id == null) {
            return Optional.empty();
        }
        List<DictamenDto> lista = consultar(SELECT + " AND pe.id_peritaje = ?", id);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    @Override
    public List<DictamenDto> dictamenesDeExpediente(String numeroExpediente) {
        if (numeroExpediente == null || numeroExpediente.isBlank()) {
            return List.of();
        }
        return consultar(SELECT + " AND e.num_expediente = ? ORDER BY pe.fecha_entrega DESC, pe.id_peritaje DESC",
                numeroExpediente.trim());
    }

    // Deja solo el formato del texto (párrafos, negritas, listas, tablas, enlaces...): quita <script>, eventos
    // como onerror y enlaces javascript:. Es lo que el dictamen puede mostrar en otra pantalla sin riesgo.
    static String limpiarHtml(String html) {
        return html == null ? "" : Jsoup.clean(html, Safelist.relaxed());
    }

    private List<DictamenDto> consultar(String sql, Object parametro) {
        List<DictamenDto> dictamenes = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp entrega = rs.getTimestamp("fecha_entrega");
                    dictamenes.add(new DictamenDto(
                            String.valueOf(rs.getLong("id_peritaje")),
                            rs.getString("num_expediente"),
                            rs.getString("materia"),
                            rs.getString("perito"),
                            entrega == null ? null : entrega.toLocalDateTime(),
                            limpiarHtml(rs.getString("contenido_texto")),
                            archivos(con, rs.getLong("id_dictamen"))));
                }
            }
        } catch (SQLException e) {
            throw new BaseDatosException("No se pudieron consultar los dictámenes", e);
        }
        return dictamenes;
    }

    // Solo los nombres de los anexos: el contenido lo descarga el perito en Peritajes
    private List<String> archivos(Connection con, long idDictamen) throws SQLException {
        List<String> nombres = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT nombre_archivo FROM anexo_dictamen_Per WHERE id_dictamen = ? ORDER BY id_anexo")) {
            ps.setLong(1, idDictamen);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    nombres.add(rs.getString(1));
                }
            }
        }
        return nombres;
    }

    private static Long numero(String texto) {
        try {
            return texto == null ? null : Long.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
