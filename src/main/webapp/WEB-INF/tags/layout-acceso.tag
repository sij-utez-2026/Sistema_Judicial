<%@ tag description="Plantilla de inicio de sesión y recuperación (INTEGRADORES)" pageEncoding="UTF-8" %>
<%--
  Pantallas sin sesión del diseño "Acceso institucional" y "Recuperación de contraseña" (docs/modulos/img.png):
  a la izquierda el panel verde con el emblema y PJEM; a la derecha el formulario.

    <t:layout-acceso titulo="Iniciar sesión">
        ... formulario ...
    </t:layout-acceso>
--%>
<%@ attribute name="titulo" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:if test="${not empty _csrf}">
        <meta name="_csrf" content="<c:out value='${_csrf.token}'/>">
        <meta name="_csrf_header" content="<c:out value='${_csrf.headerName}'/>">
    </c:if>
    <title><c:out value="${titulo}"/> · Sistema Judicial Integral</title>
    <%-- Ícono de la pestaña (WEB-INF/tags/nucleo/favicon.tag): lo cambia el administrador general en Apariencia --%>
    <n:favicon/>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <%-- ?v= : se sube al cambiar el archivo para que el navegador no use el viejo guardado en caché --%>
    <link rel="stylesheet" href="<c:url value='/recursos/nucleo/css/estilos.css?v=8'/>">
    <link rel="stylesheet" href="<c:url value='/recursos/nucleo/css/acceso.css?v=4'/>">
    <%-- Colores elegidos por el administrador general (/admin/apariencia): pisan los de estilos.css --%>
    <c:if test="${not empty apariencia}"><style>${apariencia.cssVariables}</style></c:if>
</head>
<body class="sij-body">
<div class="sij-acceso">
    <%-- Panel institucional --%>
    <aside class="sij-acceso-panel">
        <div class="sij-acceso-centro">
            <%-- Emblema del inicio de sesión (WEB-INF/tags/nucleo/emblema.tag): lo cambia el administrador general en Apariencia --%>
            <div class="sij-acceso-emblema"><n:emblema donde="login"/></div>
            <div class="sij-acceso-siglas">PJEM</div>
            <div class="sij-acceso-linea"></div>
            <div class="sij-acceso-institucion">Poder Judicial del Estado de Morelos</div>
        </div>
        <div class="sij-acceso-pie">
            <div>Acceso exclusivo para personal autorizado</div>
            <div>Poder Judicial · Morelos</div>
        </div>
    </aside>

    <%-- Formulario --%>
    <main class="sij-acceso-formulario" id="contenido">
        <div class="sij-acceso-caja">
            <n:mensajes/>
            <jsp:doBody/>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="<c:url value='/recursos/nucleo/js/comun.js?v=3'/>"></script>
</body>
</html>
