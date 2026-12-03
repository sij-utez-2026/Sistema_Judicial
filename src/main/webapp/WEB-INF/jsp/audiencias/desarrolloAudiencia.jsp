<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Desarrollo de audiencia"
          modulo="audiencias"
          seccion="mis-audiencias">

    <jsp:attribute name="estilos">
        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/recursos/audiencias/css/audiencias.css?v=2">
    </jsp:attribute>

    <jsp:attribute name="scripts">
        <script src="${pageContext.request.contextPath}/recursos/audiencias/js/desarrolloAudiencia.js?v=3"></script>
    </jsp:attribute>

    <jsp:body>

        <n:migas/>

        <div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">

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

                <div class="d-flex justify-content-between align-items-center mb-4">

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

                <div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-3">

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
                                            Sí
                                        </c:when>

                                        <c:otherwise>
                                            No
                                        </c:otherwise>

                                    </c:choose>

                                </td>

                                <td>

                                    <c:choose>

                                        <c:when test="${participante.asistencia eq null}">
                                            <span class="badge bg-secondary">
                                                Pendiente
                                            </span>
                                        </c:when>

                                        <c:when test="${participante.asistencia eq true}">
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
                                    <c:out value="${participante.motivoAusencia}"
                                           default="—"/>
                                </td>

                                <td>

                                    <button type="button"
                                            class="btn btn-sm btn-outline-secondary btnAsistencia"
                                            data-bs-toggle="modal"
                                            data-bs-target="#modalAsistencia">

                                        <i class="bi bi-pencil-square"></i>
                                        Registrar asistencia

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

                <div class="d-flex justify-content-between align-items-center flex-wrap gap-3">

                    <div>

                        <h5 class="mb-1">
                            <i class="bi bi-person-badge"></i>
                            Solicitud de perito
                        </h5>

                        <p class="text-muted small mb-2">
                            Solicita un perito para la audiencia
                            cuando sea necesario.
                        </p>

                        <div>

                            <strong>Estado:</strong>

                            <c:choose>

                                <c:when test="${empty estadoSolicitudPerito}">

                                    <span class="badge bg-secondary">
                                        Sin solicitud
                                    </span>

                                </c:when>

                                <c:when test="${estadoSolicitudPerito eq 'Dictamen Entregado'}">

                                    <span class="badge bg-success">
                                        Dictamen entregado
                                    </span>

                                </c:when>

                                <c:when test="${estadoSolicitudPerito eq 'Cancelado'}">

                                    <span class="badge bg-danger">
                                        Cancelado
                                    </span>

                                </c:when>

                                <c:otherwise>

                                    <span class="badge bg-info text-dark">
                                        <c:out value="${estadoSolicitudPerito}"/>
                                    </span>

                                </c:otherwise>

                            </c:choose>

                        </div>

                        <%-- Dictamen entregado por el perito (contrato de Peritajes, docs/CONTRATOS.md 5.2) --%>
                        <c:if test="${not empty dictamenesPerito}">

                            <button type="button"
                                    id="btnVerDictamen"
                                    class="btn btn-sm aud-btn-verde mt-3"
                                    data-bs-toggle="modal"
                                    data-bs-target="#modalDictamenPerito">

                                <i class="bi bi-file-earmark-text"></i>
                                Ver dictamen

                            </button>

                        </c:if>

                    </div>

                    <c:choose>

                        <c:when test="${solicitudPeritoActiva}">

                            <button type="button"
                                    id="btnSolicitarPerito"
                                    class="btn btn-outline-secondary"
                                    disabled>

                                <i class="bi bi-hourglass-split"></i>
                                Solicitud activa

                            </button>

                        </c:when>

                        <c:otherwise>

                            <button type="button"
                                    id="btnSolicitarPerito"
                                    class="btn aud-btn-verde"
                                    data-bs-toggle="modal"
                                    data-bs-target="#modalSolicitarPerito">

                                <i class="bi bi-person-plus"></i>
                                Solicitar perito

                            </button>

                        </c:otherwise>

                    </c:choose>

                </div>

                <c:if test="${solicitudPeritoActiva}">

                    <div class="alert alert-info mt-3 mb-0">

                        <i class="bi bi-info-circle"></i>

                        Ya existe una solicitud de perito activa
                        para este expediente.

                        El módulo de Peritajes se encargará
                        de realizar la asignación correspondiente.

                    </div>

                </c:if>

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
                    <h5 class="mb-2"><i class="bi bi-file-earmark-text"></i> Acta de audiencia</h5>
                    <p class="text-muted small mb-3">Redacta el desarrollo completo de la audiencia, incluyendo declaraciones, intervenciones, acuerdos y observaciones.</p>
                    <div class="aud-contenedor-editor">

                        <div id="barraHerramientasActa"
                             class="aud-barra-editor">

                            <div class="aud-grupo-editor">

                                <select id="fuenteActa"
                                        class="form-select form-select-sm w-auto"
                                        aria-label="Tipo de letra">

                                    <option value="Arial">Arial</option>
                                    <option value="Georgia">Georgia</option>
                                    <option value="Times New Roman" selected>
                                        Times New Roman
                                    </option>
                                    <option value="Verdana">Verdana</option>
                                    <option value="Calibri">Calibri</option>

                                </select>

                                <select id="tamanoActa"
                                        class="form-select form-select-sm w-auto"
                                        aria-label="Tamaño de letra">

                                    <option value="1">8 pt</option>
                                    <option value="2">10 pt</option>
                                    <option value="3" selected>12 pt</option>
                                    <option value="4">14 pt</option>
                                    <option value="5">18 pt</option>
                                    <option value="6">24 pt</option>
                                    <option value="7">36 pt</option>

                                </select>

                            </div>

                            <div class="aud-grupo-editor">

                                <button type="button"
                                        class="aud-btn-editor"
                                        data-comando="bold"
                                        title="Negrita"
                                        aria-label="Negrita">
                                    <b>B</b>
                                </button>

                                <button type="button"
                                        class="aud-btn-editor"
                                        data-comando="italic"
                                        title="Cursiva"
                                        aria-label="Cursiva">
                                    <i>I</i>
                                </button>

                                <button type="button"
                                        class="aud-btn-editor"
                                        data-comando="underline"
                                        title="Subrayado"
                                        aria-label="Subrayado">
                                    <u>U</u>
                                </button>

                                <button type="button"
                                        class="aud-btn-editor"
                                        data-comando="strikeThrough"
                                        title="Tachado"
                                        aria-label="Tachado">
                                    <s>S</s>
                                </button>

                            </div>

                            <div class="aud-grupo-editor">

                                <label for="colorTextoActa"
                                       class="aud-etiqueta-editor">
                                    Color
                                </label>

                                <input type="color"
                                       id="colorTextoActa"
                                       class="aud-color-editor"
                                       value="#000000"
                                       aria-label="Color de texto">

                                <label for="colorFondoActa"
                                       class="aud-etiqueta-editor">
                                    Resaltar
                                </label>

                                <input type="color"
                                       id="colorFondoActa"
                                       class="aud-color-editor"
                                       value="#ffff00"
                                       aria-label="Resaltar texto">

                            </div>

                            <div class="aud-grupo-editor">

                                <button type="button"
                                        class="aud-btn-editor"
                                        data-comando="justifyLeft"
                                        title="Alinear a la izquierda"
                                        aria-label="Alinear a la izquierda">

                <span class="aud-icono-alinear aud-alinear-izquierda">
                    <span></span>
                    <span></span>
                    <span></span>
                    <span></span>
                </span>

                                </button>

                                <button type="button"
                                        class="aud-btn-editor"
                                        data-comando="justifyCenter"
                                        title="Centrar"
                                        aria-label="Centrar">

                <span class="aud-icono-alinear aud-alinear-centro">
                    <span></span>
                    <span></span>
                    <span></span>
                    <span></span>
                </span>

                                </button>

                                <button type="button"
                                        class="aud-btn-editor"
                                        data-comando="justifyRight"
                                        title="Alinear a la derecha"
                                        aria-label="Alinear a la derecha">

                <span class="aud-icono-alinear aud-alinear-derecha">
                    <span></span>
                    <span></span>
                    <span></span>
                    <span></span>
                </span>

                                </button>

                                <button type="button"
                                        class="aud-btn-editor"
                                        data-comando="justifyFull"
                                        title="Justificar"
                                        aria-label="Justificar">

                <span class="aud-icono-alinear aud-alinear-justificado">
                    <span></span>
                    <span></span>
                    <span></span>
                    <span></span>
                </span>

                                </button>

                            </div>

                            <div class="aud-grupo-editor">

                                <button type="button"
                                        class="aud-btn-editor aud-btn-editor-texto"
                                        data-comando="insertUnorderedList"
                                        title="Lista con viñetas">
                                    • Lista
                                </button>

                                <button type="button"
                                        class="aud-btn-editor aud-btn-editor-texto"
                                        data-comando="insertOrderedList"
                                        title="Lista numerada">
                                    1. Lista
                                </button>

                            </div>

                            <div class="aud-grupo-editor">

                                <button type="button"
                                        class="aud-btn-editor"
                                        data-comando="undo"
                                        title="Deshacer"
                                        aria-label="Deshacer">
                                    ↶
                                </button>

                                <button type="button"
                                        class="aud-btn-editor"
                                        data-comando="redo"
                                        title="Rehacer"
                                        aria-label="Rehacer">
                                    ↷
                                </button>

                                <button type="button"
                                        class="aud-btn-editor aud-btn-editor-texto"
                                        data-comando="removeFormat"
                                        title="Quitar formato">
                                    Quitar formato
                                </button>

                            </div>

                        </div>

                        <div id="editorActa"
                             class="aud-editor-acta"
                             contenteditable="true"
                             role="textbox"
                             aria-label="Desarrollo completo de la audiencia"
                             aria-multiline="true"
                             data-placeholder="Comienza a redactar el desarrollo de la audiencia..."
                             spellcheck="true"></div>

                    </div>
                    <textarea id="actaAudiencia" name="actaAudiencia" hidden><c:out value="${desarrollo.actaAudiencia}"/></textarea>
                    <textarea id="declaracionDemandante" name="declaracionDemandante" hidden><c:out value="${desarrollo.declaracionDemandante}"/></textarea>
                    <textarea id="declaracionDemandado" name="declaracionDemandado" hidden><c:out value="${desarrollo.declaracionDemandado}"/></textarea>
                    <textarea id="declaracionRepresentantes" name="declaracionRepresentantes" hidden><c:out value="${desarrollo.declaracionRepresentantes}"/></textarea>
                    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mt-3">
                        <div id="estadoGuardadoActa" class="text-muted small" role="status" aria-live="polite">Guardado automático pendiente de inicializar</div>
                        <small id="contadorActa" class="d-none"></small>
                    </div>
                    <div id="errorActa" class="alert alert-danger d-none mt-3" role="alert"></div>
                </div>
            </div>

            <div class="d-flex justify-content-end flex-wrap gap-2 mb-4">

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
                        data-bs-toggle="modal"
                        data-bs-target="#modalFinalizarAudiencia"
                        data-ausencias="${tieneAusenciasObligatorias}"
                        data-pendientes="${tieneAsistenciasPendientes}">

                    <i class="bi bi-check-circle"></i>
                    Finalizar audiencia

                </button>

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

                                <i class="bi bi-person-plus"></i>
                                Agregar participante

                            </h5>

                            <button type="button"
                                    class="btn-close"
                                    data-bs-dismiss="modal"
                                    aria-label="Cerrar">
                            </button>

                        </div>

                        <div class="modal-body">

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
                                        Selecciona una opción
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

                            <div class="form-check mb-3">

                                <input class="form-check-input"
                                       type="checkbox"
                                       id="obligatorio"
                                       name="obligatorio"
                                       value="true"
                                       checked>

                                <label class="form-check-label"
                                       for="obligatorio">

                                    Participación obligatoria

                                </label>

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
                                        name="asistencia"
                                        id="asistencia"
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
             id="modalSolicitarPerito"
             tabindex="-1"
             aria-labelledby="tituloSolicitarPerito"
             aria-hidden="true">

            <div class="modal-dialog modal-dialog-centered">

                <div class="modal-content">

                    <form method="post"
                          id="formSolicitarPerito"
                          action="${pageContext.request.contextPath}/audiencias/desarrollo">

                        <n:csrf/>

                        <input type="hidden"
                               name="accion"
                               value="solicitarPerito">

                        <input type="hidden"
                               name="idAudiencia"
                               value="${audiencia.idAudiencia}">

                        <div class="modal-header">

                            <h5 class="modal-title"
                                id="tituloSolicitarPerito">

                                <i class="bi bi-person-badge"></i>
                                Solicitar perito

                            </h5>

                            <button type="button"
                                    class="btn-close"
                                    data-bs-dismiss="modal"
                                    aria-label="Cerrar">
                            </button>

                        </div>

                        <div class="modal-body">

                            <p>
                                ¿Deseas solicitar un perito
                                para esta audiencia?
                            </p>

                            <div class="border rounded p-3 mb-3">

                                <div class="mb-3">

                                    <label class="text-muted small">
                                        Número de expediente
                                    </label>

                                    <p class="fw-semibold mb-0">
                                        <c:out value="${audiencia.numExpediente}"/>
                                    </p>

                                </div>

                                <div class="mb-3">

                                    <label class="text-muted small">
                                        Folio
                                    </label>

                                    <p class="fw-semibold mb-0">
                                        <c:out value="${audiencia.folio}"/>
                                    </p>

                                </div>

                                <div>

                                    <label class="text-muted small">
                                        Materia
                                    </label>

                                    <p class="fw-semibold mb-0">
                                        <c:out value="${audiencia.materia}"/>
                                    </p>

                                </div>

                            </div>

                            <div class="alert alert-info">

                                <i class="bi bi-info-circle"></i>

                                La solicitud será enviada al módulo
                                de Peritajes, donde se realizará
                                la asignación del perito.

                            </div>

                            <div class="alert alert-danger d-none"
                                 id="errorSolicitudPerito"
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
                                    id="btnConfirmarSolicitudPerito">

                                <i class="bi bi-send"></i>
                                Enviar solicitud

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
                                          placeholder="Describe el motivo de suspensión..."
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

        <div class="modal fade"
             id="modalFinalizarAudiencia"
             tabindex="-1"
             aria-labelledby="tituloFinalizar"
             aria-hidden="true">

            <div class="modal-dialog modal-dialog-centered modal-lg">

                <div class="modal-content">

                    <form method="post"
                          id="formFinalizarAudiencia"
                          action="${pageContext.request.contextPath}/audiencias/desarrollo">

                        <n:csrf/>

                        <input type="hidden"
                               name="accion"
                               id="accionFinalizacion"
                               value="finalizarAudiencia">

                        <input type="hidden"
                               name="idAudiencia"
                               value="${audiencia.idAudiencia}">

                        <div class="modal-header">

                            <h5 class="modal-title"
                                id="tituloFinalizar">

                                <i class="bi bi-check-circle"></i>
                                Finalizar audiencia

                            </h5>

                            <button type="button"
                                    class="btn-close"
                                    data-bs-dismiss="modal"
                                    aria-label="Cerrar">
                            </button>

                        </div>

                        <div class="modal-body">

                            <div class="border rounded p-3 mb-3">

                                <label class="text-muted small">
                                    Número de expediente
                                </label>

                                <p class="fw-semibold mb-0">
                                    <c:out value="${audiencia.numExpediente}"/>
                                </p>

                            </div>

                            <p class="fw-semibold">

                                ¿Se llegó a una resolución
                                definitiva de la demanda?

                            </p>

                            <div class="border rounded p-3 mb-3">

                                <div class="form-check">

                                    <input class="form-check-input"
                                           type="radio"
                                           name="tipoFinalizacion"
                                           id="soloAudiencia"
                                           value="audiencia"
                                           checked>

                                    <label class="form-check-label fw-semibold"
                                           for="soloAudiencia">

                                        Finalizar únicamente la audiencia

                                    </label>

                                </div>

                                <small class="text-muted">

                                    El expediente permanecerá activo
                                    para programar nuevas audiencias.

                                </small>

                            </div>

                            <div class="border rounded p-3 mb-3">

                                <div class="form-check">

                                    <input class="form-check-input"
                                           type="radio"
                                           name="tipoFinalizacion"
                                           id="concluirDemanda"
                                           value="demanda">

                                    <label class="form-check-label fw-semibold"
                                           for="concluirDemanda">

                                        Concluir la demanda

                                    </label>

                                </div>

                                <small class="text-muted">

                                    Se registrará la resolución
                                    definitiva y se concluirá
                                    el expediente.

                                </small>

                            </div>

                            <div id="contenedorResolucion"
                                 class="d-none">

                                <div class="mb-3">

                                    <label for="sentido"
                                           class="form-label">

                                        Sentido de la resolución
                                        <span class="text-danger">*</span>

                                    </label>

                                    <select class="form-select"
                                            name="sentido"
                                            id="sentido"
                                            disabled>

                                        <option value="">
                                            Selecciona una opción
                                        </option>

                                        <option value="FAVOR_DEMANDANTE">
                                            A favor del demandante
                                        </option>

                                        <option value="FAVOR_DEMANDADO">
                                            A favor del demandado
                                        </option>

                                        <option value="ACUERDO_PARTES">
                                            Acuerdo entre las partes
                                        </option>

                                    </select>

                                </div>

                                <div class="mb-3">

                                    <label for="resolucion"
                                           class="form-label">

                                        Resolución definitiva
                                        <span class="text-danger">*</span>

                                    </label>

                                    <textarea class="form-control"
                                              name="resolucion"
                                              id="resolucion"
                                              rows="8"
                                              maxlength="16000"
                                              placeholder="Redacta la resolución definitiva de la demanda..."
                                              disabled></textarea>

                                    <div class="text-end text-muted mt-1">

                                        <small id="contadorResolucion">
                                            0 / 16000
                                        </small>

                                    </div>

                                </div>

                                <div class="alert alert-light border">

                                    <i class="bi bi-file-earmark-pdf"></i>

                                    <strong>Documento final del expediente</strong>

                                    <p class="small mt-2 mb-3">

                                        Puedes consultar una vista previa opcional del documento. Una vez concluida la demanda, podrás consultar y descargar el PDF desde Historial.

                                    </p>

                                    <button type="button"
                                            class="btn btn-outline-success w-100"
                                            id="btnVistaPreviaPdf"
                                            disabled>

                                        <i class="bi bi-eye"></i>
                                        Vista previa del documento

                                    </button>

                                    <div id="estadoVistaPrevia"
                                         class="small text-muted mt-2"
                                         role="status"
                                         aria-live="polite">

                                        Completa la resolución para generar
                                        la vista previa.

                                    </div>

                                </div>

                            </div>

                            <div id="errorFinalizacion" class="alert alert-danger d-none" role="alert"></div>
                            <div id="avisoRevisionPdf" class="d-none"></div>
                        </div>

                        <div class="modal-footer">

                            <button type="button"
                                    class="btn btn-outline-secondary"
                                    data-bs-dismiss="modal">

                                Cancelar

                            </button>

                            <button type="submit"
                                    class="btn aud-btn-verde"
                                    id="btnConfirmarFinalizacion" disabled>

                                Finalizar audiencia

                            </button>

                        </div>

                    </form>

                </div>

            </div>

        </div>

        <div class="modal fade"
             id="modalVistaPreviaPdf"
             tabindex="-1"
             aria-labelledby="tituloVistaPreviaPdf"
             aria-hidden="true">

            <div class="modal-dialog modal-xl modal-dialog-centered modal-dialog-scrollable">

                <div class="modal-content">

                    <div class="modal-header">

                        <div>

                            <h5 class="modal-title"
                                id="tituloVistaPreviaPdf">

                                <i class="bi bi-file-earmark-pdf"></i>
                                Vista previa del expediente

                            </h5>

                            <small class="text-muted">

                                Expediente:
                                <c:out value="${audiencia.numExpediente}"/>

                            </small>

                        </div>

                        <button type="button"
                                class="btn-close"
                                id="btnCerrarVistaPrevia"
                                aria-label="Cerrar">

                        </button>

                    </div>

                    <div class="modal-body">

                        <div class="alert alert-info">

                            <i class="bi bi-info-circle"></i>

                            Este documento es preliminar.
                            La demanda todavía no ha sido concluida.

                            Revisa la información antes de confirmar.

                        </div>

                        <div id="cargandoVistaPrevia"
                             class="text-center py-5 d-none"
                             role="status">

                            <div class="spinner-border text-success">
                            </div>

                            <p class="text-muted mt-3 mb-0">

                                Generando vista previa del expediente...

                            </p>

                        </div>

                        <div id="errorVistaPrevia"
                             class="alert alert-danger d-none"
                             role="alert">

                        </div>

                        <iframe id="visorVistaPreviaPdf"
                                class="w-100 border rounded d-none"
                                title="Vista previa del PDF del expediente"
                                style="height: 65vh; min-height: 350px;">

                        </iframe>

                    </div>

                    <div class="modal-footer">

                        <button type="button"
                                class="btn btn-outline-secondary"
                                id="btnEditarActaVistaPrevia">

                            <i class="bi bi-pencil-square"></i>
                            Editar acta

                        </button>

                        <button type="button"
                                class="btn btn-outline-secondary"
                                id="btnEditarResolucionVistaPrevia">

                            <i class="bi bi-pencil"></i>
                            Editar resolución

                        </button>

                        <button type="button"
                                class="btn aud-btn-verde"
                                id="btnConfirmarConclusionPdf"
                                disabled>

                            <i class="bi bi-check-circle"></i>
                            Confirmar conclusión

                        </button>

                    </div>

                </div>

            </div>

        </div>

        <%-- ===== Dictamen del perito (solo lectura) =====
             dictamenesPerito: dictámenes ENTREGADOS del expediente, de Peritajes (DictamenConsultaApi).
             contenidoHtml() ya viene limpio con Jsoup: es la única excepción a c:out (ARQUITECTURA 16.8). --%>
        <c:if test="${not empty dictamenesPerito}">

            <div class="modal fade aud-modal"
                 id="modalDictamenPerito"
                 tabindex="-1"
                 aria-labelledby="tituloDictamenPerito"
                 aria-hidden="true">

                <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">

                    <div class="modal-content">

                        <div class="modal-header">

                            <div>

                                <h5 class="modal-title"
                                    id="tituloDictamenPerito">

                                    <i class="bi bi-file-earmark-text"></i>
                                    Dictamen pericial

                                </h5>

                                <small>
                                    Expediente:
                                    <c:out value="${audiencia.numExpediente}"/>
                                </small>

                            </div>

                            <button type="button"
                                    class="btn-close btn-close-white"
                                    data-bs-dismiss="modal"
                                    aria-label="Cerrar">
                            </button>

                        </div>

                        <div class="modal-body">

                            <c:forEach var="dictamen" items="${dictamenesPerito}" varStatus="vuelta">

                                <section class="${vuelta.last ? '' : 'border-bottom pb-4 mb-4'}">

                                    <div class="row g-3 mb-3">

                                        <div class="col-md-6">
                                            <div class="aud-dato-audiencia">
                                                <small>Perito</small>
                                                <strong><c:out value="${dictamen.peritoNombre()}"/></strong>
                                            </div>
                                        </div>

                                        <div class="col-md-6">
                                            <div class="aud-dato-audiencia">
                                                <small>Materia</small>
                                                <strong><c:out value="${dictamen.materia()}"/></strong>
                                            </div>
                                        </div>

                                        <div class="col-md-6">
                                            <div class="aud-dato-audiencia">
                                                <small>Entregado</small>
                                                <strong><c:out value="${dictamen.fechaEntregaTexto()}"/></strong>
                                            </div>
                                        </div>

                                        <div class="col-md-6">
                                            <div class="aud-dato-audiencia">
                                                <small>Folio del peritaje</small>
                                                <strong><c:out value="${dictamen.folioPeritaje()}"/></strong>
                                            </div>
                                        </div>

                                    </div>

                                    <h6 class="mb-2">Contenido del dictamen</h6>

                                    <div class="aud-dictamen-contenido">
                                        <c:choose>
                                            <c:when test="${empty dictamen.contenidoHtml()}">
                                                <p class="text-muted mb-0">El perito no capturó texto en el dictamen.</p>
                                            </c:when>
                                            <c:otherwise>
                                                ${dictamen.contenidoHtml()}
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                    <c:if test="${not empty dictamen.archivos()}">

                                        <h6 class="mt-3 mb-2">Archivos anexos</h6>

                                        <ul class="list-unstyled mb-0">
                                            <c:forEach var="archivo" items="${dictamen.archivos()}">
                                                <li>
                                                    <i class="bi bi-paperclip"></i>
                                                    <c:out value="${archivo}"/>
                                                </li>
                                            </c:forEach>
                                        </ul>

                                        <p class="small text-muted mt-1 mb-0">
                                            Los archivos los resguarda el módulo de Peritajes.
                                        </p>

                                    </c:if>

                                </section>

                            </c:forEach>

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

        </c:if>

    </jsp:body>

</t:layout>
