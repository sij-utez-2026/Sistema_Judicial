package mx.edu.utez.sij.copias.controller;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.copias.Copias;
import mx.edu.utez.sij.copias.sesion.UsuarioCopias;
import mx.edu.utez.sij.nucleo.web.UsuarioVista;

import java.io.IOException;
import java.util.List;

/**
 * Datos comunes para todas las pantallas de Copias Certificadas (sección de Oficialía de Partes).
 * - {@code usuarioCopias}: quién opera Copias (desde {@code usuarioSesion} del núcleo o, solo sin sesión real, modo de prueba).
 * - {@code modoPruebaActivo} / {@code usuariosDePrueba}: solo activos cuando NO hay {@code usuarioSesion}.
 *
 * El menú y el nombre del usuario son los de Oficialía (layout con modulo="oficialia").
 * No revisa permisos ni CSRF (eso lo hacen {@code FiltroNucleo} y {@code AccesoTemporal}).
 */
@WebFilter("/copias/*")
public class FiltroCopias extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
            throws IOException, ServletException {
        boolean haySesionReal = Copias.sesion().haySesionDelNucleo(request);
        UsuarioCopias usuario = Copias.sesion().usuario(request);
        List<UsuarioCopias> usuariosDePrueba = haySesionReal ? List.of() : Copias.sesion().usuariosDePrueba();

        request.setAttribute("usuarioCopias", usuario);
        request.setAttribute("modoPruebaActivo", !haySesionReal && !usuariosDePrueba.isEmpty());
        request.setAttribute("usuariosDePrueba", usuariosDePrueba);
        // Solo en modo de prueba: con sesión real, FiltroNucleo ya puso el nombre y el rol del menú lateral
        if (usuario != null && !haySesionReal) {
            request.setAttribute("usuarioActual", new UsuarioVista(usuario.getNombre(), usuario.getRolTexto()));
        }
        cadena.doFilter(request, response);
    }
}
