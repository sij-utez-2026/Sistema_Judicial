package mx.edu.utez.sij.segunda.dao;

import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Lectura de documentos BLOB asociados a tocas de Segunda Instancia. */
public class DocumentoSegDaoMySql {
    public record Documento(byte[] contenido, String titulo) { }

    public Optional<Documento> buscarUltimo(Long tocaId, String tipo) {
        if (tocaId == null || tipo == null || tipo.isBlank()) return Optional.empty();
        // El escrito de apelación pertenece a Oficialía. documento_Seg queda
        // reservado para documentos generados en Segunda, como la resolución.
        if (!"Escrito de apelación".equals(tipo)) {
            String sql = "SELECT documento,titulo FROM documento_Seg WHERE id_toca=? AND tipo=? "
                    + "ORDER BY fecha_carga DESC,id_documento DESC LIMIT 1";
            try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, tocaId);
                ps.setString(2, tipo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(new Documento(rs.getBytes("documento"), rs.getString("titulo")));
                    }
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Error JDBC al leer documento de Segunda Instancia", e);
            }
        }

        if (!"Escrito de apelación".equals(tipo)) return Optional.empty();

        // El dump original guarda el escrito recibido por Oficialía en
        // documento_Ofc.ruta_archivo (BLOB). Segunda solo lo consulta mediante
        // la relación toca -> expediente -> demanda.
        String sqlOficialia = "SELECT d.ruta_archivo "
                + "FROM toca_Seg t "
                + "JOIN segunda_instancia_Ofc si ON si.id_segunda_instancia=t.id_segunda_instancia "
                + "JOIN expediente_Ofc e ON e.num_expediente=si.num_expediente "
                + "JOIN demanda_Ofc de ON de.folio=e.folio "
                + "JOIN documento_Ofc d ON d.id_demanda=de.id_demanda "
                + "WHERE t.id_toca=? ORDER BY d.id_documento DESC LIMIT 1";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sqlOficialia)) {
            ps.setLong(1, tocaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new Documento(rs.getBytes("ruta_archivo"), "Escrito de apelación.pdf"))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error JDBC al leer documento de Oficialía para Segunda Instancia", e);
        }
    }
}
