package mx.edu.utez.sij.audiencias.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;

import java.io.IOException;

/**
 * Permiso para las pantallas de CONSULTA de la administración de Audiencias (inicio, mesas, abogados,
 * audiencias recibidas y bitácora): el AUDIENCIAS_ADMIN y, solo para ver, el administrador general
 * (docs/ARQUITECTURA.md 7.3). Registrar, editar y cambiar estado (doPost) siguen siendo solo del
 * AUDIENCIAS_ADMIN, y las pantallas del abogado (audiencias, actas, expediente) no las ve el administrador general.
 */
final class AudienciasPermisos {

    private AudienciasPermisos() {
    }

    static boolean esAdminAudiencias(UsuarioSesion usuario) {
        return usuario != null && "user_Aud".equals(usuario.getTabla()) && "AUDIENCIAS_ADMIN".equals(usuario.getRol());
    }

    /** true si puede ver la administración del módulo; si no, manda a /login o responde 403. */
    static boolean verificarConsulta(HttpServletRequest request, HttpServletResponse response) throws IOException {
        UsuarioSesion usuario = Acceso.usuario(request);
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (!esAdminAudiencias(usuario) && !usuario.isAdministradorGeneral()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}
