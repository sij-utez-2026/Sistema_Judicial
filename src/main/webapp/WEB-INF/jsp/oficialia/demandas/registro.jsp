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
    <title>Registrar demanda · Oficialía de Partes</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<c:url value='/recursos/nucleo/css/estilos.css?v=2'/>">
    <link rel="stylesheet" href="<c:url value='/recursos/oficialia/css/oficialia.css?v=2'/>">
</head>
<body class="sij-body">
<div class="sij-app">
    <jsp:include page="../sidebarOperativo.jsp">
        <jsp:param name="active" value="registrar"/>
    </jsp:include>

    <div class="sij-contenido">
        <jsp:include page="../topbarOperativo.jsp"/>

        <main class="sij-main" id="contenido">
            <n:mensajes/>

            <nav aria-label="Ruta de navegación" class="sij-migas">
                <a href="<c:url value='/oficialia'/>">Inicio</a>
                <span aria-hidden="true">›</span>
                <span>Registrar demanda</span>
            </nav>

            <div class="mb-4">
                <h1 class="sij-titulo mt-0 mb-1">Registrar demanda</h1>
                <p class="sij-descripcion mb-0">Captura la información de la demanda recibida; el folio se genera automáticamente al guardar.</p>
            </div>

            <c:if test="${not empty errorGeneral}">
                <div class="alert alert-danger mb-3" role="alert">
                    <c:out value="${errorGeneral}"/>
                </div>
            </c:if>

            <c:if test="${mostrarAlertaDuplicado and not empty duplicados}">
                <div class="ofi-duplicity-alert mb-4" role="alert">
                    <div class="fw-bold mb-1">
                        Alerta de posible duplicidad detectada en la misma materia
                    </div>
                    <p class="small text-muted mb-2">
                        Se encontraron demandas registradas en la misma materia que coinciden en nombre, RFC o CURP.
                        Verifica los registros antes de confirmar:
                    </p>
                    <div class="d-flex flex-column gap-2 mb-3">
                        <c:forEach var="dup" items="${duplicados}">
                            <div class="ofi-dup-card">
                                <div class="d-flex justify-content-between align-items-center gap-2 mb-1">
                                    <strong>
                                        <c:out value="${dup.folio}"/> · <c:out value="${dup.materia}"/> (<c:out value="${dup.tipoTexto}"/>)
                                    </strong>
                                    <span class="ofi-badge-estado ${dup.procedente ? 'ofi-badge-procedente' : (dup.improcedente ? 'ofi-badge-improcedente' : 'ofi-badge-pendiente')}">
                                        <c:out value="${dup.estadoTexto}"/> · <c:out value="${dup.fechaTexto}"/>
                                    </span>
                                </div>
                                <div>
                                    Demandante: <strong><c:out value="${dup.demandanteTexto}"/></strong>
                                    <c:if test="${not empty dup.demandante and not empty dup.demandante.rfcOCurpTexto}">
                                        [<c:out value="${dup.demandante.rfcOCurpTexto}"/>]
                                    </c:if>
                                    &nbsp;|&nbsp;
                                    Demandado: <strong><c:out value="${dup.demandadoTexto}"/></strong>
                                    <c:if test="${not empty dup.demandado and not empty dup.demandado.rfcOCurpTexto}">
                                        [<c:out value="${dup.demandado.rfcOCurpTexto}"/>]
                                    </c:if>
                                </div>
                                <div class="small text-muted mt-1"><c:out value="${dup.descripcion}"/></div>
                            </div>
                        </c:forEach>
                    </div>
                    <div class="d-flex flex-wrap align-items-center justify-content-between gap-2">
                        <span class="small text-muted">
                            Si confirmas que no es un duplicado (y vuelves a seleccionar tus archivos PDF si aplica), presiona confirmar.
                        </span>
                        <button type="submit" form="form-registrar-demanda" name="confirmarDuplicado" value="true"
                                class="btn btn-sij-primario btn-sm">
                            Registrar de todos modos
                        </button>
                    </div>
                </div>
            </c:if>

            <form id="form-registrar-demanda" method="post" action="<c:url value='/oficialia/demandas/nueva'/>"
                  enctype="multipart/form-data" class="ofi-form-card">
                <n:csrf/>

                <div class="ofi-form-header">
                    <h2 class="h6 fw-bold mb-0">Recepción del asunto</h2>
                    <div class="sij-texto-chico">Los campos marcados con * son obligatorios.</div>
                </div>

                <!-- Paso 1 -->
                <div class="ofi-form-step">
                    <div class="d-flex align-items-start gap-2 mb-3">
                        <span class="ofi-step-num">1</span>
                        <div>
                            <h3 class="h6 fw-bold mb-0">Datos generales</h3>
                            <div class="sij-texto-chico">Información general de la demanda recibida.</div>
                        </div>
                    </div>

                    <div class="row g-3">
                        <div class="col-md-6">
                            <label for="claveMateria" class="form-label fw-semibold small">Materia *</label>
                            <select id="claveMateria" name="claveMateria" class="form-select" required>
                                <option value="">Selecciona una materia</option>
                                <c:forEach var="m" items="${materias}">
                                    <option value="<c:out value='${m.clave}'/>" ${claveMateria eq m.clave ? 'selected' : ''}>
                                        <c:out value="${m.nombre}"/>
                                    </option>
                                </c:forEach>
                            </select>
                            <c:if test="${not empty errorMateria}">
                                <div class="text-danger small mt-1"><c:out value="${errorMateria}"/></div>
                            </c:if>
                        </div>

                        <div class="col-md-6">
                            <label for="tipo" class="form-label fw-semibold small">Tipo de demanda *</label>
                            <select id="tipo" name="tipo" class="form-select" required>
                                <option value="PUBLICA" ${empty tipoDemanda or tipoDemanda eq 'PUBLICA' or tipoDemanda eq 'PUBLICO' ? 'selected' : ''}>Pública</option>
                                <option value="PRIVADA" ${tipoDemanda eq 'PRIVADA' or tipoDemanda eq 'PRIVADO' ? 'selected' : ''}>Privada</option>
                            </select>
                            <c:if test="${not empty errorTipo}">
                                <div class="text-danger small mt-1"><c:out value="${errorTipo}"/></div>
                            </c:if>
                        </div>
                    </div>
                </div>

                <!-- Paso 2 -->
                <div class="ofi-form-step">
                    <div class="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-3">
                        <div class="d-flex align-items-start gap-2">
                            <span class="ofi-step-num">2</span>
                            <div>
                                <h3 class="h6 fw-bold mb-0">Partes involucradas</h3>
                                <div class="sij-texto-chico">
                                    Ningún dato es obligatorio de forma individual, pero debes capturar al menos un nombre o RFC/CURP del demandante o demandado.
                                </div>
                            </div>
                        </div>
                        <button type="button" id="btn-validar-duplicidad"
                                data-url="<c:url value='/oficialia/demandas/duplicados'/>"
                                class="btn btn-sm btn-outline-secondary">
                            Validar duplicidad
                        </button>
                    </div>

                    <c:if test="${not empty errorPartes}">
                        <div class="alert alert-danger py-2 px-3 small mb-3">
                            <c:out value="${errorPartes}"/>
                        </div>
                    </c:if>

                    <div id="resultado-duplicidad-ajax" class="mb-3 d-none"></div>

                    <div class="ofi-parte-box mb-3">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <strong class="small text-uppercase">Demandante</strong>
                            <select name="demandanteTipoPersona" class="form-select form-select-sm" style="width: auto;" aria-label="Tipo de persona demandante">
                                <option value="FISICA" ${empty demandante or demandante.tipoPersona eq 'FISICA' ? 'selected' : ''}>Persona física</option>
                                <option value="MORAL" ${not empty demandante and demandante.tipoPersona eq 'MORAL' ? 'selected' : ''}>Persona moral</option>
                            </select>
                        </div>
                        <div class="row g-2">
                            <div class="col-md-4">
                                <label class="form-label small mb-1" for="demandanteNombre">Nombre / Razón social</label>
                                <input id="demandanteNombre" type="text" name="demandanteNombre" class="form-control" maxlength="50"
                                       placeholder="Ej. Juan" value="<c:out value='${demandante.nombre}'/>">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small mb-1" for="demandantePaterno">Apellido paterno</label>
                                <input id="demandantePaterno" type="text" name="demandantePaterno" class="form-control" maxlength="50"
                                       placeholder="Ej. Pérez" value="<c:out value='${demandante.apellidoPaterno}'/>">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small mb-1" for="demandanteMaterno">Apellido materno</label>
                                <input id="demandanteMaterno" type="text" name="demandanteMaterno" class="form-control" maxlength="50"
                                       placeholder="Ej. López" value="<c:out value='${demandante.apellidoMaterno}'/>">
                            </div>
                            <div class="col-12 mt-2">
                                <label class="form-label small mb-1" for="demandanteCurpORfc">CURP o RFC</label>
                                <input id="demandanteCurpORfc" type="text" name="demandanteCurpORfc" class="form-control" maxlength="18"
                                       placeholder="Ej. PEJJ900101HMCRNN01 o PEJJ900101ABC"
                                       value="<c:out value='${not empty demandanteCurpORfc ? demandanteCurpORfc : demandante.rfcOCurpTexto}'/>">
                            </div>
                        </div>
                    </div>

                    <div class="ofi-parte-box">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <strong class="small text-uppercase">Demandado</strong>
                            <select name="demandadoTipoPersona" class="form-select form-select-sm" style="width: auto;" aria-label="Tipo de persona demandado">
                                <option value="FISICA" ${empty demandado or demandado.tipoPersona eq 'FISICA' ? 'selected' : ''}>Persona física</option>
                                <option value="MORAL" ${not empty demandado and demandado.tipoPersona eq 'MORAL' ? 'selected' : ''}>Persona moral</option>
                            </select>
                        </div>
                        <div class="row g-2">
                            <div class="col-md-4">
                                <label class="form-label small mb-1" for="demandadoNombre">Nombre / Razón social</label>
                                <input id="demandadoNombre" type="text" name="demandadoNombre" class="form-control" maxlength="50"
                                       placeholder="Ej. María o Grupo Delta S.A." value="<c:out value='${demandado.nombre}'/>">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small mb-1" for="demandadoPaterno">Apellido paterno</label>
                                <input id="demandadoPaterno" type="text" name="demandadoPaterno" class="form-control" maxlength="50"
                                       placeholder="Ej. Sánchez" value="<c:out value='${demandado.apellidoPaterno}'/>">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small mb-1" for="demandadoMaterno">Apellido materno</label>
                                <input id="demandadoMaterno" type="text" name="demandadoMaterno" class="form-control" maxlength="50"
                                       placeholder="Ej. Rivera" value="<c:out value='${demandado.apellidoMaterno}'/>">
                            </div>
                            <div class="col-12 mt-2">
                                <label class="form-label small mb-1" for="demandadoCurpORfc">CURP o RFC</label>
                                <input id="demandadoCurpORfc" type="text" name="demandadoCurpORfc" class="form-control" maxlength="18"
                                       placeholder="Ej. SARM850202MMCRNN02 o GDE010101ABC"
                                       value="<c:out value='${not empty demandadoCurpORfc ? demandadoCurpORfc : demandado.rfcOCurpTexto}'/>">
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Paso 3 -->
                <div class="ofi-form-step">
                    <div class="d-flex align-items-start gap-2 mb-3">
                        <span class="ofi-step-num">3</span>
                        <div>
                            <h3 class="h6 fw-bold mb-0">Descripción breve del asunto *</h3>
                            <div class="sij-texto-chico">Síntesis de los hechos o pretensión (máximo 255 caracteres).</div>
                        </div>
                    </div>
                    <textarea name="descripcion" class="form-control" rows="3" maxlength="255" required
                              placeholder="Describe brevemente el objeto de la demanda..."><c:out value="${descripcion}"/></textarea>
                    <c:if test="${not empty errorDescripcion}">
                        <div class="text-danger small mt-1"><c:out value="${errorDescripcion}"/></div>
                    </c:if>
                </div>

                <!-- Paso 4 -->
                <div class="ofi-form-step">
                    <div class="d-flex align-items-start gap-2 mb-3">
                        <span class="ofi-step-num">4</span>
                        <div>
                            <h3 class="h6 fw-bold mb-0">Anexos</h3>
                            <div class="sij-texto-chico">Adjunta uno o varios escritos iniciales y anexos en formato PDF.</div>
                        </div>
                    </div>

                    <div id="dropzone-demanda" class="ofi-dropzone">
                        <div class="fw-semibold small mb-1">Haz clic aquí para adjuntar documentos PDF</div>
                        <div class="sij-texto-chico">Formato permitido: PDF (hasta 64 KB por archivo en BD).</div>
                    </div>
                    <input id="input-archivos-demanda" type="file" name="archivos" accept="application/pdf,.pdf" multiple class="d-none">
                    <div id="lista-archivos-pdf" class="d-flex flex-column gap-2 mt-2"></div>
                </div>

                <div class="d-flex justify-content-end gap-2 px-4 py-3 bg-light border-top">
                    <a href="<c:url value='/oficialia'/>" class="btn btn-outline-secondary">Cancelar</a>
                    <button type="submit" class="btn btn-sij-primario">Registrar demanda</button>
                </div>
            </form>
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

