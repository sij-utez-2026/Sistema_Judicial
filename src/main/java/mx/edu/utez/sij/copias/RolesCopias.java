package mx.edu.utez.sij.copias;

import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;

import java.util.Collection;

/**
 * Quién puede operar Copias Certificadas, que es una sección de Oficialía de Partes
 * (docs/modulos/copias-certificadas.md, sección 3). Copias no tiene roles propios: usa los de Oficialía.
 *
 *   OFICIALIA_ADMIN    (administrador de Oficialía) → ADMIN
 *   OFICIALIA_PERSONAL (personal de Oficialía)       → PERSONAL
 *   SISTEMA_ADMIN      (si pertenece a user_Ofc)     → ADMIN
 *
 * Los dos perfiles usan las mismas pantallas; solo cambia el texto ("Administrador" o "Trabajador").
 * OFICIALIA_REVISOR no opera Copias.
 */
public final class RolesCopias {

    /** Perfil dentro de Copias: trabajador que captura, valida y entrega. */
    public static final String PERSONAL = "TRABAJADOR";

    /** Perfil dentro de Copias: administrador (mismas pantallas que el trabajador). */
    public static final String ADMIN = "ADMINISTRADOR";

    /** Roles de Oficialía de Partes (nombres de la tabla Rol en la base). */
    public static final String OFICIALIA_ADMIN = "OFICIALIA_ADMIN";
    public static final String OFICIALIA_PERSONAL = "OFICIALIA_PERSONAL";

    /** Tabla de usuarios requerida por las llaves foráneas de Copias ({@code user_Ofc}). */
    public static final String TABLA_USUARIOS_PERMITIDA = "user_Ofc";

    private RolesCopias() {
    }

    /**
     * Perfil dentro de Copias según los roles del usuario. Si tiene los dos, gana el de administrador.
     * Devuelve {@code null} si no puede entrar a Copias.
     */
    public static String rolEnCopias(Collection<String> roles) {
        if (roles == null) {
            return null;
        }
        boolean admin = false;
        boolean personal = false;
        for (String rol : roles) {
            String r = rol == null ? "" : rol.trim();
            if (r.equals(OFICIALIA_ADMIN) || UsuarioSesion.ADMINISTRADOR_GENERAL.equals(r)) {
                admin = true;
            } else if (r.equals(OFICIALIA_PERSONAL)) {
                personal = true;
            }
        }
        if (admin) {
            return ADMIN;
        }
        return personal ? PERSONAL : null;
    }

    /** "Administrador" o "Trabajador", para mostrar en pantalla. */
    public static String texto(String rolCopias) {
        return ADMIN.equals(rolCopias) ? "Administrador" : "Trabajador";
    }
}
