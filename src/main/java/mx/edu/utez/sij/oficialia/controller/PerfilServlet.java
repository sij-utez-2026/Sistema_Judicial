package mx.edu.utez.sij.oficialia.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;
import mx.edu.utez.sij.oficialia.model.Usuario;
import mx.edu.utez.sij.oficialia.model.dao.UsuarioDao;

import java.io.IOException;

@WebServlet("/oficialia/perfil")
public class PerfilServlet extends HttpServlet {

    private final UsuarioDao usuarioDao = new UsuarioDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirOperativo(request, response);
        if (usuario == null) {
            return;
        }
        OficialiaAuth.cargarContextoOperativo(request, usuario);

        Usuario perfil = usuario.getId() != null ? usuarioDao.buscarPorId(usuario.getId()) : null;
        if (perfil == null) {
            perfil = new Usuario();
            perfil.setNombre(usuario.getNombre());
            perfil.setCorreo(usuario.getCorreo());
            perfil.setRol(usuario.getRol());
        }
        request.setAttribute("perfilUsuario", perfil);
        Vistas.mostrar(request, response, "oficialia/perfil");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirOperativo(request, response);
        if (usuario == null) {
            return;
        }
        if (usuario.getId() == null) {
            FlashMessage.error(request, "No se pudo identificar el usuario actual.");
            Vistas.redirigir(request, response, "/oficialia/perfil");
            return;
        }

        String nombre = Parametros.texto(request, "nombre");
        String apellidoPaterno = Parametros.texto(request, "apellidoPaterno");
        String apellidoMaterno = Parametros.texto(request, "apellidoMaterno");

        String error = usuarioDao.actualizarNombre(usuario.getId(), nombre, apellidoPaterno, apellidoMaterno);
        if (error != null) {
            FlashMessage.error(request, error);
        } else {
            FlashMessage.exito(request, "Perfil actualizado", "Tus datos personales se guardaron correctamente.");
        }
        Vistas.redirigir(request, response, "/oficialia/perfil");
    }
}
