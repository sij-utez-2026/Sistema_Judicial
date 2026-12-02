<%@ tag description="Ícono de la pestaña del navegador (favicon). INTEGRADORES" pageEncoding="UTF-8" %>
<%--
  Va dentro del <head> de las tres plantillas (layout.tag, layout-publico.tag y layout-acceso.tag),
  así que sale en todas las pantallas del sistema:

    <n:favicon/>

  La imagen la cambia el administrador general en "Apariencia del sistema" (/admin/apariencia).
  Si no ha subido ninguna, se usa src/main/webapp/recursos/nucleo/img/favicon.png: el mismo emblema del menú
  y del inicio de sesión, en versión cuadrada. "apariencia" lo pone FiltroNucleo en cada petición.
--%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="rutaIcono" value="${empty apariencia ? '/recursos/nucleo/img/favicon.png' : apariencia.urlImagenFavicon}"/>
<link rel="icon" href="<c:url value='${rutaIcono}'/>">
<link rel="apple-touch-icon" href="<c:url value='${rutaIcono}'/>">
