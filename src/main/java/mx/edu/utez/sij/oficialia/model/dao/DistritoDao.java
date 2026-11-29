package mx.edu.utez.sij.oficialia.model.dao;

import mx.edu.utez.sij.oficialia.model.Distrito;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class DistritoDao {

    public List<Distrito> listar(String q) {
        StringBuilder sql = new StringBuilder(
                "SELECT id_distrito, nombre, cabecera, estado FROM distrito_Ofc");
        boolean tieneFiltro = q != null && !q.isBlank();
        if (tieneFiltro) {
            sql.append(" WHERE CAST(id_distrito AS CHAR) LIKE ? OR LOWER(nombre) LIKE ? OR LOWER(COALESCE(cabecera, '')) LIKE ? OR LOWER(estado) LIKE ?");
        }
        sql.append(" ORDER BY id_distrito ASC");

        try {
            return ConexionOficialia.ejecutar(con -> {
                List<Distrito> lista = new ArrayList<>();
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
            throw new IllegalStateException("No se pudieron consultar los distritos", e);
        }
    }

    public List<Distrito> listarActivos() {
        String sql = "SELECT id_distrito, nombre, cabecera, estado FROM distrito_Ofc WHERE estado = 'ACTIVO' ORDER BY nombre ASC";
        try {
            return ConexionOficialia.ejecutar(con -> {
                List<Distrito> lista = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(leer(rs));
                    }
                }
                return lista;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar los distritos activos", e);
        }
    }

    public int contar() {
        try {
            return ConexionOficialia.ejecutar(con -> {
                try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM distrito_Ofc");
                     ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo contar los distritos", e);
        }
    }

    public Distrito getById(String clave) {
        Integer id = parsearId(clave);
        if (id == null) {
            return null;
        }
        String sql = "SELECT id_distrito, nombre, cabecera, estado FROM distrito_Ofc WHERE id_distrito = ?";
        try {
            return ConexionOficialia.ejecutar(con -> {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        return rs.next() ? leer(rs) : null;
                    }
                }
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el distrito", e);
        }
    }

    public String crear(Distrito distrito) {
        if (distrito.getNombre() == null || distrito.getNombre().isBlank()) {
            return "El nombre del distrito es obligatorio.";
        }
        String sql = "INSERT INTO distrito_Ofc (nombre, cabecera, estado) VALUES (?, ?, 'ACTIVO')";
        try (Connection con = ConexionOficialia.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, distrito.getNombre().trim());
            ps.setString(2, vacioANull(distrito.getCabecera()));
            ps.executeUpdate();
            return null;
        } catch (SQLIntegrityConstraintViolationException e) {
            return "Ya existe un distrito registrado con esos datos.";
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar el distrito", e);
        }
    }

    public String actualizar(Distrito distrito) {
        Integer id = parsearId(distrito.getClave());
        if (id == null) {
            return "No se especificó el identificador del distrito.";
        }
        if (distrito.getNombre() == null || distrito.getNombre().isBlank()) {
            return "El nombre del distrito es obligatorio.";
        }
        String sql = "UPDATE distrito_Ofc SET nombre = ?, cabecera = ? WHERE id_distrito = ?";
        try (Connection con = ConexionOficialia.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, distrito.getNombre().trim());
            ps.setString(2, vacioANull(distrito.getCabecera()));
            ps.setInt(3, id);
            if (ps.executeUpdate() == 0) {
                return "No se encontró el distrito a actualizar.";
            }
            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el distrito", e);
        }
    }

    public String toggleEstado(String clave) {
        Distrito actual = getById(clave);
        if (actual == null) {
            return "No se encontró el distrito especificado.";
        }
        String nuevoEstado = actual.isActivo() ? "INACTIVO" : "ACTIVO";
        String sql = "UPDATE distrito_Ofc SET estado = ? WHERE id_distrito = ?";
        try (Connection con = ConexionOficialia.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, Integer.parseInt(actual.getClave()));
            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo cambiar el estado del distrito", e);
        }
    }

    public String eliminar(String clave) {
        Integer id = parsearId(clave);
        if (id == null) {
            return "No se especificó el distrito a eliminar.";
        }
        String sql = "DELETE FROM distrito_Ofc WHERE id_distrito = ?";
        try (Connection con = ConexionOficialia.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                return "No se encontró el distrito a eliminar.";
            }
            return null;
        } catch (SQLIntegrityConstraintViolationException e) {
            return "No se puede eliminar el distrito porque tiene juzgados o salas asociadas; puedes desactivarlo con el interruptor.";
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el distrito", e);
        }
    }

    private Distrito leer(ResultSet rs) throws SQLException {
        return new Distrito(
                String.valueOf(rs.getInt("id_distrito")),
                rs.getString("nombre"),
                rs.getString("cabecera"),
                rs.getString("estado")
        );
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

    private String vacioANull(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
