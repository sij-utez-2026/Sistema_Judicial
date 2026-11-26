package mx.edu.utez.sij.copias.temporal;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.copias.Copias;
import mx.edu.utez.sij.copias.sesion.UsuarioCopias;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;

/**
 * TEMPORAL: "Modo de prueba" del menú. Solo funciona cuando NO existe {@code usuarioSesion} del núcleo.
 * Con sesión real responde 403.
 */
@WebServlet("/copias/modo-prueba")
public class ModoPruebaServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (Copias.sesion().haySesionDelNucleo(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "El modo de prueba solo está disponible cuando no hay una sesión iniciada.");
            return;
        }
        try {
            UsuarioCopias usuario = Copias.sesion().elegirUsuarioDePrueba(request, Parametros.numero(request, "usuarioId"));
            FlashMessage.exito(request, "Modo de prueba: " + usuario.getNombre(),
                    "Entra como " + usuario.getRolTexto() + (usuario.isDeOficialia() ? " desde Oficialía de Partes." : " de Copias."));
            Vistas.redirigir(request, response, "/copias");
        } catch (ReglaNegocioException e) {
            FlashMessage.error(request, e.getMessage());
            Vistas.redirigir(request, response, "/copias");
        }
    }
}
