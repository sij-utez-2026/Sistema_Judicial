<%--
  Created by IntelliJ IDEA.
  User: jimeb
  Date: 27/11/2026
  Time: 11:08 p. m.
  To change this template use File | Settings | File Templates.
--%>
<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Mis audiencias"
          modulo="audiencias"
          seccion="mis-audiencias">

    <jsp:attribute name="estilos">
        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/recursos/audiencias/css/audiencias.css">
    </jsp:attribute>

  <jsp:attribute name="scripts">
        <script src="${pageContext.request.contextPath}/recursos/audiencias/js/misAudiencias.js"></script>
    </jsp:attribute>

  <jsp:body>

    <n:migas/>

    <div class="mb-4">
      <h2>Mis audiencias</h2>

      <p class="text-muted">
        Consulta, programa y gestiona tus audiencias asignadas.
      </p>
    </div>

    <c:if test="${not empty mensajeExito}">
      <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle"></i>
        <c:out value="${mensajeExito}"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
      </div>
    </c:if>

    <c:if test="${not empty mensajeError}">
      <div class="alert alert-danger" role="alert">
        <i class="bi bi-exclamation-circle"></i>
        <c:out value="${mensajeError}"/>
      </div>
    </c:if>

    <c:if test="${not empty mensajeErrorInicio}">
      <div class="alert alert-danger" role="alert">
        <i class="bi bi-exclamation-circle"></i>
        <c:out value="${mensajeErrorInicio}"/>
      </div>
    </c:if>

    <div class="row g-3 mb-4">

      <div class="col-md-6 col-xl-3">
        <div class="card h-100">
          <div class="card-body">

            <div class="d-flex justify-content-between">
                            <span class="text-muted">
                                Pendientes
                            </span>

              <i class="bi bi-clock text-warning"></i>
            </div>

            <h2 class="mt-2 text-warning">
              <c:out value="${totalPendientes}"/>
            </h2>

            <small class="text-muted">
              Pendientes de programar
            </small>

          </div>
        </div>
      </div>

      <div class="col-md-6 col-xl-3">
        <div class="card h-100">
          <div class="card-body">

            <div class="d-flex justify-content-between">
                            <span class="text-muted">
                                Programadas
                            </span>

              <i class="bi bi-calendar-check text-primary"></i>
            </div>

            <h2 class="mt-2 text-primary">
              <c:out value="${totalProgramadas}"/>
            </h2>

            <small class="text-muted">
              Con fecha y hora asignadas
            </small>

          </div>
        </div>
      </div>

      <div class="col-md-6 col-xl-3">
        <div class="card h-100">
          <div class="card-body">

            <div class="d-flex justify-content-between">
                            <span class="text-muted">
                                En proceso
                            </span>

              <i class="bi bi-file-earmark-text text-success"></i>
            </div>

            <h2 class="mt-2 text-success">
              <c:out value="${totalEnProceso}"/>
            </h2>

            <small class="text-muted">
              Audiencias iniciadas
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
              <c:out value="${totalSuspendidas}"/>
            </h2>

            <small class="text-muted">
              Pendientes de reprogramar
            </small>

          </div>
        </div>
      </div>

    </div>

    <div class="card">

      <div class="card-body">

        <div class="row g-3 mb-4">

          <div class="col-md-6">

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

          <div class="col-md-4">

            <label for="filtroEstado"
                   class="form-label">
              Estado
            </label>

            <select id="filtroEstado"
                    class="form-select">

              <option value="">
                Todos los estados
              </option>

              <option value="PENDIENTE">
                Pendiente
              </option>

              <option value="PROGRAMADA">
                Programada
              </option>

              <option value="EN_PROCESO">
                En proceso
              </option>

              <option value="SUSPENDIDA_POR_INASISTENCIA">
                Suspendida por inasistencia
              </option>

            </select>

          </div>

          <div class="col-md-2 d-flex align-items-end">

            <button type="button"
                    id="btnLimpiarFiltros"
                    class="btn btn-outline-secondary w-100">

              <i class="bi bi-arrow-counterclockwise"></i>
              Limpiar

            </button>

          </div>

        </div>

        <div class="table-responsive">

          <table id="tablaMisAudiencias"
                 class="table aud-tabla align-middle">

            <thead>
            <tr>
              <th>Expediente</th>
              <th>Materia</th>
              <th>Mesa</th>
              <th>Fecha y hora</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
            </thead>

            <tbody>

            <c:forEach var="audiencia"
                       items="${audiencias}">

              <tr class="aud-fila-audiencia"
                  data-estado="<c:out value='${audiencia.estado}'/>"
                  data-expediente="<c:out value='${audiencia.numExpediente}'/>"
                  data-folio="<c:out value='${audiencia.folio}'/>"
                  data-id-audiencia="<c:out value='${audiencia.idAudiencia}'/>"
                  data-materia="<c:out value='${audiencia.materia}'/>"
                  data-mesa="<c:out value='${audiencia.mesa}'/>"
                  data-distrito="<c:out value='${audiencia.distrito}'/>"
                  data-juzgado="<c:out value='${audiencia.juzgado}'/>"
                  data-abogado="<c:out value='${audiencia.abogado}'/>"
                  data-demandante="<c:out value='${audiencia.demandante}'/>"
                  data-demandado="<c:out value='${audiencia.demandado}'/>"
                  data-descripcion="<c:out value='${audiencia.descripcion}'/>"
                  data-fecha-recepcion="<c:out value='${audiencia.fechaRecepcion}'/>"
                  data-fecha-hora="<c:out value='${audiencia.fechaHoraInicio}'/>">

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
                                                    Sin programar
                                                </span>
                    </c:otherwise>

                  </c:choose>

                </td>

                <td>

                  <c:choose>

                    <c:when test="${audiencia.estado eq 'PENDIENTE'}">

                                                <span class="aud-estado aud-estado-pendiente">
                                                    Pendiente
                                                </span>

                    </c:when>

                    <c:when test="${audiencia.estado eq 'PROGRAMADA'}">

                                                <span class="aud-estado aud-estado-programada">
                                                    Programada
                                                </span>

                    </c:when>

                    <c:when test="${audiencia.estado eq 'EN_PROCESO'}">

                                                <span class="badge bg-success">
                                                    En proceso
                                                </span>

                    </c:when>

                    <c:when test="${audiencia.estado eq 'SUSPENDIDA_POR_INASISTENCIA'}">

                                                <span class="badge bg-danger">
                                                    Suspendida
                                                </span>

                    </c:when>

                    <c:otherwise>

                      <c:out value="${audiencia.estado}"/>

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

                    <c:choose>

                      <c:when test="${audiencia.estado eq 'PENDIENTE'}">

                        <button type="button"
                                class="btn btn-sm aud-btn-verde btnProgramar"
                                data-bs-toggle="modal"
                                data-bs-target="#modalProgramar">

                          <i class="bi bi-calendar-plus"></i>
                          Programar

                        </button>

                      </c:when>

                      <c:when test="${audiencia.estado eq 'PROGRAMADA'}">

                        <form method="post"
                              class="d-inline formIniciarAudiencia"
                              action="${pageContext.request.contextPath}/audiencias/mis-audiencias">
                          <n:csrf/>
                          <input type="hidden" name="accion" value="iniciar">
                          <input type="hidden" name="idAudiencia"
                                 value="<c:out value='${audiencia.idAudiencia}'/>">
                          <button type="submit"
                                  class="btn btn-sm aud-btn-verde btnIniciar">
                            <i class="bi bi-play-circle"></i>
                            Iniciar
                          </button>
                        </form>

                        <button type="button"
                                class="btn btn-sm aud-btn-verde btnReprogramar"
                                data-bs-toggle="modal"
                                data-bs-target="#modalProgramar">

                          <i class="bi bi-calendar-event"></i>
                          Reprogramar

                        </button>

                      </c:when>

                      <c:when test="${audiencia.estado eq 'EN_PROCESO'}">

                        <a href="${pageContext.request.contextPath}/audiencias/desarrollo?idAudiencia=${audiencia.idAudiencia}"
                           class="btn btn-sm aud-btn-verde btnContinuar">

                          <i class="bi bi-arrow-right-circle"></i>
                          Continuar

                        </a>

                      </c:when>
                      <c:when test="${audiencia.estado eq 'SUSPENDIDA_POR_INASISTENCIA'}">

                        <button type="button"
                                class="btn btn-sm aud-btn-verde btnReprogramar"
                                data-bs-toggle="modal"
                                data-bs-target="#modalProgramar">

                          <i class="bi bi-calendar-event"></i>
                          Reprogramar

                        </button>

                      </c:when>

                    </c:choose>

                  </div>

                </td>

              </tr>

            </c:forEach>

            <tr id="filaSinResultados"
                class="${empty audiencias ? '' : 'd-none'}">

              <td colspan="6"
                  class="text-center text-muted py-4">

                <i class="bi bi-inbox fs-3"></i>

                <p class="mb-0 mt-2">
                  No se encontraron audiencias.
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
                        <c:out value="${totalAudiencias}"/>

                    </span>

          <nav aria-label="Paginación de audiencias">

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

              Detalles de la audiencia

            </h5>

            <button type="button"
                    class="btn-close"
                    data-bs-dismiss="modal"
                    aria-label="Cerrar">
            </button>

          </div>

          <div class="modal-body">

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

              <div class="col-12">
                <label class="form-label text-muted">
                  Abogado responsable
                </label>

                <p id="detalleAbogado"
                   class="mb-0"></p>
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
                  Descripción
                </label>

                <p id="detalleDescripcion"
                   class="mb-0"></p>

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
                  Estado
                </label>

                <p id="detalleEstado"
                   class="fw-semibold mb-0"></p>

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

    <div class="modal fade aud-modal"
         id="modalProgramar"
         tabindex="-1"
         aria-labelledby="tituloProgramar"
         aria-hidden="true"
         data-reabrir="${not empty mensajeError}">
      <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
        <%-- El <form> ES el .modal-content: Bootstrap necesita header, body y footer como hijos directos para
             desplazar solo el cuerpo. Con un <form> en medio, el pie (Cancelar / Programar) quedaba cortado. --%>
        <form id="formProgramar" class="modal-content" method="post"
              action="${pageContext.request.contextPath}/audiencias/mis-audiencias">
            <n:csrf/>

            <input type="hidden"
                   name="accion"
                   id="accionProgramacion"
                   value="${param.accion eq 'reprogramar' ? 'reprogramar' : 'programar'}">

            <input type="hidden"
                   name="idAudiencia"
                   id="idAudienciaProgramacion"
                   value="<c:out value='${param.idAudiencia}'/>">

            <input type="hidden"
                   name="numExpediente"
                   id="numExpedienteProgramacion"
                   value="<c:out value='${expedienteProgramacion}'/>">

            <div class="modal-header">
              <h5 class="modal-title" id="tituloProgramar">Programar audiencia</h5>
              <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
            </div>

            <div class="modal-body">
              <c:if test="${not empty mensajeError}">
                <div class="alert alert-danger" id="errorProgramacionServidor" role="alert">
                  <c:out value="${mensajeError}"/>
                </div>
              </c:if>
              <div id="mensajeErrorProgramacion" class="alert alert-danger d-none" role="alert"></div>
              <h6 class="mb-3">Información del expediente</h6>
              <div class="row g-3">
                <div class="col-md-6">
                  <label class="form-label text-muted">Número de expediente</label>
                  <p id="programarExpediente" class="fw-semibold mb-0"></p>
                </div>
                <div class="col-md-6">
                  <label class="form-label text-muted">Folio</label>
                  <p id="programarFolio" class="fw-semibold mb-0"></p>
                </div>
                <div class="col-md-6">
                  <label class="form-label text-muted">Materia</label>
                  <p id="programarMateria" class="fw-semibold mb-0"></p>
                </div>
                <div class="col-md-6">
                  <label class="form-label text-muted">Mesa</label>
                  <p id="programarMesa" class="fw-semibold mb-0"></p>
                </div>
                <div class="col-md-6">
                  <label class="form-label text-muted">Demandante</label>
                  <p id="programarDemandante" class="fw-semibold mb-0"></p>
                </div>
                <div class="col-md-6">
                  <label class="form-label text-muted">Demandado</label>
                  <p id="programarDemandado" class="fw-semibold mb-0"></p>
                </div>
              </div>
              <hr>
              <h6 class="mb-3" id="subtituloProgramacion">
                Programación de audiencia
              </h6>

              <div class="alert alert-warning d-none"
                   id="avisoReprogramacion">

                <i class="bi bi-exclamation-triangle"></i>

                La audiencia anterior se conservará en el historial
                y se registrará una nueva audiencia con la fecha
                y hora seleccionadas.

              </div>
              <p class="small text-muted"><span class="text-danger">*</span> Campos obligatorios</p>
              <div class="row g-3">
                <div class="col-md-6">
                  <label for="fechaProgramacion" class="form-label">
                    Fecha de audiencia <span class="text-danger">*</span>
                  </label>
                  <input type="date" class="form-control" id="fechaProgramacion" name="fecha"
                         value="<c:out value='${fechaProgramacion}'/>" required>
                </div>
                <div class="col-md-6">
                  <label for="horaProgramacion" class="form-label">
                    Hora de audiencia <span class="text-danger">*</span>
                  </label>
                  <input type="time" class="form-control" id="horaProgramacion" name="hora"
                         value="<c:out value='${horaProgramacion}'/>" required>
                </div>
              </div>
              <div class="alert alert-light border mt-3 mb-0">
                <i class="bi bi-clock"></i>
                <strong>Duración estimada: 1 hora</strong>
                <p class="small text-muted mb-0">El sistema verificará la disponibilidad del horario antes de guardar.</p>
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancelar</button>
              <button type="submit" id="btnGuardarProgramacion" class="btn aud-btn-verde">
                <i class="bi bi-calendar-check"></i> Programar audiencia
              </button>
            </div>
        </form>
      </div>
    </div>

  </jsp:body>

</t:layout>
