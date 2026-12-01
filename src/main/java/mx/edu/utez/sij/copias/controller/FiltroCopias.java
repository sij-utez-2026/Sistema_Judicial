package mx.edu.utez.sij.copias.controller;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.copias.Copias;
import mx.edu.utez.sij.copias.RolesCopias;
import mx.edu.utez.sij.copias.sesion.UsuarioCopias;
import mx.edu.utez.sij.nucleo.web.UsuarioVista;

import java.io.IOException;
import java.util.List;

/**
 * Datos comunes para todas las pantallas de Copias Certificadas.
 * - {@code usuarioCopias}: quién opera Copias (desde {@code usuarioSesion} del núcleo o, solo sin sesión real, modo de prueba).
 * - {@code inicioOficialia}: destino de "Volver a Oficialía" cuando el rol proviene de Oficialía de Partes.
 * - {@code modoPruebaActivo} / {@code usuariosDePrueba}: solo activos cuando NO hay {@code usuarioSesion}.
 *
 * Los colores del módulo ahora son fijos en {@code recursos/copias/css/copias.css}.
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
        request.setAttribute("inicioOficialia", RolesCopias.INICIO_OFICIALIA);
        request.setAttribute("modoPruebaActivo", !haySesionReal && !usuariosDePrueba.isEmpty());
        request.setAttribute("usuariosDePrueba", usuariosDePrueba);
        if (usuario != null) {
            request.setAttribute("usuarioActual", new UsuarioVista(usuario.getNombre(), usuario.getRolTexto()));
        }
        cadena.doFilter(request, response);
    }
}
