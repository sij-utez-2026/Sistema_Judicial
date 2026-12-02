package mx.edu.utez.sij.copias.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Utilidades pequeñas de JDBC exclusivas del módulo de Copias Certificadas. */
final class JdbcCopias {

    private JdbcCopias() {
    }

    /** Asigna una lista de parámetros posicionales a un PreparedStatement y devuelve el siguiente índice libre. */
    static int asignar(PreparedStatement ps, List<Object> parametros) throws SQLException {
        int i = 1;
        for (Object valor : parametros) {
            ps.setObject(i++, valor);
        }
        return i;
    }

    /** Lee una columna numérica entera que puede ser NULL en MySQL. */
    static Long largo(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }

    static LocalDateTime fechaHora(ResultSet rs, String columna) throws SQLException {
        return rs.getObject(columna, LocalDateTime.class);
    }

    static LocalDate fecha(ResultSet rs, String columna) throws SQLException {
        return rs.getObject(columna, LocalDate.class);
    }

    static String textoNoVacio(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
