<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout titulo="Panel de Administración" modulo="oficialia" seccion="inicio">
    <jsp:attribute name="estilos">
        <link rel="stylesheet" href="<c:url value='/recursos/oficialia/css/oficialia.css?v=5'/>">
    </jsp:attribute>
    <jsp:attribute name="scripts">
        <script src="<c:url value='/recursos/oficialia/js/main.js?v=5'/>"></script>
    </jsp:attribute>
    <jsp:body>
        <div class="mb-4">
            <div class="ofi-eyebrow mb-1">RESUMEN GENERAL</div>
            <h1 class="sij-titulo mt-0 mb-1" style="font-size: 2rem; font-weight: 600;">
                Bienvenido(a), <c:out value="${empty usuarioActual ? 'Administrador' : usuarioActual.nombre}"/>
            </h1>
            <p class="sij-descripcion" style="font-size: 0.95rem;">
                Consulta y administra la estructura institucional del Poder Judicial de Morelos.
            </p>
        </div>

        <div class="ofi-grid-dashboard">
            <a href="<c:url value='/oficialia/distritos'/>" class="ofi-card-photo ofi-bg-distritos">
                <div>
                    <div class="ofi-photo-number"><c:out value="${totalDistritos}"/></div>
                    <div class="ofi-photo-label">Distritos registrados</div>
                </div>
                <div>
                    <div class="ofi-photo-divider"></div>
                    <div class="d-flex justify-content-between align-items-center">
                        <span class="ofi-photo-link">Ver detalle</span>
                        <span class="text-white-50">&#8594;</span>
                    </div>
                </div>
            </a>

            <a href="<c:url value='/oficialia/juzgados'/>" class="ofi-card-photo ofi-bg-juzgados">
                <div>
                    <div class="ofi-photo-number"><c:out value="${totalJuzgados}"/></div>
                    <div class="ofi-photo-label">Juzgados registrados</div>
                </div>
                <div>
                    <div class="ofi-photo-divider"></div>
                    <div class="d-flex justify-content-between align-items-center">
                        <span class="ofi-photo-link">Ver detalle</span>
                        <span class="text-white-50">&#8594;</span>
                    </div>
                </div>
            </a>

            <a href="<c:url value='/oficialia/oficialias'/>" class="ofi-card-photo ofi-bg-oficialias">
                <div>
                    <div class="ofi-photo-number"><c:out value="${totalOficialias}"/></div>
                    <div class="ofi-photo-label">Oficialías registradas</div>
                </div>
                <div>
                    <div class="ofi-photo-divider"></div>
                    <div class="d-flex justify-content-between align-items-center">
                        <span class="ofi-photo-link">Ver detalle</span>
                        <span class="text-white-50">&#8594;</span>
                    </div>
                </div>
            </a>

            <a href="<c:url value='/oficialia/materias'/>" class="ofi-card-photo ofi-bg-materias">
                <div>
                    <div class="ofi-photo-number"><c:out value="${totalMaterias}"/></div>
                    <div class="ofi-photo-label">Materias registradas</div>
                </div>
                <div>
                    <div class="ofi-photo-divider"></div>
                    <div class="d-flex justify-content-between align-items-center">
                        <span class="ofi-photo-link">Ver detalle</span>
                        <span class="text-white-50">&#8594;</span>
                    </div>
                </div>
            </a>
        </div>
    </jsp:body>
</t:layout>
