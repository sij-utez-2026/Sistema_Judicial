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
    <title>Buscar demandas · Oficialía de Partes</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<c:url value='/recursos/nucleo/css/estilos.css?v=2'/>">
    <link rel="stylesheet" href="<c:url value='/recursos/oficialia/css/oficialia.css?v=2'/>">
</head>
<body class="sij-body">
<div class="sij-app">
    <jsp:include page="../sidebarOperativo.jsp">
        <jsp:param name="active" value="demandas"/>
    </jsp:include>

    <div class="sij-contenido">
        <jsp:include page="../topbarOperativo.jsp"/>

        <main class="sij-main" id="contenido">
            <n:mensajes/>

            <nav aria-label="Ruta de navegación" class="sij-migas">
                <a href="<c:url value='/oficialia'/>">Inicio</a>
                <span aria-hidden="true">›</span>
                <span>Buscar demandas</span>
            </nav>

            <div class="d-flex justify-content-between align-items-end flex-wrap gap-2 mb-4">
                <div>
                    <h1 class="sij-titulo mt-0 mb-1">Buscar demandas</h1>
                    <p class="sij-descripcion mb-0">Localiza demandas por folio o expedientes generados por número.</p>
                </div>
                <a href="<c:url value='/oficialia/demandas/nueva'/>" class="btn btn-sij-primario btn-sm">
                    + Registrar demanda
                </a>
            </div>

            <div class="ofi-form-card">
                <div class="ofi-tabs" role="tablist">
                    <a href="<c:url value='/oficialia/demandas?tab=demandas'/>"
                       class="ofi-tab ${tabActiva eq 'demandas' ? 'active' : ''}">
                        Demandas
                    </a>
                    <a href="<c:url value='/oficialia/demandas?tab=expedientes'/>"
                       class="ofi-tab ${tabActiva eq 'expedientes' ? 'active' : ''}">
                        Expedientes
                    </a>
                </div>

                <c:if test="${tabActiva eq 'demandas'}">
                    <form method="get" action="<c:url value='/oficialia/demandas'/>" class="p-4 border-bottom bg-white">
                        <input type="hidden" name="tab" value="demandas">
                        <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                            <div>
                                <div class="ofi-eyebrow">CONSULTA</div>
                                <h2 class="h6 fw-bold mb-0">Filtros de búsqueda</h2>
                            </div>
                            <a href="<c:url value='/oficialia/demandas?tab=demandas'/>" class="btn btn-sm btn-outline-secondary">
                                Limpiar filtros
                            </a>
                        </div>

                        <div class="row g-2 align-items-end">
                            <div class="col-md-3">
                                <label for="filtro-folio" class="form-label small fw-semibold mb-1">Folio</label>
                                <input id="filtro-folio" type="text" name="folio" class="form-control form-control-sm"
                                       placeholder="Ej. OF-2026-01-00001" value="<c:out value='${folioFiltro}'/>">
                            </div>
                            <div class="col-md-2">
                                <label for="filtro-tipo" class="form-label small fw-semibold mb-1">Tipo</label>
                                <select id="filtro-tipo" name="tipo" class="form-select form-select-sm">
                                    <option value="">Todos los tipos</option>
                                    <option value="PUBLICA" ${tipoFiltro eq 'PUBLICA' or tipoFiltro eq 'PUBLICO' ? 'selected' : ''}>Pública</option>
                                    <option value="PRIVADA" ${tipoFiltro eq 'PRIVADA' or tipoFiltro eq 'PRIVADO' ? 'selected' : ''}>Privada</option>
                                </select>
                            </div>
                            <div class="col-md-2">
                                <label for="filtro-estado" class="form-label small fw-semibold mb-1">Estado</label>
                                <select id="filtro-estado" name="estado" class="form-select form-select-sm">
                                    <option value="">Todos los estados</option>
                                    <option value="PENDIENTE" ${estadoFiltro eq 'PENDIENTE' ? 'selected' : ''}>Pendiente</option>
                                    <option value="PROCEDENTE" ${estadoFiltro eq 'PROCEDENTE' ? 'selected' : ''}>Procedente</option>
                                    <option value="IMPROCEDENTE" ${estadoFiltro eq 'IMPROCEDENTE' ? 'selected' : ''}>Improcedente</option>
                                </select>
                            </div>
                            <div class="col-md-2">
                                <label for="filtro-materia" class="form-label small fw-semibold mb-1">Materia</label>
                                <select id="filtro-materia" name="claveMateria" class="form-select form-select-sm">
                                    <option value="">Todas las materias</option>
                                    <c:forEach var="m" items="${materias}">
                                        <option value="<c:out value='${m.clave}'/>" ${claveMateriaFiltro eq m.clave ? 'selected' : ''}>
                                            <c:out value="${m.nombre}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-2">
                                <label for="filtro-orden" class="form-label small fw-semibold mb-1">Fecha</label>
                                <select id="filtro-orden" name="orden" class="form-select form-select-sm">
                                    <option value="RECIENTES" ${ordenFiltro ne 'ANTIGUOS' ? 'selected' : ''}>Más recientes</option>
                                    <option value="ANTIGUOS" ${ordenFiltro eq 'ANTIGUOS' ? 'selected' : ''}>Más antiguos</option>
                                </select>
                            </div>
                            <div class="col-md-1 d-grid">
                                <button type="submit" class="btn btn-sij-primario btn-sm">Buscar</button>
                            </div>
                        </div>
                    </form>

                    <div class="p-4">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h3 class="h6 fw-bold mb-0">Resultados</h3>
                            <span class="sij-texto-chico"><c:out value="${demandas.size()}"/> demanda(s)</span>
                        </div>
                        <div class="table-responsive">
                            <table class="table sij-tabla align-middle mb-0">
                                <thead>
                                <tr>
                                    <th>Folio</th>
                                    <th>Materia</th>
                                    <th>Demandante</th>
                                    <th>Demandado</th>
                                    <th>Estado</th>
                                    <th>Fecha de recepción</th>
                                    <th class="text-center">Acciones</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:choose>
                                    <c:when test="${empty demandas}">
                                        <tr>
                                            <td colspan="7" class="text-center py-4 text-muted">
                                                No se encontraron demandas con los criterios seleccionados.
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="d" items="${demandas}">
                                            <tr>
                                                <td class="fw-bold"><c:out value="${d.folio}"/></td>
                                                <td><c:out value="${d.materia}"/></td>
                                                <td><c:out value="${d.demandanteTexto}"/></td>
                                                <td><c:out value="${d.demandadoTexto}"/></td>
                                                <td>
                                                    <span class="ofi-badge-estado ${d.procedente ? 'ofi-badge-procedente' : (d.improcedente ? 'ofi-badge-improcedente' : 'ofi-badge-pendiente')}">
                                                        <c:out value="${d.estadoTexto}"/>
                                                    </span>
                                                </td>
                                                <td><c:out value="${d.fechaTexto}"/></td>
                                                <td class="text-center">
                                                    <a href="<c:url value='/oficialia/demandas/detalle?folio=${d.folio}'/>"
                                                       class="btn btn-sm btn-outline-secondary" title="Ver detalle del folio">
                                                        <n:icono nombre="ojo" tamano="15"/>
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </c:if>

                <c:if test="${tabActiva eq 'expedientes'}">
                    <form method="get" action="<c:url value='/oficialia/demandas'/>" class="p-4 border-bottom bg-white">
                        <input type="hidden" name="tab" value="expedientes">
                        <div class="row g-2 align-items-end">
                            <div class="col-md-5">
                                <label for="filtro-qexp" class="form-label small fw-semibold mb-1">Número de expediente o folio</label>
                                <input id="filtro-qexp" type="text" name="qExp" class="form-control form-control-sm"
                                       placeholder="Ej. DE-2026-01-00001" value="<c:out value='${queryExpFiltro}'/>">
                            </div>
                            <div class="col-md-4">
                                <label for="filtro-estexp" class="form-label small fw-semibold mb-1">Estado del expediente</label>
                                <select id="filtro-estexp" name="estadoExp" class="form-select form-select-sm">
                                    <option value="">Todos</option>
                                    <option value="ACTIVA" ${estadoExpFiltro eq 'ACTIVA' ? 'selected' : ''}>Activa</option>
                                    <option value="CONCLUIDA" ${estadoExpFiltro eq 'CONCLUIDA' ? 'selected' : ''}>Concluida</option>
                                </select>
                            </div>
                            <div class="col-md-3 d-flex gap-2">
                                <button type="submit" class="btn btn-sij-primario btn-sm flex-grow-1">Buscar</button>
                                <a href="<c:url value='/oficialia/demandas?tab=expedientes'/>" class="btn btn-outline-secondary btn-sm">Limpiar</a>
                            </div>
                        </div>
                    </form>

                    <div class="p-4">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h3 class="h6 fw-bold mb-0">Expedientes generados</h3>
                            <span class="sij-texto-chico"><c:out value="${expedientes.size()}"/> expediente(s)</span>
                        </div>
                        <div class="table-responsive">
                            <table class="table sij-tabla align-middle mb-0">
                                <thead>
                                <tr>
                                    <th>No. Expediente</th>
                                    <th>Folio</th>
                                    <th>Materia</th>
                                    <th>Mesa asignada</th>
                                    <th>Estado</th>
                                    <th>Fecha creación</th>
                                    <th class="text-center">Acciones</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:choose>
                                    <c:when test="${empty expedientes}">
                                        <tr>
                                            <td colspan="7" class="text-center py-4 text-muted">
                                                No hay expedientes generados con los criterios seleccionados.
                                            </td>
                                        </tr>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="exp" items="${expedientes}">
                                            <tr>
                                                <td class="fw-bold"><c:out value="${exp.numExpediente}"/></td>
                                                <td><c:out value="${exp.folio}"/></td>
                                                <td><c:out value="${exp.materia}"/></td>
                                                <td><c:out value="${exp.nombreMesa}"/></td>
                                                <td>
                                                    <span class="ofi-badge-estado ${exp.concluido ? 'ofi-badge-procedente' : 'ofi-badge-pendiente'}">
                                                        <c:out value="${exp.estadoTexto}"/>
                                                    </span>
                                                </td>
                                                <td><c:out value="${exp.fechaTexto}"/></td>
                                                <td class="text-center">
                                                    <div class="d-inline-flex gap-1">
                                                        <a href="<c:url value='/oficialia/demandas/detalle?folio=${exp.folio}'/>"
                                                           class="btn btn-sm btn-outline-secondary" title="Ver folio">
                                                            <n:icono nombre="ojo" tamano="15"/>
                                                        </a>
                                                        <c:if test="${exp.concluido}">
                                                            <a href="<c:url value='/oficialia/segunda-instancia?numExpediente=${exp.numExpediente}'/>"
                                                               class="btn btn-sm btn-sij-primario" title="Turnar a segunda instancia">
                                                                2a Instancia
                                                            </a>
                                                        </c:if>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </c:if>
            </div>
        </main>

        <footer class="sij-pie text-center">
            Poder Judicial del Estado de Morelos · Sistema Judicial Integral &copy; 2026
        </footer>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="<c:url value='/recursos/nucleo/js/comun.js?v=2'/>"></script>
<script src="<c:url value='/recursos/oficialia/js/main.js?v=2'/>"></script>
</body>
</html>

