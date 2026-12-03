<%@ tag description="Emblema institucional del menú lateral o del inicio de sesión" pageEncoding="UTF-8" %>
<%--
    <n:emblema donde="menu"/>    → menú lateral (layout.tag)
    <n:emblema donde="login"/>   → inicio de sesión y recuperación (layout-acceso.tag)

  La imagen de cada lugar la sube el administrador general en "Apariencia del sistema" (/admin/apariencia).
  Si no ha subido ninguna, se usa la de por omisión: src/main/webapp/recursos/nucleo/img/emblema.png
  (para cambiar esa sin usar la pantalla, reemplazar ese archivo con el mismo nombre).
  "apariencia" lo pone FiltroNucleo en cada petición. La imagen se ajusta sin deformarse (object-fit: contain),
  así que sirve cualquier proporción, y no lleva fondo ni marco: se ve tal cual la imagen.
--%>
<%@ attribute name="donde" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="rutaImagen" value="${donde eq 'login' ? apariencia.urlImagenLogin : apariencia.urlImagenMenu}"/>
<c:if test="${empty rutaImagen}"><c:set var="rutaImagen" value="/recursos/nucleo/img/emblema.png"/></c:if>
<img class="sij-emblema-img${donde eq 'login' ? ' sij-emblema-img-grande' : ''}" src="<c:url value='${rutaImagen}'/>"
     alt="Emblema institucional">
