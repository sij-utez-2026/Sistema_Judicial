package mx.edu.utez.sij.nucleo.admin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Los roles del sistema y la tabla de usuarios donde vive cada uno (docs/ARQUITECTURA.md 7.2). INTEGRADORES.
 * Lo usa la administración de usuarios del administrador general (/admin/usuarios).
 *
 * El administrador general solo registra y edita ADMINISTRADORES (docs/ARQUITECTURA.md 7.3): otros administradores
 * generales y el administrador de cada módulo. Al resto de los usuarios (personal, abogados, peritos, magistrados)
 * los da de alta el administrador de su módulo; en /admin/usuarios el administrador general solo los consulta.
 * OFICIALIA_ADMIN se registra junto con su oficialía (Oficialía de Partes → Oficialías de Partes).
 *
 * Copias Certificadas es una sección de Oficialía de Partes y no tiene roles propios: la usan
 * OFICIALIA_ADMIN y OFICIALIA_PERSONAL (y el administrador general).
 *
 * El nombre del enum es el texto del rol en la tabla Rol (por ejemplo PERITAJES_PERITO).
 */
public enum RolSistema {

    SISTEMA_ADMIN("user_Ofc", "Administrador general", "Sistema"),
    OFICIALIA_ADMIN("user_Ofc", "Administrador de Oficialía", "Oficialía de Partes"),
    OFICIALIA_PERSONAL("user_Ofc", "Personal de Oficialía de Partes", "Oficialía de Partes"),
    OFICIALIA_REVISOR("user_Ofc", "Revisor de Oficialía", "Oficialía de Partes"),
    AUDIENCIAS_ADMIN("user_Aud", "Administrador de Audiencias", "Audiencias"),
    AUDIENCIAS_ABOGADO("user_Aud", "Abogado de audiencia", "Audiencias"),
    PERITAJES_ADMIN("user_Per", "Administrador de Peritajes", "Peritajes"),
    PERITAJES_PERITO("user_Per", "Perito Judicial", "Peritajes"),
    SEGUNDA_ADMIN("user_Seg", "Administrador de Segunda Instancia", "Segunda Instancia"),
    SEGUNDA_MAGISTRADO("user_Seg", "Magistrado", "Segunda Instancia");

    /** Las cuatro tablas de usuarios, en el orden en que se muestran. */
    public static final List<String> TABLAS = List.of("user_Ofc", "user_Aud", "user_Per", "user_Seg");

    private final String tabla;
    private final String texto;
    private final String grupo;

    RolSistema(String tabla, String texto, String grupo) {
        this.tabla = tabla;
        this.texto = texto;
        this.grupo = grupo;
    }

    /** El rol con ese nombre (PERITAJES_PERITO), o null si no es uno de los diez. */
    public static RolSistema deTexto(String rol) {
        if (rol == null) {
            return null;
        }
        for (RolSistema r : values()) {
            if (r.name().equals(rol.trim())) {
                return r;
            }
        }
        return null;
    }

    /** Roles agrupados para el &lt;select&gt; con &lt;optgroup&gt;. tabla != null = solo los de esa tabla. */
    public static Map<String, List<RolSistema>> agrupados(String tabla) {
        Map<String, List<RolSistema>> grupos = new LinkedHashMap<>();
        for (RolSistema r : values()) {
            if (tabla == null || r.tabla.equals(tabla)) {
                grupos.computeIfAbsent(r.grupo, g -> new ArrayList<>()).add(r);
            }
        }
        return grupos;
    }

    /** Roles que el administrador general registra en /admin/usuarios, agrupados para el &lt;select&gt;. */
    public static Map<String, List<RolSistema>> registrables() {
        Map<String, List<RolSistema>> grupos = new LinkedHashMap<>();
        for (RolSistema r : values()) {
            if (r.isRegistrableEnUsuarios()) {
                grupos.computeIfAbsent(r.grupo, g -> new ArrayList<>()).add(r);
            }
        }
        return grupos;
    }

    /** true si es una de las cuatro tablas de usuarios (se usa antes de escribirla en el SQL). */
    public static boolean esTablaValida(String tabla) {
        // List.of(...).contains(null) lanza NullPointerException: se revisa antes
        return tabla != null && TABLAS.contains(tabla);
    }

    // Para la JSP: ${rol.nombre} es el valor del <option>
    public String getNombre() {
        return name();
    }

    public String getTabla() {
        return tabla;
    }

    public String getTexto() {
        return texto;
    }

    public String getGrupo() {
        return grupo;
    }

    /** El administrador general o el de un módulo: los únicos que el administrador general edita y da de baja. */
    public boolean isAdministrador() {
        return this == SISTEMA_ADMIN || this == OFICIALIA_ADMIN || this == AUDIENCIAS_ADMIN
                || this == PERITAJES_ADMIN || this == SEGUNDA_ADMIN;
    }

    /**
     * El administrador de Audiencias administra las mesas de UN juzgado (user_Aud.clave_juzgado): al registrarlo
     * o editarlo hay que elegir su juzgado.
     */
    public boolean isRequiereJuzgado() {
        return this == AUDIENCIAS_ADMIN;
    }

    /**
     * Los que se registran en /admin/usuarios: los administradores, menos OFICIALIA_ADMIN, que se registra junto
     * con su oficialía para quedar ligado a ella (oficialia_personal_Ofc).
     */
    public boolean isRegistrableEnUsuarios() {
        return isAdministrador() && this != OFICIALIA_ADMIN;
    }
}
