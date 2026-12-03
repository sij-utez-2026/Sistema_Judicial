package mx.edu.utez.sij.copias.temporal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.copias.RolesCopias;
import mx.edu.utez.sij.copias.sesion.SesionCopias;
import mx.edu.utez.sij.copias.sesion.UsuarioCopias;

import java.io.IOException;

/**
 * Revisa el permiso dentro de Copias Certificadas (sección de Oficialía de Partes) y valida que la cuenta en sesión
 * pertenezca a {@code user_Ofc} (FK requerida por las tablas {@code *_Cop}).
 *
 * Si el usuario pertenece a otra tabla ({@code user_Per}, {@code user_Aud}, {@code user_Seg}) o no tiene
 * un rol autorizado, responde 403 con un mensaje claro y devuelve {@code null} (el servlet debe hacer {@code return}).
 */
public class AccesoTemporal {

    public static final String MENSAJE_TABLA_NO_PERMITIDA =
            "Solo usuarios registrados en Oficialía de Partes (user_Ofc) pueden operar Copias Certificadas.";
    public static final String MENSAJE_SOLO_CONSULTA =
            "El administrador general solo consulta Copias Certificadas: no captura, valida, cobra ni entrega solicitudes.";
    public static final String MENSAJE_SIN_PERMISO =
            "Su cuenta no tiene un rol autorizado para operar Copias Certificadas.";

    private final SesionCopias sesion;

    public AccesoTemporal(SesionCopias sesion) {
        this.sesion = sesion;
    }

    /**
     * Exige que el usuario pueda entrar a Copias Certificadas para ver: {@code OFICIALIA_PERSONAL},
     * {@code OFICIALIA_ADMIN} o {@code SISTEMA_ADMIN} (este solo consulta), con su cuenta en {@code user_Ofc}.
     * Para cambiar algo o ver la INE se usa {@link #exigirOperacion}.
     */
    public UsuarioCopias exigirAcceso(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (sesion.esTablaNoPermitida(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, MENSAJE_TABLA_NO_PERMITIDA);
            return null;
        }
        UsuarioCopias usuario = sesion.usuario(request);
        if (usuario == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, MENSAJE_SIN_PERMISO);
            return null;
        }
        return usuario;
    }

    /**
     * Para lo que cambia algo o muestra datos sensibles (capturar, validar, ver la INE, cobrar, entregar, avisar):
     * el personal de Oficialía. El administrador general (solo consulta) recibe 403.
     */
    public UsuarioCopias exigirOperacion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        UsuarioCopias usuario = exigirAcceso(request, response);
        if (usuario == null) {
            return null;
        }
        if (usuario.isSoloConsulta()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, MENSAJE_SOLO_CONSULTA);
            return null;
        }
        return usuario;
    }

    /** El usuario si pertenece a {@code user_Ofc} (si hay sesión real) y tiene el rol exacto; si no, 403 y {@code null}. */
    public UsuarioCopias exigirRol(HttpServletRequest request, HttpServletResponse response, String rol) throws IOException {
        if (sesion.esTablaNoPermitida(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, MENSAJE_TABLA_NO_PERMITIDA);
            return null;
        }
        UsuarioCopias usuario = sesion.usuario(request);
        if (usuario == null || !rol.equals(usuario.getRol())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, MENSAJE_SIN_PERMISO);
            return null;
        }
        return usuario;
    }
}
