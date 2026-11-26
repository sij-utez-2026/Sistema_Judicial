<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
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
    <title>Detalle del folio · Oficialía de Partes</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<c:url value='/recursos/nucleo/css/estilos.css?v=2'/>">
    <link rel="stylesheet" href="<c:url value='/recursos/oficialia/css/oficialia.css?v=2'/>">
</head>
<body class="sij-body">
<div class="sij-app">
    <jsp:include page="../sidebar.jsp">
        <jsp:param name="active" value="demandas"/>
        <jsp:param name="operativo" value="true"/>
    </jsp:include>

    <div class="sij-contenido">
        <jsp:include page="../topbar.jsp"/>

        <main class="sij-main" id="contenido">
            <n:mensajes/>

            <nav aria-label="Ruta de navegación" class="sij-migas">
                <a href="<c:url value='/oficialia'/>">Inicio</a>
                <span aria-hidden="true">›</span>
                <a href="<c:url value='/oficialia/demandas'/>">Buscar demandas</a>
                <span aria-hidden="true">›</span>
                <span>Detalle del folio</span>
            </nav>

            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
                <div>
                    <h1 class="sij-titulo mt-0 mb-1">Detalle del folio <c:out value="${demanda.folio}"/></h1>
                    <p class="sij-descripcion mb-0">Consulta la información completa de recepción y dictamina la procedencia de la demanda.</p>
                </div>
                <span class="ofi-badge-estado ${demanda.procedente ? 'ofi-badge-procedente' : (demanda.improcedente ? 'ofi-badge-improcedente' : 'ofi-badge-pendiente')}">
                    Estado: <c:out value="${demanda.estadoTexto}"/>
                </span>
            </div>

            <div class="row g-3 mb-4">
                <div class="col-lg-8 d-flex flex-column gap-3">
                    <section class="sij-tarjeta">
                        <div class="ofi-eyebrow mb-2">INFORMACIÓN DEL ASUNTO</div>
                        <div class="row g-3">
                            <div class="col-sm-4">
                                <div class="ofi-kv-label">Folio</div>
                                <div class="ofi-kv-value fw-bold"><c:out value="${demanda.folio}"/></div>
                            </div>
                            <div class="col-sm-4">
                                <div class="ofi-kv-label">Materia</div>
                                <div class="ofi-kv-value"><c:out value="${demanda.materia}"/></div>
                            </div>
                            <div class="col-sm-4">
                                <div class="ofi-kv-label">Tipo de demanda</div>
                                <div class="ofi-kv-value"><c:out value="${demanda.tipoTexto}"/></div>
                            </div>
                            <div class="col-sm-4">
                                <div class="ofi-kv-label">Fecha de recepción</div>
                                <div class="ofi-kv-value"><c:out value="${demanda.fechaTexto}"/></div>
                            </div>
                            <div class="col-sm-8">
                                <div class="ofi-kv-label">Oficialía / Juzgado</div>
                                <div class="ofi-kv-value"><c:out value="${demanda.oficialia}"/> · <c:out value="${demanda.juzgado}"/></div>
                            </div>
                            <div class="col-12">
                                <div class="ofi-kv-label">Descripción breve del asunto</div>
                                <div class="ofi-kv-value"><c:out value="${demanda.descripcion}"/></div>
                            </div>
                        </div>
                    </section>

                    <section class="sij-tarjeta">
                        <div class="ofi-eyebrow mb-2">PARTES INVOLUCRADAS</div>
                        <div class="row g-3">
                            <div class="col-md-6">
                                <div class="ofi-parte-box h-100">
                                    <div class="ofi-kv-label">Demandante</div>
                                    <div class="fw-bold mb-1"><c:out value="${demanda.demandanteTexto}"/></div>
                                    <c:if test="${not empty demanda.demandante}">
                                        <div class="small text-muted">
                                            Tipo: <c:out value="${demanda.demandante.tipoPersona eq 'MORAL' ? 'Persona moral' : 'Persona física'}"/>
                                        </div>
                                        <c:if test="${not empty demanda.demandante.rfcOCurpTexto}">
                                            <div class="small text-muted">
                                                RFC / CURP: <c:out value="${demanda.demandante.rfcOCurpTexto}"/>
                                            </div>
                                        </c:if>
                                    </c:if>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <div class="ofi-parte-box h-100">
                                    <div class="ofi-kv-label">Demandado</div>
                                    <div class="fw-bold mb-1"><c:out value="${demanda.demandadoTexto}"/></div>
                                    <c:if test="${not empty demanda.demandado}">
                                        <div class="small text-muted">
                                            Tipo: <c:out value="${demanda.demandado.tipoPersona eq 'MORAL' ? 'Persona moral' : 'Persona física'}"/>
                                        </div>
                                        <c:if test="${not empty demanda.demandado.rfcOCurpTexto}">
                                            <div class="small text-muted">
                                                RFC / CURP: <c:out value="${demanda.demandado.rfcOCurpTexto}"/>
                                            </div>
                                        </c:if>
                                    </c:if>
                                </div>
                            </div>
                        </div>
                    </section>

                    <section class="sij-tarjeta">
                        <div class="ofi-eyebrow mb-2">DOCUMENTACIÓN ADJUNTA</div>
                        <c:choose>
                            <c:when test="${empty demanda.documentos}">
                                <p class="small text-muted mb-0">No se adjuntaron archivos PDF al registrar este folio.</p>
                            </c:when>
                            <c:otherwise>
                                <div class="d-flex flex-column gap-2">
                                    <c:forEach var="doc" items="${demanda.documentos}">
                                        <div class="ofi-file-chip">
                                            <span><c:out value="${doc.nombreMostrar}"/> (<c:out value="${doc.tamanoBytes}"/> bytes)</span>
                                            <a href="<c:url value='/oficialia/demandas/documento?id=${doc.id}'/>"
                                               target="_blank" rel="noopener" class="btn btn-sm btn-outline-secondary">
                                                Ver PDF
                                            </a>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </section>
                </div>

                <div class="col-lg-4 d-flex flex-column gap-3">
                    <section class="sij-tarjeta">
                        <div class="ofi-eyebrow mb-2">DICTAMEN Y RESOLUCIÓN</div>

                        <c:if test="${demanda.pendiente}">
                            <p class="small text-muted mb-3">
                                El folio está pendiente de dictamen. Selecciona si la demanda es procedente (generando expediente y turno automático a mesa) o improcedente indicando el motivo.
                            </p>
                            <div class="d-grid gap-2">
                                <button type="button" class="btn btn-sij-primario" data-open-modal="modalProcedente"
                                        ${empty mesasDisponibles ? 'disabled' : ''}>
                                    Marcar como procedente
                                </button>
                                <button type="button" class="btn btn-outline-danger" data-open-modal="modalImprocedente">
                                    Marcar como improcedente
                                </button>
                            </div>
                            <c:if test="${empty mesasDisponibles}">
                                <div class="alert alert-warning small mt-3 mb-0">
                                    No hay mesas registradas en Audiencias para la materia <strong><c:out value="${demanda.materia}"/></strong>; no se puede generar expediente hasta que exista al menos una mesa.
                                </div>
                            </c:if>
                        </c:if>

                        <c:if test="${demanda.procedente}">
                            <div class="alert alert-success py-2 px-3 small mb-3">
                                Esta demanda fue dictaminada como <strong>Procedente</strong>.
                            </div>
                            <div class="mb-2">
                                <div class="ofi-kv-label">Número de expediente asignado</div>
                                <div class="ofi-kv-value fw-bold"><c:out value="${demanda.numExpediente}"/></div>
                            </div>
                            <div class="mb-2">
                                <div class="ofi-kv-label">Mesa de audiencia asignada</div>
                                <div class="ofi-kv-value"><c:out value="${demanda.nombreMesa}"/></div>
                            </div>
                            <div class="mb-3">
                                <div class="ofi-kv-label">Estado del expediente</div>
                                <div class="ofi-kv-value"><c:out value="${demanda.estadoExpediente}"/></div>
                            </div>
                            <c:if test="${demanda.estadoExpediente eq 'CONCLUIDA'}">
                                <a href="<c:url value='/oficialia/segunda-instancia?numExpediente=${demanda.numExpediente}'/>"
                                   class="btn btn-sij-primario btn-sm w-100">
                                    Enviar a segunda instancia
                                </a>
                            </c:if>
                        </c:if>

                        <c:if test="${demanda.improcedente}">
                            <div class="alert alert-danger py-2 px-3 small mb-3">
                                Esta demanda fue dictaminada como <strong>Improcedente</strong>.
                            </div>
                            <div>
                                <div class="ofi-kv-label">Motivo de improcedencia</div>
                                <div class="ofi-kv-value">
                                    <c:out value="${empty demanda.motivoNoProcedencia ? 'Sin motivo registrado en bitácora' : demanda.motivoNoProcedencia}"/>
                                </div>
                            </div>
                        </c:if>
                    </section>

                    <a href="<c:url value='/oficialia/demandas'/>" class="btn btn-outline-secondary">
                        Volver al listado
                    </a>
                </div>
            </div>
        </main>

        <footer class="sij-pie text-center">
            Poder Judicial del Estado de Morelos · Sistema Judicial Integral &copy; 2026
        </footer>
    </div>
