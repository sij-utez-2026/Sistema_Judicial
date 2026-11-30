<%@ tag description="Emblema institucional (la misma imagen en el menú lateral y en el inicio de sesión)" pageEncoding="UTF-8" %>
<%--
    <n:emblema/>                  → menú lateral (layout.tag)
    <n:emblema clase="grande"/>   → inicio de sesión y recuperación (layout-acceso.tag)

  PARA PONER EL EMBLEMA ORIGINAL: reemplazar src/main/webapp/recursos/nucleo/img/emblema.svg por el archivo
  original con el mismo nombre. Si el original es PNG o JPG, cambiar solo la ruta de abajo (ARCHIVO).
  El tamaño lo controlan .sij-emblema (estilos.css) y .sij-acceso-emblema (acceso.css): la imagen se ajusta
  sola sin deformarse (object-fit: contain), así que sirve cualquier proporción.
--%>
<%@ attribute name="clase" required="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ARCHIVO" value="/recursos/nucleo/img/emblema.svg?v=1"/>
<img class="sij-emblema-img${empty clase ? '' : ' sij-emblema-img-'}${clase}" src="<c:url value='${ARCHIVO}'/>"
     alt="Emblema institucional">
