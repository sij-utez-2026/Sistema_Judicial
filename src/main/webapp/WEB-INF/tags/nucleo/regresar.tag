<%@ tag description="Botón para regresar a la pantalla anterior" pageEncoding="UTF-8" %>
<%--
    <n:regresar url="/peritajes/casos"/>
    <n:regresar url="/peritajes/peritos" texto="Regresar al catálogo"/>

  url   : pantalla a la que regresa (sin el contexto /sij; se arma con c:url). Obligatorio.
  texto : opcional (por omisión "Regresar").
  Va arriba del encabezado, después de <n:migas>.
  Si la página anterior del navegador es esa misma pantalla (por ejemplo la lista con filtros o en la página 3),
  comun.js regresa con el historial del navegador y se conservan los filtros. Si no, abre la url.
  Sin JavaScript funciona como un enlace normal.
--%>
<%@ attribute name="url" required="true" %>
<%@ attribute name="texto" required="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="mb-2">
    <a class="btn btn-sm btn-sij-secundario" href="<c:url value='${url}'/>" data-regresar>
        &larr; <c:out value="${empty texto ? 'Regresar' : texto}"/>
    </a>
</div>
