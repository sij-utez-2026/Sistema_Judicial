package mx.edu.utez.sij.copias.sesion;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.sij.copias.RolesCopias;
import mx.edu.utez.sij.copias.temporal.ReglaNegocioException;
import mx.edu.utez.sij.copias.temporal.UsuarioServiceTemporal;
import mx.edu.utez.sij.copias.temporal.UsuarioServiceTemporal.Usuario;
import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;

import java.util.ArrayList;
import java.util.List;

/**
 * ÚNICO lugar donde Copias decide quién está usando el módulo:
 *
 * 1. Sesión real del núcleo: lee el atributo {@code "usuarioSesion"} ({@link UsuarioSesion}) y traduce su rol
 *    con {@link RolesCopias#rolEnCopias}. Solo se aceptan cuentas de la tabla {@code user_Ofc} porque las
 *    llaves foráneas de {@code solicitud_copia_Cop}, {@code revision_solicitud_Cop} y {@code tarifa_Cop}
 *    apuntan a {@code user_Ofc(id_usuario)}.
 * 2. TEMPORAL — "Modo de prueba": solo funciona cuando NO existe {@code usuarioSesion} (pruebas unitarias o
 *    entornos sin filtro del núcleo). Si hay sesión real, se oculta y no se usa como respaldo.
 *
 * Copias nunca escribe ni borra atributos de sesión de otros módulos: los suyos empiezan con {@code "copias."}.
 */
public class SesionCopias {

    public static final String ATRIBUTO_USUARIO_SESION = "usuarioSesion";
    static final String ATRIBUTO_USUARIO_PRUEBA = "copias.usuarioPruebaId";

    private final UsuarioServiceTemporal usuarios;

    public SesionCopias(UsuarioServiceTemporal usuarios) {
        this.usuarios = usuarios;
    }

    /** Quién usa Copias en esta petición, o {@code null} si no tiene permiso o su cuenta no es de {@code user_Ofc}. */
    public UsuarioCopias usuario(HttpServletRequest request) {
        if (haySesionDelNucleo(request)) {
            return delNucleo(request);
        }
        return delModoPrueba(request);
    }

    public boolean esAdmin(HttpServletRequest request) {
        UsuarioCopias usuario = usuario(request);
        return usuario != null && usuario.isAdmin();
    }

    /** Devuelve el {@link UsuarioSesion} del núcleo si existe en la sesión o petición; {@code null} si no hay login real. */
    public UsuarioSesion sesionDelNucleo(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        HttpSession sesion = request.getSession(false);
        if (sesion != null && sesion.getAttribute(ATRIBUTO_USUARIO_SESION) instanceof UsuarioSesion us) {
            return us;
        }
        return Acceso.usuario(request);
    }

    /** {@code true} si existe una sesión real del núcleo ({@code usuarioSesion}). */
    public boolean haySesionDelNucleo(HttpServletRequest request) {
        return sesionDelNucleo(request) != null;
    }

    /** {@code true} si la sesión real existe pero pertenece a una tabla distinta de {@code user_Ofc}. */
    public boolean esTablaNoPermitida(HttpServletRequest request) {
        UsuarioSesion us = sesionDelNucleo(request);
        return us != null && !RolesCopias.TABLA_USUARIOS_PERMITIDA.equals(us.getTabla());
    }

    // ===== 1. Login del núcleo =====

    private UsuarioCopias delNucleo(HttpServletRequest request) {
        UsuarioSesion us = sesionDelNucleo(request);
        if (us == null) {
            return null;
        }
        if (!RolesCopias.TABLA_USUARIOS_PERMITIDA.equals(us.getTabla())) {
            return null;
        }
        List<String> roles = us.getRol() == null ? List.of() : List.of(us.getRol());
        return crear(us.getId(), us.getNombre(), roles);
    }

    /** Arma el usuario de Copias a partir de los datos de la cuenta (o {@code null} si no tiene rol de Copias). */
    static UsuarioCopias crear(Long id, String nombre, List<String> roles) {
        String rol = RolesCopias.rolEnCopias(roles);
        if (rol == null) {
            return null;
        }
        return new UsuarioCopias(id, nombre, rol, RolesCopias.vieneDeOficialia(roles));
    }

    // ===== 2. TEMPORAL: Modo de prueba (solo sin usuarioSesion) =====

    /** Usuarios activos que pueden entrar a Copias, para el selector del "Modo de prueba". */
    public List<UsuarioCopias> usuariosDePrueba() {
        List<UsuarioCopias> lista = new ArrayList<>();
        for (Usuario cuenta : usuarios.todos()) {
            UsuarioCopias usuario = cuenta.isActivo() ? crear(cuenta) : null;
            if (usuario != null) {
                lista.add(usuario);
            }
        }
        return lista;
    }

    /** Guarda en la sesión a quién se eligió. Solo funciona sin sesión real del núcleo. */
    public UsuarioCopias elegirUsuarioDePrueba(HttpServletRequest request, Long id) {
        if (haySesionDelNucleo(request)) {
            throw new ReglaNegocioException("El modo de prueba no está disponible cuando hay una sesión iniciada");
        }
        UsuarioCopias usuario = id == null ? null : usuarios.buscar(id)
                .filter(Usuario::isActivo)
                .map(SesionCopias::crear)
                .orElse(null);
        if (usuario == null) {
            throw new ReglaNegocioException("Ese usuario no puede entrar a Copias");
        }
        request.getSession().setAttribute(ATRIBUTO_USUARIO_PRUEBA, usuario.getId());
        return usuario;
    }

    private UsuarioCopias delModoPrueba(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        Object id = sesion == null ? null : sesion.getAttribute(ATRIBUTO_USUARIO_PRUEBA);
        if (id instanceof Long elegido) {
            UsuarioCopias usuario = usuarios.buscar(elegido).filter(Usuario::isActivo).map(SesionCopias::crear).orElse(null);
            if (usuario != null) {
                return usuario;
            }
        }
        // Si no se eligió a nadie (o lo desactivaron): el primer trabajador activo
        return usuariosDePrueba().stream().filter(u -> !u.isAdmin()).findFirst().orElse(null);
    }

    private static UsuarioCopias crear(Usuario cuenta) {
        return crear(cuenta.getId(), cuenta.getNombre(), new ArrayList<>(cuenta.getRoles()));
    }
}
