package mx.edu.utez.sij.oficialia.model.dao;

import mx.edu.utez.sij.oficialia.model.Juzgado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class JuzgadoDao {

    private static final String SELECT =
            "SELECT j.id_juzgado, j.num_juzgado, j.nombre, j.estado, j.id_distrito, d.nombre AS nombre_distrito"
                    + " FROM juzgado_Ofc j"
                    + " JOIN distrito_Ofc d ON d.id_distrito = j.id_distrito";

    public List<Juzgado> listar(String q) {
        StringBuilder sql = new StringBuilder(SELECT);
        boolean tieneFiltro = q != null && !q.isBlank();
        if (tieneFiltro) {
            sql.append(" WHERE CAST(j.num_juzgado AS CHAR) LIKE ? OR LOWER(j.nombre) LIKE ? OR LOWER(d.nombre) LIKE ? OR LOWER(j.estado) LIKE ?");
        }
        sql.append(" ORDER BY j.num_juzgado ASC, j.id_juzgado ASC");

        try {
            return ConexionOficialia.ejecutar(con -> {
                List<Juzgado> lista = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                    if (tieneFiltro) {
                        String patron = "%" + q.trim().toLowerCase() + "%";
                        ps.setString(1, patron);
                        ps.setString(2, patron);
                        ps.setString(3, patron);
                        ps.setString(4, patron);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            lista.add(leer(rs));
                        }
                    }
                }
                return lista;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar los juzgados", e);
        }
    }

    public List<Juzgado> listarActivos() {
        String sql = SELECT + " WHERE j.estado = 'ACTIVO' ORDER BY j.nombre ASC";
        try {
            return ConexionOficialia.ejecutar(con -> {
                List<Juzgado> lista = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(leer(rs));
                    }
                }
                return lista;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar los juzgados activos", e);
        }
    }

    public List<Juzgado> listarSinOficialia() {
        String sql = SELECT + " WHERE j.estado = 'ACTIVO'"
                + " AND NOT EXISTS (SELECT 1 FROM oficialia_Ofc o WHERE o.id_juzgado = j.id_juzgado)"
                + " ORDER BY j.nombre ASC";
        try {
            return ConexionOficialia.ejecutar(con -> {
                List<Juzgado> lista = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(leer(rs));
                    }
                }
                return lista;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar los juzgados disponibles", e);
        }
    }

    public int contar() {
        try {
            return ConexionOficialia.ejecutar(con -> {
                try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM juzgado_Ofc");
                     ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo contar los juzgados", e);
        }
    }

    public Juzgado getById(String clave) {
        Integer id = parsearId(clave);
        if (id == null) {
            return null;
        }
        try {
            return ConexionOficialia.ejecutar(con -> {
                try (PreparedStatement ps = con.prepareStatement(SELECT + " WHERE j.id_juzgado = ?")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        return rs.next() ? leer(rs) : null;
                    }
                }
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el juzgado", e);
        }
    }

    public String crear(Juzgado juzgado) {
        if (juzgado.getNombre() == null || juzgado.getNombre().isBlank()) {
            return "El nombre del juzgado es obligatorio.";
        }
        Integer idDistrito = parsearId(juzgado.getClaveDistrito());
        if (idDistrito == null) {
            return "Seleccione un distrito válido.";
        }
        try (Connection con = ConexionOficialia.obtener()) {
            con.setAutoCommit(false);
            try {
                int siguienteNum = 1;
                try (PreparedStatement psMax = con.prepareStatement(
                        "SELECT COALESCE(MAX(num_juzgado), 0) + 1 FROM juzgado_Ofc FOR UPDATE");
                     ResultSet rs = psMax.executeQuery()) {
                    if (rs.next()) {
                        siguienteNum = rs.getInt(1);
                    }
                }
                String sql = "INSERT INTO juzgado_Ofc (num_juzgado, nombre, estado, id_distrito) VALUES (?, ?, 'ACTIVO', ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, siguienteNum);
                    ps.setString(2, juzgado.getNombre().trim());
                    ps.setInt(3, idDistrito);
                    ps.executeUpdate();
                }
                con.commit();
                juzgado.setNumJuzgado(siguienteNum);
                return null;
            } catch (SQLIntegrityConstraintViolationException e) {
                con.rollback();
                return "No se pudo registrar el juzgado: verifique que el distrito exista.";
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar el juzgado", e);
        }
    }

    public String actualizar(Juzgado juzgado) {
        Integer id = parsearId(juzgado.getClave());
        if (id == null) {
            return "No se especificó el identificador del juzgado.";
        }
        if (juzgado.getNombre() == null || juzgado.getNombre().isBlank()) {
            return "El nombre del juzgado es obligatorio.";
        }
        Integer idDistrito = parsearId(juzgado.getClaveDistrito());
        if (idDistrito == null) {
            return "Seleccione un distrito válido.";
        }
        String sql = "UPDATE juzgado_Ofc SET nombre = ?, id_distrito = ? WHERE id_juzgado = ?";
        try (Connection con = ConexionOficialia.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, juzgado.getNombre().trim());
            ps.setInt(2, idDistrito);
            ps.setInt(3, id);
            if (ps.executeUpdate() == 0) {
                return "No se encontró el juzgado a actualizar.";
            }
            return null;
        } catch (SQLIntegrityConstraintViolationException e) {
            return "El distrito seleccionado no existe.";
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el juzgado", e);
        }
    }

    public String toggleEstado(String clave) {
        Juzgado actual = getById(clave);
        if (actual == null) {
            return "No se encontró el juzgado especificado.";
        }
        String nuevoEstado = actual.isActivo() ? "INACTIVO" : "ACTIVO";
        String sql = "UPDATE juzgado_Ofc SET estado = ? WHERE id_juzgado = ?";
        try (Connection con = ConexionOficialia.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, Integer.parseInt(actual.getClave()));
            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo cambiar el estado del juzgado", e);
        }
    }

    public String eliminar(String clave) {
        Integer id = parsearId(clave);
        if (id == null) {
            return "No se especificó el juzgado a eliminar.";
        }
        String sql = "DELETE FROM juzgado_Ofc WHERE id_juzgado = ?";
        try (Connection con = ConexionOficialia.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                return "No se encontró el juzgado a eliminar.";
            }
            return null;
        } catch (SQLIntegrityConstraintViolationException e) {
            return "No se puede eliminar el juzgado porque tiene oficialías o mesas asociadas; puedes desactivarlo con el interruptor.";
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el juzgado", e);
        }
    }

    private Juzgado leer(ResultSet rs) throws SQLException {
        Juzgado j = new Juzgado(
                String.valueOf(rs.getInt("id_juzgado")),
                rs.getString("nombre"),
                String.valueOf(rs.getInt("id_distrito")),
                rs.getString("nombre_distrito"),
                rs.getString("estado")
        );
        j.setNumJuzgado(rs.getInt("num_juzgado"));
        return j;
    }

    private Integer parsearId(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
