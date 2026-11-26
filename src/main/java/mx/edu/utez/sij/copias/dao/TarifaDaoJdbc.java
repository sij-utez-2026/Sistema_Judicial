package mx.edu.utez.sij.copias.dao;

import mx.edu.utez.sij.copias.model.Tarifa;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.Optional;

/** Implementación JDBC de {@link TarifaDao} contra {@code sistema_judicial.tarifa_Cop}. */
public class TarifaDaoJdbc implements TarifaDao {

    @Override
    public Tarifa save(Tarifa tarifa) {
        String sql = "INSERT INTO tarifa_Cop (monto, vigente_desde, id_usuario) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setBigDecimal(1, tarifa.getMonto());
            ps.setObject(2, tarifa.getVigenteDesde());
            if (tarifa.getCreadaPor() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setLong(3, tarifa.getCreadaPor());
            }
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    tarifa.setId(llaves.getLong(1));
                }
            }
            return tarifa;
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo registrar la tarifa", e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM tarifa_Cop";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudieron contar las tarifas", e);
        }
    }

    @Override
    public Optional<Tarifa> findVigente(LocalDate fecha) {
        String sql = "SELECT id_tarifa, monto, vigente_desde, id_usuario"
                + " FROM tarifa_Cop"
                + " WHERE vigente_desde <= ?"
                + " ORDER BY vigente_desde DESC, id_tarifa DESC"
                + " LIMIT 1";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, fecha);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new BaseDatosCopiasException("No se pudo consultar la tarifa vigente", e);
        }
    }

    private Tarifa leer(ResultSet rs) throws SQLException {
        Tarifa tarifa = new Tarifa();
        tarifa.setId(rs.getLong("id_tarifa"));
        tarifa.setMonto(rs.getBigDecimal("monto"));
        tarifa.setVigenteDesde(JdbcCopias.fecha(rs, "vigente_desde"));
        tarifa.setCreadaPor(JdbcCopias.largo(rs, "id_usuario"));
        return tarifa;
    }
}
