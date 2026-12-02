package mx.edu.utez.sij.copias.dao;

/**
 * Error técnico de acceso a MySQL en el módulo de Copias Certificadas.
 * Los DAO no ocultan errores de SQL (docs/ARQUITECTURA.md, sección 11): los envuelven en esta excepción
 * para que los servlets no atrapen SQLException y Tomcat muestre la página 500.
 */
public class BaseDatosCopiasException extends RuntimeException {

    public BaseDatosCopiasException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
