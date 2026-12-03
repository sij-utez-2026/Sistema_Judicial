package mx.edu.utez.sij.copias.sesion;

import mx.edu.utez.sij.copias.RolesCopias;

/**
 * Quién está usando Copias en esta petición: su id (core_usuario), nombre y rol dentro de Copias.
 * Lo arma SesionCopias. Clase con getters para poder leerla desde las JSP.
 */
public class UsuarioCopias {

    private final Long id;
    private final String nombre;
    private final String rol;              // RolesCopias.PERSONAL, ADMIN o CONSULTA

    public UsuarioCopias(Long id, String nombre, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.rol = rol;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }

    public boolean isAdmin() {
        return RolesCopias.ADMIN.equals(rol);
    }

    /** El administrador general: solo consulta (no captura, valida, cobra ni entrega, y no ve la INE). */
    public boolean isSoloConsulta() {
        return RolesCopias.CONSULTA.equals(rol);
    }

    /** "Trabajador" o "Administrador". */
    public String getRolTexto() {
        return RolesCopias.texto(rol);
    }
}
