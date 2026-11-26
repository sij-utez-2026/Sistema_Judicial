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
    <title>Segunda instancia · Oficialía de Partes</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<c:url value='/recursos/nucleo/css/estilos.css?v=2'/>">
    <link rel="stylesheet" href="<c:url value='/recursos/oficialia/css/oficialia.css?v=2'/>">
</head>
<body class="sij-body">
<div class="sij-app">
    <jsp:include page="sidebar.jsp">
        <jsp:param name="active" value="segunda"/>
        <jsp:param name="operativo" value="true"/>
    </jsp:include>

    <div class="sij-contenido">
        <jsp:include page="topbar.jsp"/>

        <main class="sij-main" id="contenido">
            <n:mensajes/>

            <nav aria-label="Ruta de navegación" class="sij-migas">
                <a href="<c:url value='/oficialia'/>">Inicio</a>
                <span aria-hidden="true">›</span>
                <span>Segunda instancia</span>
            </nav>

            <div class="mb-4">
                <h1 class="sij-titulo mt-0 mb-1">Segunda instancia</h1>
                <p class="sij-descripcion mb-0">Localiza un expediente concluido para turnarlo a una sala de segunda instancia.</p>
            </div>

            <section class="sij-tarjeta">
                <form method="get" action="<c:url value='/oficialia/segunda-instancia'/>" class="pb-4 mb-4 border-bottom">
                    <label for="numExpediente" class="form-label fw-semibold small">Número de expediente *</label>
                    <div class="d-flex gap-2">
                        <input id="numExpediente" type="text" name="numExpediente" class="form-control" required
                               placeholder="Ej. DE-2026-01-00001" value="<c:out value='${numExpedienteFiltro}'/>">
                        <button type="submit" class="btn btn-sij-primario px-4 text-nowrap">
                            Buscar
                        </button>
                    </div>
                </form>

                <c:choose>
                    <c:when test="${not buscado}">
                        <div class="text-center py-5">
                            <div class="ofi-summary-icon mx-auto mb-3" style="width: 48px; height: 48px;">
                                <n:icono nombre="buscar" tamano="20"/>
                            </div>
                            <h2 class="h6 fw-bold mb-1">Busca un expediente</h2>
                            <p class="sij-texto-chico mb-0">
                                Ingresa el número de expediente original para verificar que esté concluido y asignar una sala.
                            </p>
                        </div>
                    </c:when>

                    <c:when test="${empty expediente}">
                        <div class="alert alert-warning mb-0">
                            No se encontró ningún expediente con el número <strong><c:out value="${numExpedienteFiltro}"/></strong> en esta Oficialía de Partes.
                        </div>
                    </c:when>

                    <c:otherwise>
                        <div class="ofi-parte-box mb-4">
                            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                                <div>
                                    <div class="ofi-kv-label">Expediente localizado</div>
                                    <div class="h5 fw-bold mb-0"><c:out value="${expediente.numExpediente}"/></div>
                                </div>
                                <span class="ofi-badge-estado ${expediente.concluido ? 'ofi-badge-procedente' : 'ofi-badge-pendiente'}">
                                    Estado: <c:out value="${expediente.estadoTexto}"/>
                                </span>
                            </div>

                            <div class="row g-3 small">
                                <div class="col-md-3">
                                    <div class="ofi-kv-label">Folio de origen</div>
                                    <div class="ofi-kv-value"><c:out value="${expediente.folio}"/></div>
                                </div>
                                <div class="col-md-3">
                                    <div class="ofi-kv-label">Materia</div>
                                    <div class="ofi-kv-value"><c:out value="${expediente.materia}"/></div>
                                </div>
                                <div class="col-md-3">
                                    <div class="ofi-kv-label">Clasificación</div>
                                    <div class="ofi-kv-value"><c:out value="${expediente.clasificacionTexto}"/></div>
                                </div>
                                <div class="col-md-3">
                                    <div class="ofi-kv-label">Mesa de audiencia</div>
                                    <div class="ofi-kv-value"><c:out value="${expediente.nombreMesa}"/></div>
                                </div>
                                <div class="col-md-6">
                                    <div class="ofi-kv-label">Demandante</div>
                                    <div class="ofi-kv-value"><c:out value="${expediente.demandante}"/></div>
                                </div>
                                <div class="col-md-6">
                                    <div class="ofi-kv-label">Demandado</div>
                                    <div class="ofi-kv-value"><c:out value="${expediente.demandado}"/></div>
                                </div>
                            </div>
                        </div>

                        <c:choose>
                            <c:when test="${expediente.enSegundaInstancia}">
                                <div class="alert alert-success mb-0">
                                    Este expediente ya fue enviado a segunda instancia el
                                    <strong><c:out value="${expediente.fechaSegundaTexto}"/></strong>
                                    a la sala <strong><c:out value="${expediente.salaSegunda}"/></strong>
                                    (estado: <strong><c:out value="${expediente.estadoSegunda}"/></strong>).
                                </div>
                            </c:when>

                            <c:when test="${not expediente.concluido}">
                                <div class="alert alert-danger mb-0">
                                    <strong>No se puede pasar a segunda instancia.</strong>
                                    El expediente <c:out value="${expediente.numExpediente}"/> tiene estado
                                    <strong><c:out value="${expediente.estado}"/></strong>. Únicamente los expedientes cuyo estado es
                                    <strong>CONCLUIDA</strong> pueden ser turnados a segunda instancia.
                                </div>
                            </c:when>

                            <c:when test="${empty salas}">
                                <div class="alert alert-warning mb-0">
                                    No existen salas activas registradas en Segunda Instancia. Solicita el alta de una sala antes de turnar el expediente.
                                </div>
                            </c:when>

                            <c:otherwise>
                                <form method="post" action="<c:url value='/oficialia/segunda-instancia'/>" class="row g-3 align-items-end">
                                    <n:csrf/>
                                    <input type="hidden" name="numExpediente" value="<c:out value='${expediente.numExpediente}'/>">
                                    <div class="col-md-8">
                                        <label for="idSala" class="form-label fw-semibold small">Sala de segunda instancia *</label>
                                        <select id="idSala" name="idSala" class="form-select" required>
                                            <option value="">Selecciona una sala activa</option>
                                            <c:forEach var="s" items="${salas}">
                                                <option value="<c:out value='${s.idSala}'/>">
                                                    <c:out value="${s.nombre}"/> — <c:out value="${s.distrito}"/>
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-4 d-grid">
                                        <button type="submit" class="btn btn-sij-primario">
                                            Enviar a segunda instancia
                                        </button>
                                    </div>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </c:otherwise>
                </c:choose>
            </section>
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

