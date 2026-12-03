<%--
  Created by IntelliJ IDEA.
  User: jimeb
  Date: 01/12/2026
  Time: 07:29 p. m.
  To change this template use File | Settings | File Templates.
--%>
<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Historial de audiencias"
          modulo="audiencias"
          seccion="historial">

    <jsp:attribute name="estilos">
        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/recursos/audiencias/css/audiencias.css">
    </jsp:attribute>

    <jsp:attribute name="scripts">
        <script src="${pageContext.request.contextPath}/recursos/audiencias/js/historialAudiencias.js"></script>
    </jsp:attribute>

    <jsp:body>

        <n:migas/>

        <div class="mb-4">
            <h2>Historial de audiencias</h2>

            <p class="text-muted">
                Consulta el historial de tus audiencias y los
                documentos de los expedientes concluidos.
            </p>
        </div>

        <c:if test="${not empty mensajeError}">
            <div class="alert alert-danger" role="alert">
                <i class="bi bi-exclamation-circle"></i>
                <c:out value="${mensajeError}"/>
            </div>
        </c:if>

        <div class="row g-3 mb-4">

            <div class="col-md-6 col-xl-3">
                <div class="card h-100">
                    <div class="card-body">

                        <div class="d-flex justify-content-between">
                            <span class="text-muted">
                                Celebradas
                            </span>

                            <i class="bi bi-calendar-check text-success"></i>
                        </div>

                        <h2 class="mt-2 text-success">
                            <c:out value="${totalCelebradas}" default="0"/>
                        </h2>

                        <small class="text-muted">
                            Audiencias finalizadas
                        </small>

                    </div>
                </div>
            </div>

            <div class="col-md-6 col-xl-3">
                <div class="card h-100">
                    <div class="card-body">

                        <div class="d-flex justify-content-between">
                            <span class="text-muted">
                                Expedientes concluidos
                            </span>

                            <i class="bi bi-folder-check text-success"></i>
                        </div>

                        <h2 class="mt-2 text-success">
                            <c:out value="${totalConcluidos}" default="0"/>
                        </h2>

                        <small class="text-muted">
                            Demandas con resolución definitiva
                        </small>

                    </div>
                </div>
            </div>

            <div class="col-md-6 col-xl-3">
                <div class="card h-100">
                    <div class="card-body">

                        <div class="d-flex justify-content-between">
                            <span class="text-muted">
                                Suspendidas
                            </span>

                            <i class="bi bi-calendar-x text-danger"></i>
                        </div>

                        <h2 class="mt-2 text-danger">
                            <c:out value="${totalSuspendidas}" default="0"/>
                        </h2>

                        <small class="text-muted">
                            Audiencias suspendidas
                        </small>

                    </div>
                </div>
            </div>

            <div class="col-md-6 col-xl-3">
                <div class="card h-100">
                    <div class="card-body">

                        <div class="d-flex justify-content-between">
                            <span class="text-muted">
                                Reprogramadas
                            </span>

                            <i class="bi bi-calendar-event text-warning"></i>
                        </div>

                        <h2 class="mt-2 text-warning">
                            <c:out value="${totalReprogramadas}" default="0"/>
                        </h2>

                        <small class="text-muted">
                            Registros de reprogramación
                        </small>

                    </div>
                </div>
            </div>

        </div>

        <div class="card">
            <div class="card-body">

                <div class="row g-3 mb-4">

                    <div class="col-md-6 col-xl-4">

                        <label for="buscador"
                               class="form-label">
                            Buscar audiencia
                        </label>

                        <div class="input-group">

                            <span class="input-group-text">
                                <i class="bi bi-search"></i>
                            </span>

                            <input type="text"
                                   id="buscador"
                                   class="form-control"
                                   placeholder="Expediente, folio o nombre...">

                        </div>

                    </div>

                    <div class="col-md-6 col-xl-3">

                        <label for="filtroEstado"
                               class="form-label">
                            Estado
                        </label>

                        <select id="filtroEstado"
                                class="form-select">

                            <option value="">
                                Todos los estados
                            </option>

                            <option value="CELEBRADA">
                                Celebrada
                            </option>

                            <option value="SUSPENDIDA_POR_INASISTENCIA">
                                Suspendida
                            </option>

                            <option value="REPROGRAMADA">
                                Reprogramada
                            </option>

                            <option value="CONCLUIDA">
                                Expediente concluido
                            </option>

                        </select>

                    </div>

                    <div class="col-md-6 col-xl-3">

                        <label for="filtroMateria"
                               class="form-label">
                            Materia
                        </label>

                        <select id="filtroMateria"
                                class="form-select">

                            <option value="">
                                Todas las materias
                            </option>

                            <c:forEach var="materia"
                                       items="${materias}">

                                <option value="<c:out value='${materia}'/>">
                                    <c:out value="${materia}"/>
                                </option>

                            </c:forEach>

                        </select>

                    </div>

                    <div class="col-md-6 col-xl-2 d-flex align-items-end">

                        <button type="button"
                                id="btnLimpiarFiltros"
                                class="btn btn-outline-secondary w-100">

                            <i class="bi bi-arrow-counterclockwise"></i>
                            Limpiar

                        </button>

                    </div>

                    <div class="col-md-6 col-xl-3">

                        <label for="filtroFechaDesde"
                               class="form-label">
                            Fecha desde
                        </label>

                        <input type="date"
                               id="filtroFechaDesde"
                               class="form-control">

                    </div>

                    <div class="col-md-6 col-xl-3">

                        <label for="filtroFechaHasta"
                               class="form-label">
                            Fecha hasta
                        </label>

                        <input type="date"
                               id="filtroFechaHasta"
                               class="form-control">

                    </div>

                </div>

                <div id="errorFiltros"
                     class="alert alert-warning d-none"
                     role="alert">
                </div>

                <div class="table-responsive">

                    <table id="tablaHistorialAudiencias"
                           class="table aud-tabla align-middle">

                        <thead>
                        <tr>
                            <th>Expediente</th>
                            <th>Materia</th>
                            <th>Mesa</th>
                            <th>Fecha y hora</th>
                            <th>Estado de audiencia</th>
                            <th>Estado del expediente</th>
                            <th>Acciones</th>
                        </tr>
                        </thead>

                        <tbody>

                        <c:forEach var="registro"
                                   items="${historial}">

                            <c:set var="audiencia"
                                   value="${registro.audiencia}"/>

                            <tr class="aud-fila-historial"
                                data-id-audiencia="<c:out value='${audiencia.idAudiencia}'/>"
                                data-expediente="<c:out value='${audiencia.numExpediente}'/>"
                                data-folio="<c:out value='${audiencia.folio}'/>"
                                data-materia="<c:out value='${audiencia.materia}'/>"
                                data-mesa="<c:out value='${audiencia.mesa}'/>"
                                data-distrito="<c:out value='${audiencia.distrito}'/>"
                                data-juzgado="<c:out value='${audiencia.juzgado}'/>"
                                data-abogado="<c:out value='${audiencia.abogado}'/>"
                                data-demandante="<c:out value='${audiencia.demandante}'/>"
                                data-demandado="<c:out value='${audiencia.demandado}'/>"
                                data-descripcion="<c:out value='${audiencia.descripcion}'/>"
                                data-fecha-recepcion="<c:out value='${audiencia.fechaRecepcion}'/>"
                                data-fecha-hora="<c:out value='${audiencia.fechaHoraInicio}'/>"
                                data-fecha-inicio-real="<c:out value='${registro.fechaHoraInicioReal}'/>"
                                data-fecha-fin-real="<c:out value='${registro.fechaHoraFinReal}'/>"
                                data-estado="<c:out value='${audiencia.estado}'/>"
                                data-estado-expediente="<c:out value='${registro.estadoExpediente}'/>"
                                data-motivo="<c:out value='${registro.motivoReprogramacion}'/>">

                                <td>

                                    <strong>
                                        <c:out value="${audiencia.numExpediente}"/>
                                    </strong>

                                    <div class="small text-muted">
                                        Folio:
                                        <c:out value="${audiencia.folio}"/>
                                    </div>

                                </td>

                                <td>
                                    <c:out value="${audiencia.materia}"/>
                                </td>

                                <td>
                                    <c:out value="${audiencia.mesa}"/>
                                </td>

                                <td>

                                    <c:choose>

                                        <c:when test="${not empty audiencia.fechaHoraInicio}">

                                            <c:out value="${audiencia.fechaHoraInicio.toLocalDate()}"/>

                                            <div class="small text-muted">
                                                <c:out value="${audiencia.fechaHoraInicio.toLocalTime()}"/>
                                            </div>

                                        </c:when>

                                        <c:otherwise>
                                            <span class="text-muted">
                                                No registrada
                                            </span>
                                        </c:otherwise>

                                    </c:choose>

                                </td>

                                <td>

                                    <c:choose>

                                        <c:when test="${audiencia.estado eq 'CELEBRADA'}">

                                            <span class="aud-estado aud-estado-celebrada">
                                                Celebrada
                                            </span>

                                        </c:when>

                                        <c:when test="${audiencia.estado eq 'SUSPENDIDA_POR_INASISTENCIA'}">

                                            <span class="aud-estado aud-estado-suspendida">
                                                Suspendida
                                            </span>

                                        </c:when>

                                        <c:when test="${audiencia.estado eq 'REPROGRAMADA'}">

                                            <span class="aud-estado aud-estado-reprogramada">
                                                Reprogramada
                                            </span>

                                        </c:when>

                                        <c:otherwise>
                                            <c:out value="${audiencia.estado}"/>
                                        </c:otherwise>

                                    </c:choose>

                                </td>

                                <td>

                                    <c:choose>

                                        <c:when test="${registro.estadoExpediente eq 'CONCLUIDA'}">

                                            <span class="aud-estado aud-estado-concluida">
                                                Concluido
                                            </span>

                                        </c:when>

                                        <c:when test="${registro.estadoExpediente eq 'ACTIVA'}">

                                            <span class="aud-estado aud-estado-activo">
                                                Activo
                                            </span>

                                        </c:when>

                                        <c:otherwise>
                                            <c:out value="${registro.estadoExpediente}"/>
                                        </c:otherwise>

                                    </c:choose>

                                </td>

                                <td>

                                    <div class="d-flex flex-wrap gap-2">

                                        <button type="button"
                                                class="btn btn-sm aud-btn-detalles btnVerDetalles"
                                                data-bs-toggle="modal"
                                                data-bs-target="#modalDetalles">

                                            <i class="bi bi-eye"></i>
                                            Ver detalles

                                        </button>

                                        <c:if test="${registro.estadoExpediente eq 'CONCLUIDA' and registro.puedeConsultarPdf}">

                                            <c:url var="urlPdf"
                                                   value="/audiencias/expediente-pdf">

                                                <c:param name="idAudiencia"
                                                         value="${audiencia.idAudiencia}"/>

                                            </c:url>

                                            <c:url var="urlDescarga"
                                                   value="/audiencias/expediente-pdf">

                                                <c:param name="idAudiencia"
                                                         value="${audiencia.idAudiencia}"/>

                                                <c:param name="descargar"
                                                         value="true"/>

                                            </c:url>

                                            <a href="<c:out value='${urlPdf}'/>"
                                               target="_blank"
                                               rel="noopener noreferrer"
                                               class="btn btn-sm aud-btn-verde">

                                                <i class="bi bi-file-earmark-pdf"></i>
                                                Ver PDF

                                            </a>

                                            <a href="<c:out value='${urlDescarga}'/>"
                                               class="btn btn-sm btn-outline-secondary"
                                               title="Descargar PDF"
                                               aria-label="Descargar PDF">

                                                <i class="bi bi-download"></i>

                                            </a>

                                        </c:if>

                                    </div>

                                </td>

                            </tr>

                        </c:forEach>

                        <tr id="filaSinResultados"
                            class="${empty historial ? '' : 'd-none'}">

                            <td colspan="7"
                                class="text-center text-muted py-4">

                                <i class="bi bi-inbox fs-3"></i>

                                <p class="mb-0 mt-2">
                                    No se encontraron registros en el historial.
                                </p>

                            </td>

                        </tr>

                        </tbody>

                    </table>

                </div>

                <div class="d-flex justify-content-between align-items-center flex-wrap gap-2">

                    <span id="totalRegistros"
                          class="small text-muted">

                        Total de registros:
                        <c:out value="${totalHistorial}" default="0"/>

                    </span>

                    <nav aria-label="Paginación del historial">

                        <ul id="paginacion"
                            class="pagination pagination-sm mb-0">
                        </ul>

                    </nav>

                </div>

            </div>
        </div>

        <div class="modal fade aud-modal"
             id="modalDetalles"
             tabindex="-1"
             aria-labelledby="tituloDetalles"
             aria-hidden="true">

            <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">

                <div class="modal-content">

                    <div class="modal-header">

                        <h5 class="modal-title"
                            id="tituloDetalles">

                            <i class="bi bi-file-earmark-text"></i>
                            Detalles de la audiencia

                        </h5>

                        <button type="button"
                                class="btn-close btn-close-white"
                                data-bs-dismiss="modal"
                                aria-label="Cerrar">
                        </button>

                    </div>

                    <div class="modal-body">

                        <div class="alert alert-light border">

                            <i class="bi bi-lock"></i>

                            La información del historial es de solo consulta.

                        </div>

                        <h6 class="mb-3">
                            Información del expediente
                        </h6>

                        <div class="row g-3">

                            <div class="col-md-6">
                                <label class="form-label text-muted">
                                    Número de expediente
                                </label>

                                <p id="detalleExpediente"
                                   class="fw-semibold mb-0"></p>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label text-muted">
                                    Folio
                                </label>

                                <p id="detalleFolio"
                                   class="fw-semibold mb-0"></p>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label text-muted">
                                    Materia
                                </label>

                                <p id="detalleMateria"
                                   class="mb-0"></p>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label text-muted">
                                    Mesa
                                </label>

                                <p id="detalleMesa"
                                   class="mb-0"></p>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label text-muted">
                                    Distrito
                                </label>

                                <p id="detalleDistrito"
                                   class="mb-0"></p>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label text-muted">
                                    Juzgado
                                </label>

                                <p id="detalleJuzgado"
                                   class="mb-0"></p>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label text-muted">
                                    Abogado responsable
                                </label>

                                <p id="detalleAbogado"
                                   class="mb-0"></p>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label text-muted">
                                    Estado del expediente
                                </label>

                                <p id="detalleEstadoExpediente"
                                   class="fw-semibold mb-0"></p>
                            </div>

                        </div>

                        <hr>

                        <h6 class="mb-3">
                            Partes involucradas
                        </h6>

                        <div class="row g-3">

                            <div class="col-md-6">

                                <label class="form-label text-muted">
                                    Demandante
                                </label>

                                <p id="detalleDemandante"
                                   class="mb-0"></p>

                            </div>

                            <div class="col-md-6">

                                <label class="form-label text-muted">
                                    Demandado
                                </label>

                                <p id="detalleDemandado"
                                   class="mb-0"></p>

                            </div>

                            <div class="col-12">

                                <label class="form-label text-muted">
                                    Descripción de la demanda
                                </label>

                                <p id="detalleDescripcion"
                                   class="aud-texto-historial mb-0"></p>

                            </div>

                        </div>

                        <hr>

                        <h6 class="mb-3">
                            Información de la audiencia
                        </h6>

                        <div class="row g-3">

                            <div class="col-md-6">

                                <label class="form-label text-muted">
                                    Fecha de recepción
                                </label>

                                <p id="detalleFechaRecepcion"
                                   class="mb-0"></p>

                            </div>

                            <div class="col-md-6">

                                <label class="form-label text-muted">
                                    Fecha y hora programadas
                                </label>

                                <p id="detalleFechaHora"
                                   class="mb-0"></p>

                            </div>

                            <div class="col-md-6">

                                <label class="form-label text-muted">
                                    Fecha y hora de inicio real
                                </label>

                                <p id="detalleFechaInicioReal"
                                   class="mb-0"></p>

                            </div>

                            <div class="col-md-6">

                                <label class="form-label text-muted">
                                    Fecha y hora de finalización
                                </label>

                                <p id="detalleFechaFinReal"
                                   class="mb-0"></p>

                            </div>

                            <div class="col-md-6">

                                <label class="form-label text-muted">
                                    Estado de la audiencia
                                </label>

                                <p id="detalleEstado"
                                   class="fw-semibold mb-0"></p>

                            </div>

                            <div class="col-12 d-none"
                                 id="contenedorMotivo">

                                <label class="form-label text-muted">
                                    Motivo de suspensión o reprogramación
                                </label>

                                <p id="detalleMotivo"
                                   class="aud-texto-historial mb-0"></p>

                            </div>

                        </div>

                        <hr>

                        <h6 class="mb-3">
                            Desarrollo de la audiencia
                        </h6>

                        <div id="cargandoDetalles"
                             class="text-center py-4 d-none">

                            <div class="spinner-border text-success"
                                 role="status">
                                <span class="visually-hidden">
                                    Cargando...
                                </span>
                            </div>

                            <p class="text-muted mt-2 mb-0">
                                Consultando información...
                            </p>

                        </div>

                        <div id="errorDetalles"
                             class="alert alert-danger d-none"
                             role="alert">
                        </div>

                        <div id="contenidoDetallesHistorial"
                             class="d-none">

                            <h6 class="mb-3">
                                Participantes y asistencias
                            </h6>

                            <div class="table-responsive">

                                <table class="table aud-tabla">

                                    <thead>
                                    <tr>
                                        <th>Participante</th>
                                        <th>Rol</th>
                                        <th>Asistencia</th>
                                        <th>Motivo de ausencia</th>
                                    </tr>
                                    </thead>

                                    <tbody id="detalleParticipantes">
                                    </tbody>

                                </table>

                            </div>

                            <h6 class="mt-4 mb-3">
                                Acta de audiencia
                            </h6>

                            <div id="detalleActa"
                                 class="aud-acta-historial">
                            </div>

                        </div>

                    </div>

                    <div class="modal-footer">

                        <button type="button"
                                class="btn btn-outline-secondary"
                                data-bs-dismiss="modal">

                            Cerrar

                        </button>

                    </div>

                </div>

            </div>

        </div>

    </jsp:body>

</t:layout>