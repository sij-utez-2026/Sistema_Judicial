<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Audiencias recibidas"
          modulo="audiencias"
          seccion="recibidas">

  <link rel="stylesheet"
        href="<c:url value='/recursos/audiencias/css/audiencias.css'/>">

  <n:migas/>

  <div class="mb-4">

    <h2>Audiencias recibidas</h2>

    <p class="text-muted">
      Consulta y supervisa los expedientes recibidos
      desde Oficialía de Partes.
    </p>

  </div>

  <div class="row g-3 mb-4">

    <div class="col-md-4">

      <div class="card border-0 shadow-sm h-100">

        <div class="card-body">

          <div class="d-flex justify-content-between">

            <div>
              <p class="text-muted mb-1">
                Total recibidas
              </p>

              <h3>${totalRecibidas}</h3>
            </div>

            <i class="bi bi-folder2-open fs-2"></i>

          </div>

        </div>

      </div>

    </div>

    <div class="col-md-4">

      <div class="card border-0 shadow-sm h-100">

        <div class="card-body">

          <div class="d-flex justify-content-between">

            <div>
              <p class="text-muted mb-1">
                Pendientes
              </p>

              <h3>${totalPendientes}</h3>
            </div>

            <i class="bi bi-clock fs-2 text-warning"></i>

          </div>

        </div>

      </div>

    </div>

    <div class="col-md-4">

      <div class="card border-0 shadow-sm h-100">

        <div class="card-body">

          <div class="d-flex justify-content-between">

            <div>
              <p class="text-muted mb-1">
                Programadas
              </p>

              <h3>${totalProgramadas}</h3>
            </div>

            <i class="bi bi-calendar-check fs-2 text-success"></i>

          </div>

        </div>

      </div>

    </div>

  </div>

  <div class="card border-0 shadow-sm">

    <div class="card-body">

      <div class="row g-3 mb-4">

        <div class="col-md-6">

          <input type="search"
                 class="form-control"
                 id="buscador"
                 placeholder="Buscar expediente, mesa o abogado...">

        </div>

        <div class="col-md-3">

          <select class="form-select"
                  id="filtroMateria">

            <option value="">
              Todas las materias
            </option>

            <c:forEach var="materia" items="${materias}">

              <option value="<c:out value='${materia.nombre}'/>">

                <c:out value="${materia.nombre}"/>

              </option>

            </c:forEach>

          </select>

        </div>

        <div class="col-md-3">

          <select class="form-select"
                  id="filtroEstado">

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

            <option value="CELEBRADA">
              Celebrada
            </option>

            <option value="SUSPENDIDA_POR_INASISTENCIA">
              Suspendida
            </option>

            <option value="REPROGRAMADA">
              Reprogramada
            </option>

          </select>

        </div>

      </div>

      <div class="table-responsive">

        <table class="table aud-tabla align-middle">

          <thead>

          <tr>
            <th>Expediente</th>
            <th>Materia</th>
            <th>Mesa</th>
            <th>Abogado</th>
            <th>Fecha de recepción</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>

          </thead>

          <tbody id="tablaAudiencias">

          <c:forEach var="audiencia" items="${audiencias}">

            <tr class="aud-fila-audiencia"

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
                data-recepcion="${audiencia.fechaRecepcion}"
                data-programacion="${audiencia.fechaHoraInicio}"
                data-estado="${audiencia.estado}">

              <td>
                <c:out value="${audiencia.numExpediente}"/>
              </td>

              <td>
                <c:out value="${audiencia.materia}"/>
              </td>

              <td>
                <c:out value="${audiencia.mesa}"/>
              </td>

              <td>
                <c:out value="${audiencia.abogado}"/>
              </td>

              <td class="fecha-recepcion">
                  ${audiencia.fechaRecepcion}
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

                                        <span class="badge bg-info text-dark">
                                            En proceso
                                        </span>

                  </c:when>

                  <c:when test="${audiencia.estado eq 'CELEBRADA'}">

                                        <span class="aud-estado aud-estado-activo">
                                            Celebrada
                                        </span>

                  </c:when>

                  <c:when test="${audiencia.estado eq 'SUSPENDIDA_POR_INASISTENCIA'}">

                                        <span class="aud-estado aud-estado-inactivo">
                                            Suspendida
                                        </span>

                  </c:when>

                  <c:when test="${audiencia.estado eq 'REPROGRAMADA'}">

                                        <span class="badge bg-secondary">
                                            Reprogramada
                                        </span>

                  </c:when>

                  <c:otherwise>

                    <c:out value="${audiencia.estado}"/>

                  </c:otherwise>

                </c:choose>

              </td>

              <td>

                <button type="button"
                        class="btn aud-btn-detalles btnVerDetalles"
                        title="Ver detalles"
                        aria-label="Ver detalles">

                  <i class="bi bi-eye" aria-hidden="true"></i>
                  Ver detalles

                </button>

              </td>

            </tr>

          </c:forEach>

          <tr id="filaSinResultados" class="d-none">

            <td colspan="7"
                class="text-center py-4 text-muted">

              No se encontraron audiencias.

            </td>

          </tr>

          </tbody>

        </table>

      </div>

      <div class="d-flex justify-content-between align-items-center">

                <span id="totalRegistros"
                      class="text-muted">
                </span>

        <div id="paginacion"
             class="d-flex gap-1">
        </div>

      </div>

    </div>

  </div>

  <div class="modal fade aud-modal"
       id="modalDetalles"
       tabindex="-1"
       aria-labelledby="tituloDetalles">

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

          <div class="row g-3 mb-4">

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Expediente
                </small>

                <p id="detalleExpediente" class="mb-0"></p>

              </div>

            </div>

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Folio
                </small>

                <p id="detalleFolio" class="mb-0"></p>

              </div>

            </div>

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Materia
                </small>

                <p id="detalleMateria" class="mb-0"></p>

              </div>

            </div>

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Estado
                </small>

                <p id="detalleEstado" class="mb-0"></p>

              </div>

            </div>

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Fecha de recepción
                </small>

                <p id="detalleRecepcion" class="mb-0"></p>

              </div>

            </div>

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Fecha y hora programada
                </small>

                <p id="detalleProgramacion" class="mb-0"></p>

              </div>

            </div>

          </div>

          <hr>

          <h6 class="mb-3">
            Información de la mesa
          </h6>

          <div class="row g-3 mb-4">

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Mesa asignada
                </small>

                <p id="detalleMesa" class="mb-0"></p>

              </div>

            </div>

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Abogado responsable de la mesa
                </small>

                <p id="detalleAbogado" class="mb-0"></p>

              </div>

            </div>

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Distrito
                </small>

                <p id="detalleDistrito" class="mb-0"></p>

              </div>

            </div>

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Juzgado
                </small>

                <p id="detalleJuzgado" class="mb-0"></p>

              </div>

            </div>

          </div>

          <hr>

          <h6 class="mb-3">
            Información de las partes
          </h6>

          <div class="row g-3">

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Demandante
                </small>

                <p id="detalleDemandante" class="mb-0"></p>

              </div>

            </div>

            <div class="col-md-6">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Demandado
                </small>

                <p id="detalleDemandado" class="mb-0"></p>

              </div>

            </div>

            <div class="col-12">

              <div class="aud-dato-audiencia">

                <small class="text-muted">
                  Descripción de la demanda
                </small>

                <p id="detalleDescripcion" class="mb-0"></p>

              </div>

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

  <script src="<c:url value='/recursos/audiencias/js/audienciasRecibidas.js'/>"
          defer>
  </script>

</t:layout>
