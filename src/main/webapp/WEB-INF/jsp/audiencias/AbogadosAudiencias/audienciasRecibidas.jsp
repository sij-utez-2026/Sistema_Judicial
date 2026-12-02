<%--
  Created by IntelliJ IDEA.
  User: jimeb
  Date: 30/11/2026
  Time: 03:41 p. m.
  To change this template use File | Settings | File Templates.
--%>
<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Desarrollo de audiencia"
          modulo="audiencias"
          seccion="mis-audiencias">

    <jsp:attribute name="estilos">
        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/recursos/audiencias/css/audiencias.css">
    </jsp:attribute>

  <jsp:attribute name="scripts">
        <script src="${pageContext.request.contextPath}/recursos/audiencias/js/desarrolloAudiencia.js"></script>
    </jsp:attribute>

  <jsp:body>

    <n:migas/>

    <div class="d-flex justify-content-between
                    align-items-center flex-wrap gap-3 mb-4">

      <div>
        <h2>Desarrollo de audiencia</h2>

        <p class="text-muted mb-0">
          Registra los participantes, la asistencia
          y el desarrollo de la audiencia.
        </p>
      </div>

      <a href="${pageContext.request.contextPath}/audiencias/mis-audiencias"
         class="btn btn-outline-secondary">

        <i class="bi bi-arrow-left"></i>
        Volver a mis audiencias

      </a>

    </div>

    <c:if test="${not empty mensajeError}">

      <div class="alert alert-danger" role="alert">

        <i class="bi bi-exclamation-circle"></i>

        <c:out value="${mensajeError}"/>

      </div>

    </c:if>

    <c:if test="${not empty mensajeExito}">

      <div class="alert alert-success" role="alert">

        <i class="bi bi-check-circle"></i>

        <c:out value="${mensajeExito}"/>

      </div>

    </c:if>

    <div class="card mb-4">

      <div class="card-body">

        <div class="d-flex justify-content-between
                            align-items-center mb-4">

          <h5 class="mb-0">

            <i class="bi bi-folder2-open"></i>

            Información de la audiencia

          </h5>

          <span class="badge bg-warning text-dark">
                        En proceso
                    </span>

        </div>

        <div class="row g-4">

          <div class="col-md-4">

            <label class="text-muted small">
              Número de expediente
            </label>

            <p class="fw-semibold mb-0">
              <c:out value="${audiencia.numExpediente}"/>
            </p>

          </div>

          <div class="col-md-4">

            <label class="text-muted small">
              Folio
            </label>

            <p class="fw-semibold mb-0">
              <c:out value="${audiencia.folio}"/>
            </p>

          </div>

          <div class="col-md-4">

            <label class="text-muted small">
              Materia
            </label>

            <p class="fw-semibold mb-0">
              <c:out value="${audiencia.materia}"/>
            </p>

          </div>

          <div class="col-md-4">

            <label class="text-muted small">
              Distrito judicial
            </label>

            <p class="fw-semibold mb-0">
              <c:out value="${audiencia.distrito}"/>
            </p>

          </div>

          <div class="col-md-4">

            <label class="text-muted small">
              Juzgado
            </label>

            <p class="fw-semibold mb-0">
              <c:out value="${audiencia.juzgado}"/>
            </p>

          </div>

          <div class="col-md-4">

            <label class="text-muted small">
              Mesa asignada
            </label>

            <p class="fw-semibold mb-0">
              <c:out value="${audiencia.mesa}"/>
            </p>

          </div>

          <div class="col-md-4">

            <label class="text-muted small">
              Abogado responsable
            </label>

            <p class="fw-semibold mb-0">
              <c:out value="${audiencia.abogado}"/>
            </p>

          </div>

          <div class="col-md-4">

            <label class="text-muted small">
              Fecha y hora programada
            </label>

            <p class="fw-semibold mb-0 fechaAudiencia">

              <c:out value="${audiencia.fechaHoraInicio}"
                     default="Sin información"/>

            </p>

          </div>

          <div class="col-md-4">

            <label class="text-muted small">
              Fecha y hora real de inicio
            </label>

            <p class="fw-semibold mb-0 fechaAudiencia">

              <c:out value="${desarrollo.fechaHoraInicioReal}"
                     default="Sin información"/>

            </p>

          </div>

          <div class="col-md-6">

            <label class="text-muted small">
              Demandante
            </label>

            <p class="fw-semibold mb-0">
              <c:out value="${audiencia.demandante}"/>
            </p>

          </div>

          <div class="col-md-6">

            <label class="text-muted small">
              Demandado
            </label>

            <p class="fw-semibold mb-0">
              <c:out value="${audiencia.demandado}"/>
            </p>

          </div>

          <div class="col-12">

            <label class="text-muted small">
              Descripción de la demanda
            </label>

            <p class="mb-0">
              <c:out value="${audiencia.descripcion}"/>
            </p>

          </div>

        </div>

      </div>

    </div>

    <div class="card mb-4">

      <div class="card-body">

        <div class="d-flex justify-content-between
                            align-items-center flex-wrap gap-3 mb-3">

          <div>

            <h5 class="mb-1">

              <i class="bi bi-people"></i>

              Participantes y asistencia

            </h5>

            <p class="text-muted small mb-0">
              Registra la presencia de cada participante.
            </p>

          </div>

          <button type="button"
                  class="btn aud-btn-verde"
                  data-bs-toggle="modal"
                  data-bs-target="#modalParticipante">

            <i class="bi bi-person-plus"></i>

            Agregar nuevo participante

          </button>

        </div>

        <c:if test="${tieneAusenciasObligatorias}">

          <div class="alert alert-warning">

            <i class="bi bi-exclamation-triangle"></i>

            Existen participantes obligatorios ausentes.
            Revisa si es necesario suspender la audiencia.

          </div>

        </c:if>

        <c:if test="${tieneAsistenciasPendientes}">

          <div class="alert alert-info">

            <i class="bi bi-info-circle"></i>

            Hay participantes con asistencia pendiente
            de registrar.

          </div>

        </c:if>

        <div class="table-responsive">

          <table class="table aud-tabla align-middle"
                 id="tablaParticipantes">

            <thead>

            <tr>
              <th>Nombre completo</th>
              <th>Rol</th>
              <th>Obligatorio</th>
              <th>Asistencia</th>
              <th>Motivo de ausencia</th>
              <th>Acciones</th>
            </tr>

            </thead>

            <tbody>

            <c:forEach var="participante"
                       items="${participantes}">

              <tr class="filaParticipante"

                  data-id-participante="${participante.idParticipante}"

                  data-nombre="<c:out value='${participante.nombre} ${participante.apellidoPaterno} ${participante.apellidoMaterno}'/>"

                  data-asistencia="<c:out value='${participante.asistencia}'/>"

                  data-motivo="<c:out value='${participante.motivoAusencia}'/>">

                <td>

                  <c:out value="${participante.nombre}"/>

                  <c:out value="${participante.apellidoPaterno}"/>

                  <c:out value="${participante.apellidoMaterno}"/>

                </td>

                <td>

                  <c:choose>

                    <c:when test="${participante.rolParticipante eq 'DEMANDANTE'}">
                      Demandante
                    </c:when>

                    <c:when test="${participante.rolParticipante eq 'DEMANDADO'}">
                      Demandado
                    </c:when>

                    <c:when test="${participante.rolParticipante eq 'REP_LEGAL'}">
                      Representante legal
                    </c:when>

                    <c:when test="${participante.rolParticipante eq 'PERITO'}">
                      Perito
                    </c:when>

                    <c:when test="${participante.rolParticipante eq 'TESTIGO'}">
                      Testigo
                    </c:when>

                    <c:otherwise>
                      Otro
                    </c:otherwise>

                  </c:choose>

                </td>

                <td>

                  <c:choose>

                    <c:when test="${participante.obligatorio}">

                                                <span class="badge bg-light text-dark">
                                                    Sí
                                                </span>

                    </c:when>

                    <c:otherwise>

                                                <span class="text-muted">
                                                    No
                                                </span>

                    </c:otherwise>

                  </c:choose>

                </td>

                <td>

                  <c:choose>

                    <c:when test="${participante.asistencia eq null}">

                                                <span class="badge bg-warning text-dark">
                                                    Pendiente
                                                </span>

                    </c:when>

                    <c:when test="${participante.asistencia}">

                                                <span class="badge bg-success">
                                                    Presente
                                                </span>

                    </c:when>

                    <c:otherwise>

                                                <span class="badge bg-danger">
                                                    Ausente
                                                </span>

                    </c:otherwise>

                  </c:choose>

                </td>

                <td>

                  <c:choose>

                    <c:when test="${not empty participante.motivoAusencia}">

                      <c:out value="${participante.motivoAusencia}"/>

                    </c:when>

                    <c:otherwise>

                                                <span class="text-muted">
                                                    —
                                                </span>

                    </c:otherwise>

                  </c:choose>

                </td>

                <td>

                  <button type="button"
                          class="btn btn-sm aud-btn-detalles btnAsistencia"
                          data-bs-toggle="modal"
                          data-bs-target="#modalAsistencia">

                    <i class="bi bi-person-check"></i>

                    Asistencia

                  </button>

                </td>

              </tr>

            </c:forEach>

            <c:if test="${empty participantes}">

              <tr>

                <td colspan="6"
                    class="text-center text-muted py-4">

                  No hay participantes registrados.

                </td>

              </tr>

            </c:if>

            </tbody>

          </table>

        </div>

      </div>

    </div>

    <div class="card mb-4">

      <div class="card-body">

        <div class="d-flex justify-content-between
                            align-items-center flex-wrap gap-3">

          <div>

            <h5>

              <i class="bi bi-person-badge"></i>

              Solicitud de peritos

            </h5>

            <p class="text-muted mb-0">

              Solicita la intervención de un perito
              cuando sea necesario.

            </p>

          </div>

          <div>
            <p class="mb-2">Estado: <strong><c:out value="${estadoSolicitudPerito}" default="Sin solicitud"/></strong></p>
            <c:if test="${not solicitudPeritoActiva}">
              <form method="post" id="formSolicitarPerito"
                    action="${pageContext.request.contextPath}/audiencias/desarrollo">
                <n:csrf/>
                <input type="hidden" name="accion" value="solicitarPerito">
                <input type="hidden" name="idAudiencia" value="${audiencia.idAudiencia}">
                <button type="submit" class="btn aud-btn-verde" id="btnSolicitarPerito">
                  <i class="bi bi-person-plus"></i> Solicitar perito
                </button>
                <div class="alert alert-danger d-none mt-2" id="errorSolicitudPerito" role="alert"></div>
              </form>
            </c:if>
            <c:if test="${solicitudPeritoActiva}">
              <p class="text-muted mb-0">La asignación corresponde al módulo de Peritajes.</p>
            </c:if>
          </div>

        </div>

      </div>

    </div>

    <form method="post"
          id="formGuardarActa"
          action="${pageContext.request.contextPath}/audiencias/desarrollo">

      <n:csrf/>

      <input type="hidden"
             name="accion"
             value="guardarActa">

      <input type="hidden"
             name="idAudiencia"
             value="${audiencia.idAudiencia}">

      <div class="card mb-4">

        <div class="card-body">

          <h5 class="mb-3">

            <i class="bi bi-chat-left-text"></i>

            Declaraciones

          </h5>

          <div class="mb-3">

            <label for="declaracionDemandante"
                   class="form-label">

              Declaración del demandante

            </label>

            <textarea class="form-control"
                      id="declaracionDemandante"
                      name="declaracionDemandante"
                      rows="4"
                      maxlength="16000"
                      placeholder="Registra la declaración del demandante..."><c:out value="${desarrollo.declaracionDemandante}"/></textarea>

          </div>

          <div class="mb-3">

            <label for="declaracionDemandado"
                   class="form-label">

              Declaración del demandado

            </label>

            <textarea class="form-control"
                      id="declaracionDemandado"
                      name="declaracionDemandado"
                      rows="4"
                      maxlength="16000"
                      placeholder="Registra la declaración del demandado..."><c:out value="${desarrollo.declaracionDemandado}"/></textarea>

          </div>

          <div>

            <label for="declaracionRepresentantes"
                   class="form-label">

              Declaraciones de los representantes legales

            </label>

            <textarea class="form-control"
                      id="declaracionRepresentantes"
                      name="declaracionRepresentantes"
                      rows="4"
                      maxlength="16000"
                      placeholder="Registra las intervenciones de los representantes legales..."><c:out value="${desarrollo.declaracionRepresentantes}"/></textarea>

          </div>

        </div>

      </div>

      <div class="card mb-4">

        <div class="card-body">

          <h5 class="mb-2">

            <i class="bi bi-file-earmark-text"></i>

            Acta de audiencia

          </h5>

          <p class="text-muted small">

            Registra los acontecimientos, intervenciones
            y acuerdos realizados durante la audiencia.

          </p>

          <label for="actaAudiencia"
                 class="form-label">

            Desarrollo del acta

          </label>

          <textarea class="form-control"
                    id="actaAudiencia"
                    name="actaAudiencia"
                    rows="14"
                    maxlength="100000"
                    placeholder="Comienza a redactar el acta de audiencia..."><c:out value="${desarrollo.actaAudiencia}"/></textarea>

          <div class="d-flex justify-content-between mt-2">

            <small class="text-muted">

              Puedes guardar el acta como borrador.

            </small>

            <small class="text-muted"
                   id="contadorActa">

              0 caracteres

            </small>

          </div>

        </div>

      </div>

      <div class="card mb-4">

        <div class="card-body">

          <div class="d-flex justify-content-end
                                flex-wrap gap-2">

            <button type="submit"
                    class="btn btn-outline-secondary"
                    id="btnGuardarActa">

              <i class="bi bi-floppy"></i>

              Guardar avances

            </button>

            <button type="button"
                    class="btn btn-outline-warning"
                    id="btnSuspenderAudiencia"
                    data-bs-toggle="modal"
                    data-bs-target="#modalSuspenderAudiencia"
                    data-ausencias="${tieneAusenciasObligatorias}"
                    data-pendientes="${tieneAsistenciasPendientes}">

              <i class="bi bi-pause-circle"></i>

              Suspender audiencia

            </button>

            <button type="button"
                    class="btn aud-btn-verde"
                    id="btnFinalizarAudiencia"
                    disabled>

              <i class="bi bi-check-circle"></i>

              Finalizar audiencia

            </button>

          </div>

        </div>

      </div>

    </form>

    <div class="modal fade"
         id="modalParticipante"
         tabindex="-1"
         aria-labelledby="tituloParticipante"
         aria-hidden="true">

      <div class="modal-dialog modal-dialog-centered">

        <div class="modal-content">

          <form method="post"
                id="formParticipante"
                action="${pageContext.request.contextPath}/audiencias/desarrollo">

            <n:csrf/>

            <input type="hidden"
                   name="accion"
                   value="registrarParticipante">

            <input type="hidden"
                   name="idAudiencia"
                   value="${audiencia.idAudiencia}">

            <div class="modal-header">

              <h5 class="modal-title"
                  id="tituloParticipante">

                Agregar nuevo participante

              </h5>

              <button type="button"
                      class="btn-close"
                      data-bs-dismiss="modal"
                      aria-label="Cerrar">

              </button>

            </div>

            <div class="modal-body">

              <p class="text-muted small">

                <span class="text-danger">*</span>

                Campos obligatorios

              </p>

              <div class="mb-3">

                <label for="nombre"
                       class="form-label">

                  Nombre

                  <span class="text-danger">*</span>

                </label>

                <input type="text"
                       class="form-control"
                       id="nombre"
                       name="nombre"
                       maxlength="50"
                       required>

              </div>

              <div class="mb-3">

                <label for="apellidoPaterno"
                       class="form-label">

                  Apellido paterno

                  <span class="text-danger">*</span>

                </label>

                <input type="text"
                       class="form-control"
                       id="apellidoPaterno"
                       name="apellidoPaterno"
                       maxlength="50"
                       required>

              </div>

              <div class="mb-3">

                <label for="apellidoMaterno"
                       class="form-label">

                  Apellido materno

                </label>

                <input type="text"
                       class="form-control"
                       id="apellidoMaterno"
                       name="apellidoMaterno"
                       maxlength="50">

              </div>

              <div class="mb-3">

                <label for="rolParticipante"
                       class="form-label">

                  Rol del participante

                  <span class="text-danger">*</span>

                </label>

                <select class="form-select"
                        id="rolParticipante"
                        name="rolParticipante"
                        required>

                  <option value="">
                    Selecciona un rol
                  </option>

                  <option value="REP_LEGAL">
                    Representante legal
                  </option>

                  <option value="PERITO">
                    Perito
                  </option>

                  <option value="TESTIGO">
                    Testigo
                  </option>

                  <option value="OTRO">
                    Otro
                  </option>

                </select>

              </div>

              <div class="mb-3">

                <label for="obligatorio"
                       class="form-label">

                  ¿Su presencia es obligatoria?

                  <span class="text-danger">*</span>

                </label>

                <select class="form-select"
                        id="obligatorio"
                        name="obligatorio"
                        required>

                  <option value="">
                    Selecciona una opción
                  </option>

                  <option value="true">
                    Sí
                  </option>

                  <option value="false">
                    No
                  </option>

                </select>

              </div>

              <div class="alert alert-danger d-none"
                   id="errorParticipante"
                   role="alert">

              </div>

            </div>

            <div class="modal-footer">

              <button type="button"
                      class="btn btn-outline-secondary"
                      data-bs-dismiss="modal">

                Cancelar

              </button>

              <button type="submit"
                      class="btn aud-btn-verde"
                      id="btnGuardarParticipante">

                <i class="bi bi-check-lg"></i>

                Guardar participante

              </button>

            </div>

          </form>

        </div>

      </div>

    </div>

    <div class="modal fade"
         id="modalAsistencia"
         tabindex="-1"
         aria-labelledby="tituloAsistencia"
         aria-hidden="true">

      <div class="modal-dialog modal-dialog-centered">

        <div class="modal-content">

          <form method="post"
                id="formAsistencia"
                action="${pageContext.request.contextPath}/audiencias/desarrollo">

            <n:csrf/>

            <input type="hidden"
                   name="accion"
                   value="registrarAsistencia">

            <input type="hidden"
                   name="idAudiencia"
                   value="${audiencia.idAudiencia}">

            <input type="hidden"
                   name="idParticipante"
                   id="idParticipanteAsistencia">

            <div class="modal-header">

              <h5 class="modal-title"
                  id="tituloAsistencia">

                Registrar asistencia

              </h5>

              <button type="button"
                      class="btn-close"
                      data-bs-dismiss="modal"
                      aria-label="Cerrar">

              </button>

            </div>

            <div class="modal-body">

              <p class="text-muted small">

                <span class="text-danger">*</span>

                Campos obligatorios

              </p>

              <div class="mb-3">

                <label class="form-label">
                  Participante
                </label>

                <p class="fw-semibold"
                   id="nombreParticipanteAsistencia">

                </p>

              </div>

              <div class="mb-3">

                <label for="asistencia"
                       class="form-label">

                  Asistencia

                  <span class="text-danger">*</span>

                </label>

                <select class="form-select"
                        id="asistencia"
                        name="asistencia"
                        required>

                  <option value="">
                    Selecciona una opción
                  </option>

                  <option value="true">
                    Presente
                  </option>

                  <option value="false">
                    Ausente
                  </option>

                </select>

              </div>

              <div class="mb-3 d-none"
                   id="contenedorMotivoAusencia">

                <label for="motivoAusencia"
                       class="form-label">

                  Motivo de ausencia

                  <span class="text-danger">*</span>

                </label>

                <textarea class="form-control"
                          id="motivoAusencia"
                          name="motivoAusencia"
                          rows="4"
                          maxlength="500"
                          placeholder="Describe el motivo de ausencia..."></textarea>

              </div>

              <div class="alert alert-danger d-none"
                   id="errorAsistencia"
                   role="alert">

              </div>

            </div>

            <div class="modal-footer">

              <button type="button"
                      class="btn btn-outline-secondary"
                      data-bs-dismiss="modal">

                Cancelar

              </button>

              <button type="submit"
                      class="btn aud-btn-verde"
                      id="btnGuardarAsistencia">

                <i class="bi bi-check-lg"></i>

                Guardar asistencia

              </button>

            </div>

          </form>

        </div>

      </div>

    </div>

    <div class="modal fade"
         id="modalSuspenderAudiencia"
         tabindex="-1"
         aria-labelledby="tituloSuspenderAudiencia"
         aria-hidden="true">

      <div class="modal-dialog modal-dialog-centered">

        <div class="modal-content">

          <form method="post"
                id="formSuspenderAudiencia"
                action="${pageContext.request.contextPath}/audiencias/desarrollo">

            <n:csrf/>

            <input type="hidden"
                   name="accion"
                   value="suspenderAudiencia">

            <input type="hidden"
                   name="idAudiencia"
                   value="${audiencia.idAudiencia}">

            <div class="modal-header">

              <h5 class="modal-title"
                  id="tituloSuspenderAudiencia">

                <i class="bi bi-pause-circle"></i>

                Suspender audiencia

              </h5>

              <button type="button"
                      class="btn-close"
                      data-bs-dismiss="modal"
                      aria-label="Cerrar">

              </button>

            </div>

            <div class="modal-body">

              <div class="alert alert-warning">

                <i class="bi bi-exclamation-triangle"></i>

                La audiencia será suspendida por
                inasistencia y deberá reprogramarse
                posteriormente.

              </div>

              <div class="mb-3">

                <label class="form-label">
                  Número de expediente
                </label>

                <p class="fw-semibold">

                  <c:out value="${audiencia.numExpediente}"/>

                </p>

              </div>

              <div class="mb-3">

                <label class="form-label">
                  Participantes obligatorios ausentes
                </label>

                <ul class="mb-0">

                  <c:forEach var="participante"
                             items="${participantes}">

                    <c:if test="${participante.obligatorio
                                    and participante.asistencia eq false}">

                      <li>

                        <c:out value="${participante.nombre}"/>

                        <c:out value="${participante.apellidoPaterno}"/>

                        <c:out value="${participante.apellidoMaterno}"/>

                      </li>

                    </c:if>

                  </c:forEach>

                </ul>

                <c:if test="${not tieneAusenciasObligatorias}">

                  <p class="text-muted">

                    No existen participantes
                    obligatorios ausentes.

                  </p>

                </c:if>

              </div>

              <div class="mb-3">

                <label for="motivoSuspension"
                       class="form-label">

                  Motivo de suspensión

                  <span class="text-danger">*</span>

                </label>

                <textarea class="form-control"
                          id="motivoSuspension"
                          name="motivoSuspension"
                          rows="5"
                          maxlength="16000"
                          placeholder="Describe el motivo por el cual se suspende la audiencia..."
                          required></textarea>

              </div>

              <p class="text-muted small mb-0">

                Los avances previamente guardados
                se conservarán en el historial
                de la audiencia.

              </p>

              <div class="alert alert-danger d-none mt-3"
                   id="errorSuspension"
                   role="alert">

              </div>

            </div>

            <div class="modal-footer">

              <button type="button"
                      class="btn btn-outline-secondary"
                      data-bs-dismiss="modal">

                Cancelar

              </button>

              <button type="submit"
                      class="btn btn-warning"
                      id="btnConfirmarSuspension">

                <i class="bi bi-pause-circle"></i>

                Confirmar suspensión

              </button>

            </div>

          </form>

        </div>

      </div>

    </div>

  </jsp:body>

</t:layout>
