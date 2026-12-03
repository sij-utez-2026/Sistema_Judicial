package mx.edu.utez.sij.segunda.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.segunda.Segunda;

import java.io.IOException;

/**
 * Permisos finos del módulo, usando exclusivamente la sesión del núcleo.
 * - SEGUNDA_ADMIN: administra salas, magistrados, recepción y reasignación de tocas (esAdmin).
 * - SEGUNDA_MAGISTRADO: sus tocas, ponencias y resoluciones (esMagistrado).
 * - Administrador general (SISTEMA_ADMIN): SOLO CONSULTA tocas, salas, magistrados, distritos, agenda y bitácora
 *   (puedeConsultar). No registra ni edita nada y no ve ponencias, resoluciones, documentos ni el expediente
 *   completo de la toca (docs/ARQUITECTURA.md 7.3).
 */
public final class SegundaPermisos {
    private SegundaPermisos() { }

    public static final String MENSAJE_SOLO_CONSULTA =
            "El administrador general solo consulta Segunda Instancia: no ve ponencias, resoluciones ni documentos";

    public static boolean esAdmin(UsuarioSesion usuario) {
        return usuario != null && "SEGUNDA_ADMIN".equals(usuario.getRol());
    }

    public static boolean esAdministradorGeneral(UsuarioSesion usuario) {
        return usuario != null && usuario.isAdministradorGeneral();
    }

    /** Ver salas, magistrados, distritos y bitácora: el administrador de Segunda y el administrador general. */
    public static boolean puedeConsultar(UsuarioSesion usuario) {
        return esAdmin(usuario) || esAdministradorGeneral(usuario);
    }

    public static boolean esMagistrado(UsuarioSesion usuario) {
        return usuario != null && "SEGUNDA_MAGISTRADO".equals(usuario.getRol());
    }

    /** Para las pantallas de solo lectura de administración (listas y detalles de salas, magistrados y bitácora). */
    public static boolean requiereConsulta(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (puedeConsultar(Segunda.usuarioActual(request))) return true;
        response.sendError(HttpServletResponse.SC_FORBIDDEN,
                "Consulta exclusiva de administración de Segunda Instancia");
        return false;
    }

    /** Para ponencias, resoluciones, documentos y el expediente de la toca: el administrador general no los ve. */
    public static boolean bloqueaAdministradorGeneral(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!esAdministradorGeneral(Segunda.usuarioActual(request))) return false;
        response.sendError(HttpServletResponse.SC_FORBIDDEN, MENSAJE_SOLO_CONSULTA);
        return true;
    }

    public static boolean requiereAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (esAdmin(Segunda.usuarioActual(request))) return true;
        response.sendError(HttpServletResponse.SC_FORBIDDEN,
                "Operación exclusiva de administración de Segunda Instancia");
        return false;
    }
}
