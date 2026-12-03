<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout titulo="Inicio" modulo="oficialia" seccion="inicio">
    <jsp:attribute name="estilos">
        <link rel="stylesheet" href="<c:url value='/recursos/oficialia/css/oficialia.css?v=5'/>">
    </jsp:attribute>
    <jsp:attribute name="scripts">
        <script src="<c:url value='/recursos/oficialia/js/main.js?v=5'/>"></script>
    </jsp:attribute>
    <jsp:body>
        <div class="mb-4">
            <div class="ofi-eyebrow mb-1">Inicio</div>
            <h1 class="sij-titulo mt-0 mb-1" style="font-size: 1.9rem; font-weight: 700;">
                Bienvenido al Sistema de Oficialía de Partes
            </h1>
            <p class="sij-descripcion">
                Gestiona la recepción, dictamen de procedencia y turno de demandas y expedientes desde un solo lugar.
            </p>
        </div>

        <div class="row g-3 mb-4">
            <div class="col-md-4">
                <a href="<c:url value='/oficialia/demandas/nueva'/>" class="ofi-action-card ofi-action-card--dark">
                    <div>
                        <div class="ofi-action-icon">
                            <n:icono nombre="documento" tamano="20"/>
                        </div>
                        <div class="ofi-action-title">Registrar demanda</div>
                        <p class="ofi-action-desc mb-0">
                            Registra una nueva demanda con folio automático, partes involucradas y documentos PDF.
                        </p>
                    </div>
                    <div class="ofi-action-link mt-3">
                        <span>Registrar demanda</span>
                        <span aria-hidden="true">&rarr;</span>
                    </div>
                </a>
            </div>

            <div class="col-md-4">
                <a href="<c:url value='/oficialia/demandas'/>" class="ofi-action-card ofi-action-card--light">
                    <div>
                        <div class="ofi-action-icon">
                            <n:icono nombre="buscar" tamano="20"/>
                        </div>
                        <div class="ofi-action-title">Buscar demandas</div>
                        <p class="ofi-action-desc mb-0">
                            Consulta folios pendientes, dictamina procedencia y localiza expedientes generados.
                        </p>
                    </div>
                    <div class="ofi-action-link mt-3">
                        <span>Buscar</span>
                        <span aria-hidden="true">&rarr;</span>
                    </div>
                </a>
            </div>

            <div class="col-md-4">
                <a href="<c:url value='/oficialia/segunda-instancia'/>" class="ofi-action-card ofi-action-card--dark">
                    <div>
                        <div class="ofi-action-icon">
                            <n:icono nombre="carpeta" tamano="20"/>
                        </div>
                        <div class="ofi-action-title">Segunda instancia</div>
                        <p class="ofi-action-desc mb-0">
                            Localiza un expediente concluido y turna el asunto a una sala de segunda instancia.
                        </p>
                    </div>
                    <div class="ofi-action-link mt-3">
                        <span>Gestionar segunda instancia</span>
                        <span aria-hidden="true">&rarr;</span>
                    </div>
                </a>
            </div>
        </div>

        <section class="sij-tarjeta">
            <div class="mb-3 pb-2 border-bottom">
                <div class="ofi-eyebrow mb-1">RESUMEN OPERATIVO</div>
                <h2 class="h5 fw-bold m-0">Información del sistema</h2>
            </div>
            <div class="row g-4 pt-1">
                <div class="col-md-4">
                    <div class="ofi-summary-item">
                        <div class="ofi-summary-icon">
                            <n:icono nombre="documento" tamano="18"/>
                        </div>
                        <div>
                            <div class="small text-muted">Total de demandas registradas</div>
                            <div class="ofi-summary-value"><c:out value="${totalDemandas}"/></div>
                            <div class="sij-texto-chico">Registros acumulados</div>
                        </div>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="ofi-summary-item">
                        <div class="ofi-summary-icon">
                            <n:icono nombre="bitacora" tamano="18"/>
                        </div>
                        <div>
                            <div class="small text-muted">Folios pendientes de resolución</div>
                            <div class="ofi-summary-value"><c:out value="${demandasPendientes}"/></div>
                            <div class="sij-texto-chico">Sin dictamen de procedencia</div>
                        </div>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="ofi-summary-item">
                        <div class="ofi-summary-icon">
                            <n:icono nombre="carpeta" tamano="18"/>
                        </div>
                        <div>
                            <div class="small text-muted">Expedientes en segunda instancia</div>
                            <div class="ofi-summary-value"><c:out value="${totalSegundaInstancia}"/></div>
                            <div class="sij-texto-chico">Asignaciones registradas</div>
                        </div>
                    </div>
                </div>
            </div>
        </section>
    </jsp:body>
</t:layout>