</div>

<!-- Modal Procedente -->
<c:if test="${demanda.pendiente}">
    <div id="modalProcedente" class="ofi-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="tituloProcedente">
        <div class="ofi-modal-dialog">
            <div class="d-flex justify-content-between align-items-center p-3 border-bottom">
                <h2 id="tituloProcedente" class="h6 fw-bold mb-0">Confirmar procedencia y generar expediente</h2>
                <button type="button" class="ofi-modal-close" data-close-modal aria-label="Cerrar">&times;</button>
            </div>
            <form method="post" action="<c:url value='/oficialia/demandas/dictaminar'/>" class="p-4">
                <n:csrf/>
                <input type="hidden" name="folio" value="<c:out value='${demanda.folio}'/>">
                <input type="hidden" name="accion" value="procedente">

                <p class="small text-muted mb-3">
                    Al confirmar, la demanda cambiará a <strong>PROCEDENTE</strong> y se generará automáticamente su número de expediente en el formato institucional.
                </p>

                <div class="mb-3">
                    <label for="select-mesa" class="form-label small fw-semibold">Mesa de audiencia a turnar *</label>
                    <select id="select-mesa" name="idMesa" class="form-select" required>
                        <c:forEach var="mesa" items="${mesasDisponibles}" varStatus="st">
                            <option value="<c:out value='${mesa.idMesa}'/>" ${st.first ? 'selected' : ''}>
                                <c:out value="${mesa.nombreMesa}"/> (Expedientes activos: <c:out value="${mesa.cargaActiva}"/>)
                            </option>
                        </c:forEach>
                    </select>
                    <div class="sij-texto-chico mt-1">Se sugiere por defecto la mesa de menor carga activa para la materia.</div>
                </div>

                <div class="d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-outline-secondary" data-close-modal>Cancelar</button>
                    <button type="submit" class="btn btn-sij-primario">Confirmar procedencia</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Modal Improcedente -->
    <div id="modalImprocedente" class="ofi-modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="tituloImprocedente">
        <div class="ofi-modal-dialog">
            <div class="d-flex justify-content-between align-items-center p-3 border-bottom">
                <h2 id="tituloImprocedente" class="h6 fw-bold mb-0">Marcar demanda como improcedente</h2>
                <button type="button" class="ofi-modal-close" data-close-modal aria-label="Cerrar">&times;</button>
            </div>
            <form method="post" action="<c:url value='/oficialia/demandas/dictaminar'/>" class="p-4">
                <n:csrf/>
                <input type="hidden" name="folio" value="<c:out value='${demanda.folio}'/>">
                <input type="hidden" name="accion" value="improcedente">

                <div class="mb-3">
                    <label for="motivo-improcedencia" class="form-label small fw-semibold">Motivo de improcedencia *</label>
                    <textarea id="motivo-improcedencia" name="motivo" class="form-control" rows="4" maxlength="500" required
                              placeholder="Describe el fundamento o motivo por el cual la demanda no es procedente..."></textarea>
                    <div class="sij-texto-chico mt-1">Este motivo quedará registrado en la bitácora del folio.</div>
                </div>

                <div class="d-flex justify-content-end gap-2">
                    <button type="button" class="btn btn-outline-secondary" data-close-modal>Cancelar</button>
                    <button type="submit" class="btn btn-danger">Registrar improcedencia</button>
                </div>
            </form>
        </div>
    </div>
</c:if>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="<c:url value='/recursos/nucleo/js/comun.js?v=2'/>"></script>
<script src="<c:url value='/recursos/oficialia/js/main.js?v=2'/>"></script>
</body>
</html>

