package mx.edu.utez.sij.nucleo.acceso;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.ModuloSistema;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;

import java.io.IOException;

/**
 * Cambiar contraseña con la sesión iniciada (INTEGRADORES): actual, nueva y confirmación.
 * URL: GET /cuenta/password?modulo=peritajes (formulario) · POST /cuenta/password (guardar). Cualquier usuario con sesión.
 * Vista: WEB-INF/jsp/nucleo/password.jsp
 *
 * La pantalla se muestra DENTRO del módulo en el que estaba el usuario (mismo menú lateral, encabezado y rol):
 * el enlace del layout manda ?modulo=<prefijo>. Si no llega, se usa el módulo de su rol; el administrador
 * general sin módulo ve el menú del núcleo, como en sus demás pantallas.
 */
@WebServlet("/cuenta/password")
public class CuentaPasswordServlet extends HttpServlet {

    private final AccesoDao dao = new AccesoDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        mostrar(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String error = dao.cambiarContrasena(Acceso.usuario(request), Parametros.crudo(request, "actual"),
                Parametros.crudo(request, "nueva"), Parametros.crudo(request, "confirmacion"));
        if (error == null) {
            FlashMessage.exito(request, "Contraseña actualizada", "Use la nueva contraseña la próxima vez que inicie sesión.");
            ModuloSistema modulo = moduloDeLaPantalla(request);
            Vistas.redirigir(request, response, modulo == null ? "/" : "/" + modulo.getPrefijo());
            return;
        }
        // Las contraseñas nunca se regresan al formulario
        request.setAttribute("error", error);
        mostrar(request, response);
    }

    private void mostrar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ModuloSistema modulo = moduloDeLaPantalla(request);
        request.setAttribute("moduloCuenta", modulo == null ? null : modulo.getPrefijo());
        Vistas.mostrar(request, response, "nucleo/password");
    }

    // El módulo que pidió la pantalla (?modulo=), solo si el usuario puede entrar a él; si no, el de su rol
    private ModuloSistema moduloDeLaPantalla(HttpServletRequest request) {
        UsuarioSesion usuario = Acceso.usuario(request);
        if (usuario == null) {
            return null;
        }
        String prefijo = Parametros.texto(request, "modulo");
        for (ModuloSistema modulo : ModuloSistema.values()) {
            if (modulo.getPrefijo().equals(prefijo) && usuario.puedeEntrar(modulo)) {
                return modulo;
            }
        }
        return usuario.getModulo();
    }
}
