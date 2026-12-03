package mx.edu.utez.sij.nucleo.apariencia;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Entrega la imagen subida del menú lateral, del inicio de sesión o del favicon (INTEGRADORES).
 * URL: GET /apariencia/imagen?tipo=menu|login|favicon&v=... Ruta pública (la necesitan la pantalla de inicio de
 * sesión y el favicon de todas las páginas). Si no hay imagen subida, redirige a la de por omisión.
 */
@WebServlet("/apariencia/imagen")
public class ImagenAparienciaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String tipo = request.getParameter("tipo");
        Path archivo = AparienciaArchivos.archivoImagen(tipo);
        if (archivo == null) {
            String porOmision = "favicon".equals(tipo) ? Apariencia.ICONO_POR_OMISION : Apariencia.IMAGEN_POR_OMISION;
            response.sendRedirect(request.getContextPath() + porOmision);
            return;
        }
        byte[] bytes = Files.readAllBytes(archivo);
        TipoImagen tipoImagen = TipoImagen.detectar(bytes);
        if (tipoImagen == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType(tipoImagen.getContentType());
        response.setContentLength(bytes.length);
        // La URL cambia (?v=) cada vez que se guarda la apariencia: se puede guardar en caché un día
        response.setHeader("Cache-Control", "public, max-age=86400");
        response.setHeader("X-Content-Type-Options", "nosniff");
        // Un SVG puede traer scripts: si alguien lo abre directo en el navegador, no se ejecutan
        response.setHeader("Content-Security-Policy", "default-src 'none'; style-src 'unsafe-inline'; sandbox");
        response.getOutputStream().write(bytes);
    }
}
