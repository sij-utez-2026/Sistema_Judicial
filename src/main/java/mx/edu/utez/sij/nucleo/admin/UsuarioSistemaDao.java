package mx.edu.utez.sij.nucleo.admin;

import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;
import mx.edu.utez.sij.nucleo.web.Pagina;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Usuarios de TODOS los módulos para el administrador general (INTEGRADORES). docs/ARQUITECTURA.md 7.2 y 7.3.
 *
 * - Cada módulo tiene su tabla (user_Ofc, user_Aud, user_Per, user_Seg); la lista las junta con UNION ALL.
 * - Los nombres de tabla nunca vienen del usuario sin revisar: siempre pasan por RolSistema.esTablaValida
 *   (son identificadores y no se pueden mandar con "?"). Los datos siempre van con "?".
 * - Al crear, el trigger AFTER INSERT copia correo y contraseña a Login.
 * - No se borra a nadie: la baja es Status = FALSE (puede tener peritajes, audiencias o bitácora ligados).
 * Los métodos que cambian algo regresan el mensaje de error, o null si todo salió bien.
 */
public class UsuarioSistemaDao {

    public static final int TAMANO_PAGINA = 25;

    private static final String UNION;

    static {
        StringBuilder sb = new StringBuilder();
        for (String tabla : RolSistema.TABLAS) {
            if (sb.length() > 0) {
                sb.append(" UNION ALL ");
            }
            sb.append("SELECT '").append(tabla).append("' AS tabla, u.id_usuario, u.nombre, u.apellido_paterno,")
                    .append(" u.apellido_materno, u.correo, u.Status, r.rol")
                    .append(" FROM ").append(tabla).append(" u JOIN Rol r ON r.id_rol = u.id_rol");
        }
        UNION = sb.toString();
    }

