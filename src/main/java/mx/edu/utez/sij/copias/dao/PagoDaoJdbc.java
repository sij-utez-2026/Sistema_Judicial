package mx.edu.utez.sij.copias.dao;

import mx.edu.utez.sij.copias.model.Pago;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Optional;

/** Implementación JDBC de {@link PagoDao} contra {@code sistema_judicial.pago_Cop}. */
public class PagoDaoJdbc implements PagoDao {

    private static final String COLUMNAS =
            "id_pago, folio_pago, id_solicitud, id_usuario_pago, monto, fecha_pago, estado_pago";

    @Override
    public Pago save(Pago pago) {
        String sql = "INSERT INTO pago_Cop (folio_pago, id_solicitud, id_usuario_pago, monto, fecha_pago, estado_pago)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pago.getFolioPago());
            ps.setLong(2, pago.getSolicitudId());
            if (pago.getRegistradoPor() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setLong(3, pago.getRegistradoPor());
            }
            ps.setBigDecimal(4, pago.getMonto());
            ps.setObject(5, pago.getFecha());
            ps.setString(6, pago.getEstado());
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    pago.setId(llaves.getLong(1));
                }
            }
            return pago;
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo registrar el pago", e);
        }
    }

    @Override
    public Optional<Pago> findConfirmadoBySolicitudId(Long solicitudId) {
        String sql = "SELECT " + COLUMNAS + " FROM pago_Cop"
                + " WHERE id_solicitud = ? AND estado_pago = 'CONFIRMADO'"
                + " ORDER BY id_pago LIMIT 1";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, solicitudId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo consultar el pago de la solicitud", e);
        }
    }

    @Override
    public boolean existsByFolioPago(String folioPago) {
        String sql = "SELECT 1 FROM pago_Cop WHERE folio_pago = ? LIMIT 1";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, folioPago);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo revisar el folio de pago", e);
        }
    }

    private Pago leer(ResultSet rs) throws SQLException {
        Pago pago = new Pago();
        pago.setId(rs.getLong("id_pago"));
        pago.setFolioPago(rs.getString("folio_pago"));
        pago.setSolicitudId(rs.getLong("id_solicitud"));
        pago.setRegistradoPor(JdbcCopias.largo(rs, "id_usuario_pago"));
        pago.setMonto(rs.getBigDecimal("monto"));
        pago.setFecha(JdbcCopias.fechaHora(rs, "fecha_pago"));
        pago.setEstado(rs.getString("estado_pago"));
        return pago;
    }
}
