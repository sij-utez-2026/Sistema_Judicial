package mx.edu.utez.sij.nucleo.apariencia;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;
import java.io.InputStream;

/**
 * Configuración visual del sistema (INTEGRADORES): color primario, color secundario e imágenes del menú lateral,
 * del inicio de sesión y del favicon (ícono de la pestaña). Se aplica a todo el sistema y a todos los usuarios.
 * URL: GET /admin/apariencia (formulario) · POST /admin/apariencia (guardar). Solo el administrador general
 * (lo revisa FiltroNucleo para todo /admin/**).
 * Vista: WEB-INF/jsp/nucleo/admin/apariencia.jsp
 */
@WebServlet("/admin/apariencia")
@MultipartConfig(maxFileSize = AparienciaArchivos.MAXIMO_BYTES, maxRequestSize = 4 * AparienciaArchivos.MAXIMO_BYTES)
public class AparienciaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        mostrar(request, response, AparienciaArchivos.actual().getColorPrimario(),
                AparienciaArchivos.actual().getColorSecundario());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // "Restaurar todo": colores e imágenes por omisión
        if (Parametros.booleano(request, "restaurar")) {
            AparienciaArchivos.guardar(Apariencia.PRIMARIO_POR_OMISION, Apariencia.SECUNDARIO_POR_OMISION,
                    null, true, null, true, null, true);
            FlashMessage.exito(request, "Apariencia restaurada", "Se usan otra vez los colores y el emblema originales.");
            Vistas.redirigir(request, response, "/admin/apariencia");
            return;
        }

        String primario = Parametros.texto(request, "colorPrimario");
        String secundario = Parametros.texto(request, "colorSecundario");
        String error = null;
        if (!Apariencia.esColorValido(primario) || !Apariencia.esColorValido(secundario)) {
            error = "Elija un color primario y un color secundario válidos";
        }

        AparienciaArchivos.ImagenSubida menu = null;
        AparienciaArchivos.ImagenSubida login = null;
        AparienciaArchivos.ImagenSubida favicon = null;
        if (error == null) {
            try {
                menu = leerImagen(request.getPart("imagenMenu"));
                login = leerImagen(request.getPart("imagenLogin"));
                favicon = leerImagen(request.getPart("imagenFavicon"));
            } catch (IllegalArgumentException e) {
                error = e.getMessage();
            }
        }
        if (error != null) {
            request.setAttribute("error", error);
            mostrar(request, response, primario, secundario);
            return;
        }

        AparienciaArchivos.guardar(primario, secundario,
                menu, Parametros.booleano(request, "quitarMenu"),
                login, Parametros.booleano(request, "quitarLogin"),
                favicon, Parametros.booleano(request, "quitarFavicon"));
        FlashMessage.exito(request, "Apariencia guardada", "Los cambios ya se ven en todo el sistema.");
        Vistas.redirigir(request, response, "/admin/apariencia");
    }

    // null si no se eligió archivo. Si el archivo no es una imagen aceptada, IllegalArgumentException con el motivo.
    private AparienciaArchivos.ImagenSubida leerImagen(Part parte) throws IOException {
        if (parte == null || parte.getSize() == 0) {
            return null;
        }
        if (parte.getSize() > AparienciaArchivos.MAXIMO_BYTES) {
            throw new IllegalArgumentException("Cada imagen debe pesar máximo 2 MB");
        }
        byte[] bytes;
        try (InputStream in = parte.getInputStream()) {
            bytes = in.readAllBytes();
        }
        TipoImagen tipo = TipoImagen.detectar(bytes);
        if (tipo == null) {
            throw new IllegalArgumentException("El archivo " + parte.getSubmittedFileName()
                    + " no es una imagen PNG, JPG, WEBP o SVG");
        }
        return new AparienciaArchivos.ImagenSubida(tipo, bytes);
    }

    private void mostrar(HttpServletRequest request, HttpServletResponse response, String primario, String secundario)
            throws ServletException, IOException {
        request.setAttribute("colorPrimario", Apariencia.esColorValido(primario) ? primario : Apariencia.PRIMARIO_POR_OMISION);
        request.setAttribute("colorSecundario", Apariencia.esColorValido(secundario) ? secundario : Apariencia.SECUNDARIO_POR_OMISION);
        request.setAttribute("primarioPorOmision", Apariencia.PRIMARIO_POR_OMISION);
        request.setAttribute("secundarioPorOmision", Apariencia.SECUNDARIO_POR_OMISION);
        request.setAttribute("tiposAceptados", AparienciaArchivos.TIPOS_ACEPTADOS);
        request.setAttribute("carpetaApariencia", AparienciaArchivos.carpeta().toString());
        Vistas.mostrar(request, response, "nucleo/admin/apariencia");
    }
}
