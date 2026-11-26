package mx.edu.utez.sij.copias;

import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;

import java.util.Collection;
import java.util.Locale;

/**
 * Roles reconocidos por Copias Certificadas y su equivalencia con Oficialía de Partes
 * (docs/modulos/copias-certificadas.md, sección 3):
 *
 *   admin_op   (administrador de usuarios de OP) → COPIAS_ADMIN
 *   usuario_op (usuario de OP)                   → COPIAS_PERSONAL
 *   SISTEMA_ADMIN (si pertenece a user_Ofc)      → COPIAS_ADMIN
 *
 * Ambos perfiles (siempre que su cuenta pertenezca a {@code user_Ofc}) pueden operar
 * las pantallas de Copias (inicio, solicitudes, validación y entregas).
 */
public final class RolesCopias {

    /** Trabajador o juzgado: captura, valida y entrega. */
    public static final String PERSONAL = "COPIAS_PERSONAL";

    /** Administrador del área (también puede operar Copias si pertenece a user_Ofc). */
    public static final String ADMIN = "COPIAS_ADMIN";

    /** Roles de Oficialía de Partes (nombres que dio el Equipo 1). */
    public static final String OFICIALIA_ADMIN = "admin_op";
    public static final String OFICIALIA_USUARIO = "usuario_op";

    /** Tabla de usuarios requerida por las llaves foráneas de Copias ({@code user_Ofc}). */
    public static final String TABLA_USUARIOS_PERMITIDA = "user_Ofc";

    /** Inicio de Oficialía, para el enlace "Volver a Oficialía" (inicio del módulo según ARQUITECTURA). */
    public static final String INICIO_OFICIALIA = "/oficialia";

    private RolesCopias() {
    }

    /**
     * Rol dentro de Copias según los roles del usuario (puede tener varios, de varios módulos).
     * Si tiene los dos, gana el de administrador. Devuelve {@code null} si no puede entrar a Copias.
     */
    public static String rolEnCopias(Collection<String> roles) {
        if (roles == null) {
            return null;
        }
        boolean admin = false;
        boolean personal = false;
        for (String rol : roles) {
            String r = rol == null ? "" : rol.trim();
            if (r.equals(ADMIN)
                    || r.toLowerCase(Locale.ROOT).equals(OFICIALIA_ADMIN)
                    || UsuarioSesion.ADMINISTRADOR_GENERAL.equals(r)) {
                admin = true;
            } else if (r.equals(PERSONAL) || r.toLowerCase(Locale.ROOT).equals(OFICIALIA_USUARIO)) {
                personal = true;
            }
        }
        if (admin) {
            return ADMIN;
        }
        return personal ? PERSONAL : null;
    }

    /** {@code true} si entra con un rol de Oficialía (para mostrar "Volver a Oficialía"). */
    public static boolean vieneDeOficialia(Collection<String> roles) {
        if (roles == null) {
            return false;
        }
        return roles.stream().anyMatch(r -> r != null
                && (r.trim().equalsIgnoreCase(OFICIALIA_ADMIN) || r.trim().equalsIgnoreCase(OFICIALIA_USUARIO)));
    }

    /** "Administrador" o "Trabajador", para mostrar en pantalla. */
    public static String texto(String rolCopias) {
        return ADMIN.equals(rolCopias) ? "Administrador" : "Trabajador";
    }
}
