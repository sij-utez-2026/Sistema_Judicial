package mx.edu.utez.sij.nucleo.admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Un usuario de cualquier módulo, para la administración de usuarios del administrador general (INTEGRADORES).
 * Sirve para el formulario (con las validaciones) y para la lista.
 * tabla + id identifican al usuario (cada módulo tiene su propia tabla user_* con su propio id).
 * Solo datos base: los datos propios de cada módulo (especialidades del perito, cédula del abogado...)
 * se capturan en cada módulo.
 */
public class UsuarioSistema {

    private String tabla;
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "El nombre no debe pasar de 50 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido paterno es obligatorio")
    @Size(max = 50, message = "El apellido paterno no debe pasar de 50 caracteres")
    private String apellidoPaterno;

    @Size(max = 50, message = "El apellido materno no debe pasar de 50 caracteres")
    private String apellidoMaterno;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 150, message = "El correo no debe pasar de 150 caracteres")
    private String correo;

    @NotBlank(message = "Seleccione el tipo de usuario")
    private String rol;

    private boolean activo = true;

    // Solo el administrador de Audiencias: su juzgado (user_Aud.clave_juzgado). Lo revisa UsuarioSistemaDao.
    private Long idJuzgado;

    public String getNombreCompleto() {
        String completo = (nombre == null ? "" : nombre) + " " + (apellidoPaterno == null ? "" : apellidoPaterno);
        if (apellidoMaterno != null && !apellidoMaterno.isBlank()) {
            completo += " " + apellidoMaterno;
        }
        return completo.trim();
    }

    // "Perito" en lugar de PERITAJES_PERITO; si el rol no es de los diez, el texto tal cual
    public String getRolTexto() {
        RolSistema r = RolSistema.deTexto(rol);
        return r == null ? rol : r.getTexto();
    }

    // "Peritajes", "Oficialía de Partes"...
    public String getModuloTexto() {
        RolSistema r = RolSistema.deTexto(rol);
        return r == null ? "" : r.getGrupo();
    }

    // true si su tipo de usuario necesita un juzgado (administrador de Audiencias)
    public boolean isRequiereJuzgado() {
        RolSistema r = RolSistema.deTexto(rol);
        return r != null && r.isRequiereJuzgado();
    }

    public Long getIdJuzgado() {
        return idJuzgado;
    }

    public void setIdJuzgado(Long idJuzgado) {
        this.idJuzgado = idJuzgado;
    }

    // true si es administrador (general o de un módulo): el administrador general solo edita y da de baja a estos
    public boolean isAdministrador() {
        RolSistema r = RolSistema.deTexto(rol);
        return r != null && r.isAdministrador();
    }

    public String getTabla() {
        return tabla;
    }

    public void setTabla(String tabla) {
        this.tabla = tabla;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
