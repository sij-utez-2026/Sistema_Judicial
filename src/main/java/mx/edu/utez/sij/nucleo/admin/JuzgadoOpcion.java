package mx.edu.utez.sij.nucleo.admin;

/**
 * Juzgado activo para el &lt;select&gt; del administrador de Audiencias en /admin/usuarios (INTEGRADORES).
 * Sale del catálogo de Oficialía (juzgado_Ofc y distrito_Ofc). Record con métodos id() y texto():
 * en la JSP se leen como ${j.id()} y ${j.texto()}.
 */
public record JuzgadoOpcion(long id, String texto) {
}
