package mx.edu.utez.sij.oficialia.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.Acceso;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.ModuloSistema;
import mx.edu.utez.sij.nucleo.web.UsuarioVista;
import mx.edu.utez.sij.nucleo.web.Vistas;
import mx.edu.utez.sij.oficialia.model.Oficialia;
import mx.edu.utez.sij.oficialia.model.dao.DemandaDao;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Verificación de sesión y separación estricta entre el espacio de Superadministrador
 * y el espacio operativo de Personal de Oficialía de Partes.
 */
final class OficialiaAuth {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy · HH:mm", Locale.forLanguageTag("es-MX"));

    private OficialiaAuth() {
    }

    static UsuarioSesion exigirSesion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        UsuarioSesion usuario = Acceso.usuario(request);
        if (usuario == null) {
            Vistas.redirigir(request, response, "/login");
            return null;
        }
        if (!usuario.puedeEntrar(ModuloSistema.OFICIALIA)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        request.setAttribute("fechaHoraActual", LocalDateTime.now().format(FORMATO_FECHA));
        request.setAttribute("usuarioActual", new UsuarioVista(usuario.getNombre(), describirRol(usuario.getRol())));
        return usuario;
    }

    static UsuarioSesion exigirSuperAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        UsuarioSesion usuario = exigirSesion(request, response);
        if (usuario == null) {
            return null;
        }
        if (!usuario.isAdministradorGeneral()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return usuario;
    }

    static UsuarioSesion exigirOperativo(HttpServletRequest request, HttpServletResponse response) throws IOException {
        UsuarioSesion usuario = exigirSesion(request, response);
        if (usuario == null) {
            return null;
        }
        if (usuario.isAdministradorGeneral()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return usuario;
    }

    static Oficialia cargarContextoOperativo(HttpServletRequest request, UsuarioSesion usuario) {
        long idUsuario = usuario.getId() != null ? usuario.getId() : 0L;
        Oficialia oficialia = new DemandaDao().obtenerOficialiaPorUsuario(idUsuario);
        request.setAttribute("oficialiaAsignada", oficialia);
        return oficialia;
    }

    static String resolverClaveScope(UsuarioSesion usuario, Oficialia oficialia) {
        if (usuario.isAdministradorGeneral()) {
            return null;
        }
        return oficialia != null ? oficialia.getClave() : null;
    }

    private static String describirRol(String rol) {
        if (rol == null) {
            return "Oficialía de Partes";
        }
        return switch (rol) {
            case UsuarioSesion.ADMINISTRADOR_GENERAL -> "Administrador general";
            case "OFICIALIA_ADMIN" -> "Administrador de Oficialía";
            case "OFICIALIA_REVISOR" -> "Revisor de Oficialía";
            case "OFICIALIA_PERSONAL" -> "Personal de Oficialía de Partes";
            default -> "Oficialía de Partes";
        };
    }
}
