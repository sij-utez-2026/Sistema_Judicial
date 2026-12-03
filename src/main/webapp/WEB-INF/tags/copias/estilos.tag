<%@ tag description="CSS de Copias Certificadas (sección de Oficialía de Partes)" pageEncoding="UTF-8" %>
<%--
  Va en el atributo "estilos" de <t:layout> en TODAS las pantallas de Copias:

    <jsp:attribute name="estilos"><cop:estilos/></jsp:attribute>

  Carga recursos/copias/css/copias.css (solo clases cop-). Los colores son los del núcleo,
  los mismos de todo el sistema.
--%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<link rel="stylesheet" href="<c:url value='/recursos/copias/css/copias.css?v=7'/>">
