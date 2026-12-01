package mx.edu.utez.sij.oficialia.model.dao;

import mx.edu.utez.sij.oficialia.model.Oficialia;
import mx.edu.utez.sij.oficialia.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestión de trabajadores (rol OFICIALIA_PERSONAL) adscritos a la oficialía
 * de un Administrador de Oficialía.
 */
public class PersonalDao {

    public static final String ROL_PERSONAL = "OFICIALIA_PERSONAL";

    public Oficialia obtenerOficialiaDeUsuario(long idUsuario) {
        if (idUsuario <= 0) {
            return null;
        }
        String sql = "SELECT o.id_oficialia, o.nombre, o.estado, o.id_juzgado,"
                + " COALESCE(j.nombre, '') AS nombre_juzgado, COALESCE(d.nombre, '') AS nombre_distrito"
                + " FROM oficialia_personal_Ofc op"
                + " JOIN oficialia_Ofc o ON o.id_oficialia = op.id_oficialia"
                + " LEFT JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado"
                + " LEFT JOIN distrito_Ofc d ON d.id_distrito = j.id_distrito"
                + " WHERE op.id_usuario = ?"
                + " ORDER BY op.id_op_trabajador DESC LIMIT 1";
        try {
            return ConexionOficialia.ejecutar(con -> {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setLong(1, idUsuario);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            return null;
                        }
                        Oficialia ofi = new Oficialia(
                                String.valueOf(rs.getInt("id_oficialia")),
                                rs.getString("nombre"),
                                String.valueOf(rs.getInt("id_juzgado")),
                                rs.getString("estado")
                        );
                        ofi.setJuzgado(rs.getString("nombre_juzgado"));
                        ofi.setDistrito(rs.getString("nombre_distrito"));
                        return ofi;
                    }
                }
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar la oficialía asignada al administrador", e);
        }
    }

    public List<Usuario> listarPorOficialia(String claveOficialia, String q) {
        Integer idOficialia = parsearId(claveOficialia);
        if (idOficialia == null) {
            return List.of();
        }
        StringBuilder sql = new StringBuilder(
                "SELECT u.id_usuario, u.nombre, u.apellido_paterno, u.apellido_materno, u.correo, u.Status, r.rol"
                        + " FROM oficialia_personal_Ofc op"
                        + " JOIN user_Ofc u ON u.id_usuario = op.id_usuario"
                        + " JOIN Rol r ON r.id_rol = u.id_rol"
                        + " WHERE op.id_oficialia = ? AND r.rol = ?");
        boolean tieneFiltro = q != null && !q.isBlank();
        if (tieneFiltro) {
            sql.append(" AND (LOWER(CONCAT_WS(' ', u.nombre, u.apellido_paterno, COALESCE(u.apellido_materno, ''))) LIKE ?"
                    + " OR LOWER(u.correo) LIKE ?)");
        }
        sql.append(" ORDER BY u.id_usuario ASC");

        try {
            return ConexionOficialia.ejecutar(con -> {
                List<Usuario> lista = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                    ps.setInt(1, idOficialia);
                    ps.setString(2, ROL_PERSONAL);
                    if (tieneFiltro) {
                        String patron = "%" + q.trim().toLowerCase() + "%";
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
            throw new IllegalStateException("No se pudo consultar el personal de la oficialía", e);
        }
    }

    public String registrarTrabajador(String claveOficialia, Usuario trabajador, String contrasenaCifrada) {
        Integer idOficialia = parsearId(claveOficialia);
        if (idOficialia == null) {
            return "No tienes una oficialía asignada.";
        }
        String errorValidacion = validarDatos(trabajador);
        if (errorValidacion != null) {
            return errorValidacion;
        }
        String correo = trabajador.getCorreo().trim().toLowerCase();

        try (Connection con = ConexionOficialia.obtener()) {
            if (existeCorreoEnSistema(con, correo, null)) {
                return "Ya existe un usuario registrado con el correo " + correo + ".";
            }
            con.setAutoCommit(false);
            try {
                int idRol = obtenerORegistrarRolPersonal(con);
                long idUsuario;
                // Insertar primero en user_Ofc para permitir que el trigger sincronice Login sin colisión.
                String sqlUser = "INSERT INTO user_Ofc (nombre, apellido_paterno, apellido_materno, correo, contrasena, id_rol, Status)"
                        + " VALUES (?, ?, ?, ?, ?, ?, TRUE)";
                try (PreparedStatement ps = con.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, trabajador.getNombre().trim());
                    ps.setString(2, trabajador.getApellidoPaterno().trim());
                    ps.setString(3, vacioANull(trabajador.getApellidoMaterno()));
                    ps.setString(4, correo);
                    ps.setString(5, contrasenaCifrada);
                    ps.setInt(6, idRol);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idUsuario = keys.getLong(1);
                    }
                }
                if (!existeEnLogin(con, correo)) {
                    try (PreparedStatement psLogin = con.prepareStatement(
                            "INSERT INTO Login (correo, contrasena, intentos_fallidos, bloqueado_hasta) VALUES (?, ?, 0, NULL)")) {
                        psLogin.setString(1, correo);
                        psLogin.setString(2, contrasenaCifrada);
                        psLogin.executeUpdate();
                    }
                }

                String sqlLink = "INSERT INTO oficialia_personal_Ofc (id_usuario, id_oficialia) VALUES (?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sqlLink)) {
                    ps.setLong(1, idUsuario);
                    ps.setInt(2, idOficialia);
                    ps.executeUpdate();
                }
                con.commit();
                return null;
            } catch (SQLIntegrityConstraintViolationException e) {
                con.rollback();
                return "Ya existe un usuario registrado con el correo " + correo + ".";
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar el trabajador", e);
        }
    }

    public String actualizarTrabajador(String claveOficialia, Usuario trabajador, String nuevaContrasenaCifrada) {
        Integer idOficialia = parsearId(claveOficialia);
        if (idOficialia == null) {
            return "No tienes una oficialía asignada.";
        }
        if (trabajador.getId() <= 0) {
            return "No se especificó el trabajador a editar.";
        }
        String errorValidacion = validarDatos(trabajador);
        if (errorValidacion != null) {
            return errorValidacion;
        }
        String correo = trabajador.getCorreo().trim().toLowerCase();

        try (Connection con = ConexionOficialia.obtener()) {
            if (!perteneceAOficialia(con, trabajador.getId(), idOficialia)) {
                return "El trabajador no pertenece a tu oficialía.";
            }
            if (existeCorreoEnSistema(con, correo, trabajador.getId())) {
                return "Ya existe otro usuario registrado con el correo " + correo + ".";
            }

            boolean cambiaPass = nuevaContrasenaCifrada != null && !nuevaContrasenaCifrada.isBlank();
            String sql = cambiaPass
                    ? "UPDATE user_Ofc SET nombre = ?, apellido_paterno = ?, apellido_materno = ?, correo = ?, contrasena = ? WHERE id_usuario = ?"
                    : "UPDATE user_Ofc SET nombre = ?, apellido_paterno = ?, apellido_materno = ?, correo = ? WHERE id_usuario = ?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, trabajador.getNombre().trim());
                ps.setString(2, trabajador.getApellidoPaterno().trim());
                ps.setString(3, vacioANull(trabajador.getApellidoMaterno()));
                ps.setString(4, correo);
                if (cambiaPass) {
                    ps.setString(5, nuevaContrasenaCifrada);
                    ps.setLong(6, trabajador.getId());
                } else {
                    ps.setLong(5, trabajador.getId());
                }
                ps.executeUpdate();
            }
            return null;
        } catch (SQLIntegrityConstraintViolationException e) {
            return "Ya existe otro usuario registrado con el correo " + correo + ".";
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el trabajador", e);
        }
    }

    public String toggleEstado(String claveOficialia, long idUsuario) {
        Integer idOficialia = parsearId(claveOficialia);
        if (idOficialia == null || idUsuario <= 0) {
            return "Datos inválidos para cambiar el estado.";
        }
        try (Connection con = ConexionOficialia.obtener()) {
            if (!perteneceAOficialia(con, idUsuario, idOficialia)) {
                return "El trabajador no pertenece a tu oficialía.";
            }
            String sql = "UPDATE user_Ofc SET Status = NOT Status WHERE id_usuario = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, idUsuario);
                if (ps.executeUpdate() == 0) {
                    return "No se encontró el trabajador.";
                }
            }
            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo cambiar el estado del trabajador", e);
        }
    }

    private String validarDatos(Usuario u) {
        if (u.getNombre() == null || u.getNombre().isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (u.getApellidoPaterno() == null || u.getApellidoPaterno().isBlank()) {
            return "El apellido paterno es obligatorio.";
        }
        if (u.getCorreo() == null || u.getCorreo().isBlank() || !u.getCorreo().contains("@")) {
            return "Capture un correo electrónico válido.";
        }
        return null;
    }

    private boolean perteneceAOficialia(Connection con, long idUsuario, int idOficialia) throws SQLException {
        String sql = "SELECT 1 FROM oficialia_personal_Ofc op"
                + " JOIN user_Ofc u ON u.id_usuario = op.id_usuario"
                + " JOIN Rol r ON r.id_rol = u.id_rol"
                + " WHERE op.id_usuario = ? AND op.id_oficialia = ? AND r.rol = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idUsuario);
            ps.setInt(2, idOficialia);
            ps.setString(3, ROL_PERSONAL);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean existeCorreoEnSistema(Connection con, String correo, Long excluirIdUsuario) throws SQLException {
        if (excluirIdUsuario != null) {
            try (PreparedStatement ps = con.prepareStatement("SELECT correo FROM user_Ofc WHERE id_usuario = ?")) {
                ps.setLong(1, excluirIdUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && correo.equalsIgnoreCase(rs.getString("correo"))) {
                        return false;
                    }
                }
            }
        }
        if (existeEnLogin(con, correo)) {
            return true;
        }
        String sqlUser = excluirIdUsuario == null
                ? "SELECT 1 FROM user_Ofc WHERE correo = ?"
                : "SELECT 1 FROM user_Ofc WHERE correo = ? AND id_usuario <> ?";
        try (PreparedStatement ps = con.prepareStatement(sqlUser)) {
            ps.setString(1, correo);
            if (excluirIdUsuario != null) {
                ps.setLong(2, excluirIdUsuario);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean existeEnLogin(Connection con, String correo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM Login WHERE correo = ?")) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int obtenerORegistrarRolPersonal(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("INSERT IGNORE INTO Rol (rol) VALUES (?)")) {
            ps.setString(1, ROL_PERSONAL);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = con.prepareStatement("SELECT id_rol FROM Rol WHERE rol = ?")) {
            ps.setString(1, ROL_PERSONAL);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new IllegalStateException("No se pudo obtener el rol " + ROL_PERSONAL);
    }

    private Usuario leer(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id_usuario"));
        u.setNombre(rs.getString("nombre"));
        u.setApellidoPaterno(rs.getString("apellido_paterno"));
        u.setApellidoMaterno(rs.getString("apellido_materno"));
        u.setCorreo(rs.getString("correo"));
        u.setActivo(rs.getBoolean("Status"));
        u.setRol(rs.getString("rol"));
        return u;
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