    // Lista con filtros opcionales (null = no filtra): texto en nombre o correo, rol y estado. Página desde 0.
    public Pagina<UsuarioSistema> buscar(String texto, String rol, Boolean activo, int pagina) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            String t = "%" + texto.trim().toLowerCase(Locale.ROOT) + "%";
            where.append(" AND (LOWER(CONCAT_WS(' ', x.nombre, x.apellido_paterno, x.apellido_materno)) LIKE ?"
                    + " OR LOWER(x.correo) LIKE ?)");
            parametros.add(t);
            parametros.add(t);
        }
        if (rol != null && !rol.isBlank()) {
            where.append(" AND x.rol = ?");
            parametros.add(rol);
        }
        if (activo != null) {
            where.append(" AND x.Status = ?");
            parametros.add(activo);
        }
        int numero = Math.max(pagina, 0);
        String desde = " FROM (" + UNION + ") x" + where;
        try (Connection con = ConexionBD.obtener()) {
            long total;
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*)" + desde)) {
                asignar(ps, parametros);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getLong(1);
                }
            }
            List<UsuarioSistema> usuarios = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT x.*" + desde + " ORDER BY x.nombre, x.apellido_paterno, x.correo LIMIT ? OFFSET ?")) {
                int i = asignar(ps, parametros);
                ps.setInt(i++, TAMANO_PAGINA);
                ps.setLong(i, (long) numero * TAMANO_PAGINA);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        usuarios.add(leer(rs, rs.getString("tabla")));
                    }
                }
            }
            return new Pagina<>(usuarios, numero, TAMANO_PAGINA, total);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar los usuarios", e);
        }
    }

    // null si la tabla no es válida o el usuario no existe
    public UsuarioSistema getById(String tabla, Long id) {
        if (!RolSistema.esTablaValida(tabla) || id == null) {
            return null;
        }
        try (Connection con = ConexionBD.obtener()) {
            return getById(con, tabla, id);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el usuario", e);
        }
    }

    /**
     * Alta con los datos base. El rol decide la tabla. contrasenaCifrada: Contrasena.cifrar(temporal).
     * Si sale bien, deja en el objeto su tabla e id.
     */
    public String crear(UsuarioSistema usuario, String contrasenaCifrada) {
        RolSistema rol = RolSistema.deTexto(usuario.getRol());
        if (rol == null) {
            return "Seleccione un tipo de usuario válido";
        }
        String correo = usuario.getCorreo().trim().toLowerCase(Locale.ROOT);
        String duplicado = "Ya existe un usuario con el correo " + correo + " (los correos no se repiten en todo el sistema)";
        try (Connection con = ConexionBD.obtener()) {
            if (existeCorreo(con, correo)) {
                return duplicado;
            }
            con.setAutoCommit(false);
            try {
                long idRol = asegurarRol(con, rol.name());
                long id;
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO " + rol.getTabla()
                        + " (nombre, apellido_paterno, apellido_materno, correo, contrasena, id_rol, Status)"
                        + " VALUES (?, ?, ?, ?, ?, ?, TRUE)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, usuario.getNombre().trim());
                    ps.setString(2, usuario.getApellidoPaterno().trim());
                    ps.setString(3, vacioANull(usuario.getApellidoMaterno()));
                    ps.setString(4, correo);
                    ps.setString(5, contrasenaCifrada);
                    ps.setLong(6, idRol);
                    ps.executeUpdate();
                    try (ResultSet llaves = ps.getGeneratedKeys()) {
                        llaves.next();
                        id = llaves.getLong(1);
                    }
                }
                con.commit();
                usuario.setTabla(rol.getTabla());
                usuario.setId(id);
                usuario.setCorreo(correo);
                usuario.setActivo(true);
                return null;
            } catch (SQLIntegrityConstraintViolationException e) {
                // Otra petición registró el mismo correo al mismo tiempo (el trigger choca con la llave de Login)
                con.rollback();
                return duplicado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar el usuario", e);
        }
    }

    /**
     * Edición: nombre, apellidos y rol. El correo no cambia (es con lo que inicia sesión). El rol solo puede
     * cambiar a otro de la misma tabla (un usuario de Peritajes no se vuelve de Audiencias: se da de alta allá).
     */
    public String actualizar(UsuarioSistema datos, UsuarioSesion quien) {
        RolSistema rolNuevo = RolSistema.deTexto(datos.getRol());
        try (Connection con = ConexionBD.obtener()) {
            UsuarioSistema actual = RolSistema.esTablaValida(datos.getTabla()) ? getById(con, datos.getTabla(), datos.getId()) : null;
            if (actual == null) {
                return "El usuario no existe";
            }
            if (rolNuevo == null || !rolNuevo.getTabla().equals(actual.getTabla())) {
                return "Seleccione un tipo de usuario del mismo módulo. Para otro módulo, registre una cuenta nueva";
            }
            if (esElMismo(quien, actual) && rolNuevo != RolSistema.SISTEMA_ADMIN) {
                return "No puede quitarse a sí mismo el rol de administrador general";
            }
            RolSistema rolAnterior = RolSistema.deTexto(actual.getRol());
            if (rolAnterior != null && rolAnterior.isPerito() && !rolNuevo.isPerito()) {
                String error = errorSiTieneCarga(con, actual, "cambiarle el tipo de usuario");
                if (error != null) {
                    return error;
                }
            }
            long idRol = asegurarRol(con, rolNuevo.name());
            try (PreparedStatement ps = con.prepareStatement("UPDATE " + actual.getTabla()
                    + " SET nombre = ?, apellido_paterno = ?, apellido_materno = ?, id_rol = ? WHERE id_usuario = ?")) {
                ps.setString(1, datos.getNombre().trim());
                ps.setString(2, datos.getApellidoPaterno().trim());
                ps.setString(3, vacioANull(datos.getApellidoMaterno()));
                ps.setLong(4, idRol);
                ps.setLong(5, actual.getId());
                ps.executeUpdate();
            }
            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el usuario", e);
        }
    }

    /** Baja (activo = false) o reactivación. Un usuario dado de baja no inicia sesión. */
    public String cambiarEstado(String tabla, Long id, boolean activo, UsuarioSesion quien) {
        if (!RolSistema.esTablaValida(tabla)) {
            return "El usuario no existe";
        }
        try (Connection con = ConexionBD.obtener()) {
            UsuarioSistema actual = getById(con, tabla, id);
            if (actual == null) {
                return "El usuario no existe";
            }
            if (!activo && esElMismo(quien, actual)) {
                return "No puede darse de baja a sí mismo";
            }
            RolSistema rol = RolSistema.deTexto(actual.getRol());
            if (!activo && rol != null && rol.isPerito()) {
                String error = errorSiTieneCarga(con, actual, "darlo de baja");
                if (error != null) {
                    return error;
                }
            }
            try (PreparedStatement ps = con.prepareStatement("UPDATE " + tabla + " SET Status = ? WHERE id_usuario = ?")) {
                ps.setBoolean(1, activo);
                ps.setLong(2, id);
                ps.executeUpdate();
            }
            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo cambiar el estado del usuario", e);
        }
    }

    // ===================== Privados =====================

    private UsuarioSistema getById(Connection con, String tabla, Long id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT u.id_usuario, u.nombre, u.apellido_paterno, u.apellido_materno,"
                + " u.correo, u.Status, r.rol FROM " + tabla + " u JOIN Rol r ON r.id_rol = u.id_rol WHERE u.id_usuario = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs, tabla) : null;
            }
        }
    }

    // Peritajes RF 3.4: un perito con peritajes Asignado o En Proceso no se puede dar de baja (primero se reasignan).
    // Se lee user_Per.carga_trabajo, que mantiene el módulo de Peritajes.
    private String errorSiTieneCarga(Connection con, UsuarioSistema perito, String accion) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT carga_trabajo FROM user_Per WHERE id_usuario = ?")) {
            ps.setLong(1, perito.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    int carga = rs.getInt(1);
                    return "El perito tiene " + carga + (carga == 1 ? " peritaje activo" : " peritajes activos")
                            + ". Primero deben reasignarse en Peritajes para poder " + accion;
                }
            }
        }
        return null;
    }

    private boolean existeCorreo(Connection con, String correo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM Login WHERE correo = ?")) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // El rol en la tabla Rol (se crea si todavía no existe en esta base)
    private long asegurarRol(Connection con, String rol) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("INSERT IGNORE INTO Rol (rol) VALUES (?)")) {
            ps.setString(1, rol);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = con.prepareStatement("SELECT id_rol FROM Rol WHERE rol = ?")) {
            ps.setString(1, rol);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private boolean esElMismo(UsuarioSesion quien, UsuarioSistema usuario) {
        return quien != null && usuario.getTabla().equals(quien.getTabla()) && usuario.getId().equals(quien.getId());
    }

    private UsuarioSistema leer(ResultSet rs, String tabla) throws SQLException {
        UsuarioSistema u = new UsuarioSistema();
        u.setTabla(tabla);
        u.setId(rs.getLong("id_usuario"));
        u.setNombre(rs.getString("nombre"));
        u.setApellidoPaterno(rs.getString("apellido_paterno"));
        u.setApellidoMaterno(rs.getString("apellido_materno"));
        u.setCorreo(rs.getString("correo"));
        u.setActivo(rs.getBoolean("Status"));
        u.setRol(rs.getString("rol"));
        return u;
    }

    private int asignar(PreparedStatement ps, List<Object> parametros) throws SQLException {
        int i = 1;
        for (Object valor : parametros) {
            ps.setObject(i++, valor);
        }
        return i;
    }

    private String vacioANull(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
