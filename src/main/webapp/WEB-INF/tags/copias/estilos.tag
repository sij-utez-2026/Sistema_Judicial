<%@ tag description="CSS de Copias Certificadas (EQUIPO 5)" pageEncoding="UTF-8" %>
<%--
  Va en el atributo "estilos" de <t:layout> en TODAS las pantallas de Copias:

    <jsp:attribute name="estilos"><cop:estilos/></jsp:attribute>

  Carga recursos/copias/css/copias.css con la paleta institucional fija del módulo
  (Bosque #35483B, Tierra #76513D, Bugambilia #651747, Dorado #B49A5A, Piedra #B8B0A1, Caña #D8C39A),
  sin tocar estilos.css del núcleo.
--%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<link rel="stylesheet" href="<c:url value='/recursos/copias/css/copias.css?v=6'/>">
