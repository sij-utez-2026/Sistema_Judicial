<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%--
  Detalle del peritaje, asignación automática (RF 2.2) y reasignación manual (RF 2.3). Administradores.
  Bocetos "Peritaje · Detalle y elegibilidad" y "Peritaje · Reasignación autorizada" (docs/modulos/Nathaly/).
  La base no guarda la lista de candidatos de la asignación automática: el detalle (carga previa y cuántos
  peritos eran elegibles) está en la bitácora.
--%>
<t:layout titulo="Peritaje ${peritaje.folio}" modulo="peritajes" seccion="casos">
    <jsp:attribute name="estilos">
        <link rel="stylesheet" href="<c:url value='/recursos/peritajes/css/peritajes.css?v=4'/>">
    </jsp:attribute>
    <jsp:attribute name="scripts">
        <script src="<c:url value='/recursos/peritajes/js/casos.js'/>"></script>
    </jsp:attribute>
    <jsp:body>
        <n:migas><a href="<c:url value='/peritajes/casos'/>">Peritajes</a> / Peritaje <c:out value="${peritaje.folio}"/></n:migas>
        <n:regresar url="/peritajes/casos" texto="Regresar a peritajes"/>

        <n:encabezado titulo="Peritaje ${peritaje.folio}" descripcion="Detalle del peritaje · ${peritaje.referenciaDemanda}">
            <c:if test="${puedeReasignar}">
                <button type="button" class="btn btn-sij-secundario" data-bs-toggle="modal" data-bs-target="#ventanaReasignar">
                    <n:icono nombre="persona" tamano="14"/> Reasignar perito
                </button>
            </c:if>
        </n:encabezado>

        <n:tarjeta titulo="Información del peritaje" clase="mt-3">
            <dl class="row mb-0 per-datos">
                <div class="col-sm-6 col-lg-3"><dt>Folio</dt><dd><c:out value="${peritaje.folio}"/></dd></div>
                <div class="col-sm-6 col-lg-3"><dt>Demanda</dt><dd><c:out value="${peritaje.folioDemanda}"/></dd></div>
                <div class="col-sm-6 col-lg-3"><dt>Expediente</dt><dd><c:out value="${empty peritaje.numeroExpediente ? 'Sin expediente' : peritaje.numeroExpediente}"/></dd></div>
                <div class="col-sm-6 col-lg-3"><dt>Estado</dt><dd><n:estado valor="${peritaje.estado.texto}"/></dd></div>
                <div class="col-sm-6 col-lg-3"><dt>Materia</dt><dd><c:out value="${peritaje.materia}"/></dd></div>
                <div class="col-sm-6 col-lg-3"><dt>Órgano solicitante</dt><dd><c:out value="${empty peritaje.juzgado ? 'Sin dato' : peritaje.juzgado}"/></dd></div>
                <div class="col-sm-6 col-lg-3"><dt>Perito asignado</dt><dd><c:out value="${peritaje.peritoNombreTexto}"/></dd></div>
                <div class="col-sm-6 col-lg-3"><dt>Especialidades del perito</dt><dd><c:out value="${empty peritaje.especialidadesPerito ? '—' : peritaje.especialidadesPerito}"/></dd></div>
            </dl>
        </n:tarjeta>

        <div class="row g-3">
            <div class="col-lg-8">
                <n:tarjeta titulo="Solicitud de intervención">
                    <p class="mb-3"><c:out value="${empty peritaje.descripcionDemanda ? 'Sin descripción de la demanda.' : peritaje.descripcionDemanda}"/></p>
                    <dl class="row mb-0 per-datos">
                        <div class="col-sm-6"><dt>Fecha de solicitud</dt><dd><c:out value="${peritaje.fechaSolicitudTexto}"/></dd></div>
                    </dl>
                </n:tarjeta>

                <c:if test="${peritaje.estado eq 'PENDIENTE_ASIGNACION'}">
                    <div class="sij-aviso sij-aviso-advertencia p-3 mb-3">
                        &#9432; No hay peritos activos con la materia <c:out value="${peritaje.materia}"/>. El sistema lo
                        asignará automáticamente en cuanto haya uno (por ejemplo, al registrar o reactivar un perito).
                    </div>
                </c:if>

                <%--
                  Historial de asignación (asignacion_Per), de la más antigua a la más reciente, como línea de tiempo.
                  Se intercalan los momentos del peritaje (peritaje_Per): la apertura del expediente va en su lugar
                  según la fecha (puede haber reasignaciones después de abrirlo), y la entrega o la cancelación al final.
                  La última asignación es la vigente mientras el peritaje esté Asignado o En Proceso.
                --%>
                <n:tarjeta titulo="Historial de asignación">
                    <c:choose>
                        <c:when test="${empty historial}">
                            <p class="sij-descripcion mb-0">Todavía no se asigna ningún perito a este peritaje.</p>
                        </c:when>
                        <c:otherwise>
                            <c:set var="aperturaMostrada" value="${empty peritaje.fechaApertura}"/>
                            <ol class="per-linea-tiempo">
                                <c:forEach var="mov" items="${historial}" varStatus="vuelta">
                                    <%-- Apertura del expediente antes de esta asignación si ocurrió antes --%>
                                    <c:if test="${not aperturaMostrada and peritaje.fechaApertura.isBefore(mov.fecha)}">
                                        <li class="per-movimiento">
                                            <div class="per-movimiento-titulo">Expediente abierto por el perito</div>
                                            <div class="sij-texto-chico"><c:out value="${peritaje.fechaAperturaTexto}"/> · Asignado → En Proceso</div>
                                        </li>
                                        <c:set var="aperturaMostrada" value="${true}"/>
                                    </c:if>

                                    <c:set var="vigente" value="${vuelta.last and peritaje.estado.activo}"/>
                                    <li class="per-movimiento${vigente ? ' per-movimiento-vigente' : ''}">
                                        <c:choose>
                                            <c:when test="${mov.automatica}">
                                                <div class="per-movimiento-titulo">
                                                    Asignación automática a <c:out value="${mov.peritoNuevoNombre}"/>
                                                    <c:if test="${vigente}"><n:estado valor="Vigente" color="verde"/></c:if>
                                                </div>
                                                <div class="sij-texto-chico"><c:out value="${mov.fechaTexto}"/> · por el sistema</div>
                                                <div class="sij-texto-chico">Perito activo con la materia y la menor carga de trabajo; si hay empate, se elige al azar.</div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="per-movimiento-titulo">
                                                    Reasignación: <c:out value="${mov.peritoAnteriorNombre}"/> &rarr; <c:out value="${mov.peritoNuevoNombre}"/>
                                                    <c:if test="${vigente}"><n:estado valor="Vigente" color="verde"/></c:if>
                                                </div>
                                                <div class="sij-texto-chico"><c:out value="${mov.fechaTexto}"/> · manual, por <c:out value="${mov.realizadoPor}"/></div>
                                                <div class="per-movimiento-motivo"><strong>Motivo:</strong> <c:out value="${mov.motivo}"/></div>
                                            </c:otherwise>
                                        </c:choose>
                                    </li>
                                </c:forEach>

                                <%-- Apertura después de la última asignación (el caso normal) --%>
                                <c:if test="${not aperturaMostrada}">
                                    <li class="per-movimiento">
                                        <div class="per-movimiento-titulo">Expediente abierto por el perito</div>
                                        <div class="sij-texto-chico"><c:out value="${peritaje.fechaAperturaTexto}"/> · Asignado → En Proceso</div>
                                    </li>
                                </c:if>

                                <c:if test="${not empty peritaje.fechaEntrega}">
                                    <li class="per-movimiento per-movimiento-entrega">
                                        <div class="per-movimiento-titulo">
                                            Dictamen entregado por <c:out value="${peritaje.peritoNombreTexto}"/>
                                            <n:estado valor="Entrega definitiva" color="ambar"/>
                                        </div>
                                        <div class="sij-texto-chico"><c:out value="${peritaje.fechaEntregaTexto}"/> · En Proceso → Dictamen Entregado</div>
                                    </li>
                                </c:if>

                                <c:if test="${peritaje.estado eq 'CANCELADO'}">
                                    <li class="per-movimiento per-movimiento-cancelado">
                                        <div class="per-movimiento-titulo">Peritaje cancelado</div>
                                        <div class="sij-texto-chico"><c:out value="${empty peritaje.fechaCancelacion ? 'Sin fecha registrada' : peritaje.fechaCancelacionTexto}"/></div>
                                    </li>
                                </c:if>
                            </ol>
                        </c:otherwise>
                    </c:choose>
                </n:tarjeta>
            </div>

            <div class="col-lg-4">
                <n:tarjeta titulo="Seguimiento">
                    <div class="mb-3"><n:estado valor="${peritaje.estado.texto}"/></div>
                    <dl class="mb-3 per-datos">
                        <dt>Asignación vigente</dt>
                        <dd><c:out value="${empty peritaje.fechaAsignacion ? 'Pendiente' : peritaje.fechaAsignacionTexto}"/></dd>
                        <dt>Apertura del expediente</dt>
                        <dd><c:out value="${empty peritaje.fechaApertura ? 'El perito aún no abre el expediente' : peritaje.fechaAperturaTexto}"/></dd>
                        <c:if test="${not empty peritaje.fechaEntrega}">
                            <dt>Entrega del dictamen</dt>
                            <dd><c:out value="${peritaje.fechaEntregaTexto}"/></dd>
                        </c:if>
                    </dl>
                    <p class="sij-texto-chico">Registro conservado en la bitácora de auditoría.</p>
                    <a class="btn btn-sm btn-sij-secundario" href="<c:url value='/peritajes/bitacora'><c:param name='q' value='${peritaje.folio}'/></c:url>">Consultar bitácora</a>
                </n:tarjeta>
            </div>
        </div>

        <%-- ===== Ventana de reasignación (RF 2.3) ===== --%>
        <c:if test="${puedeReasignar}">
            <div class="modal fade" id="ventanaReasignar" tabindex="-1" aria-labelledby="tituloReasignar" aria-hidden="true"
                 <c:if test="${abrirReasignacion}">data-abrir-al-cargar</c:if>>
                <div class="modal-dialog modal-dialog-centered modal-lg">
                    <form class="modal-content" method="post" action="<c:url value='/peritajes/casos/reasignar'/>">
                        <n:csrf/>
                        <input type="hidden" name="id" value="<c:out value='${peritaje.id}'/>">
                        <div class="modal-header">
                            <div>
                                <div class="sij-texto-chico text-uppercase"><c:out value="${usuarioPeritajes.rol}"/> · acción autorizada</div>
                                <h2 class="modal-title fs-5" id="tituloReasignar">Reasignar perito</h2>
                            </div>
                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
                        </div>
                        <div class="modal-body">
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <span>Peritaje <c:out value="${peritaje.folio}"/> · <c:out value="${peritaje.materia}"/></span>
                                <n:estado valor="${peritaje.estado.texto}"/>
                            </div>
                            <c:choose>
                                <c:when test="${empty candidatos}">
                                    <div class="sij-aviso sij-aviso-advertencia p-3">
                                        No hay otros peritos activos con la materia del peritaje.
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <%-- Cada candidato es una tarjeta: se puede tocar completa (estilo en peritajes.css).
                                         Van de menor a mayor carga (PeritajeDao.candidatos). --%>
                                    <fieldset class="mb-3">
                                        <legend class="form-label fs-6 mb-2">Seleccione el perito nuevo *</legend>
                                        <div class="per-candidatos">
                                            <c:forEach var="cand" items="${candidatos}">
                                                <label class="per-candidato" for="perito${cand.peritoId}">
                                                    <input class="form-check-input" type="radio" name="peritoId" required
                                                           id="perito${cand.peritoId}" value="<c:out value='${cand.peritoId}'/>">
                                                    <span class="per-candidato-datos">
                                                        <span class="per-candidato-nombre d-block"><c:out value="${cand.nombre}"/></span>
                                                        <span class="sij-texto-chico"><c:out value="${empty cand.materias ? 'Sin materias' : cand.materias}"/></span>
                                                    </span>
                                                    <span class="per-carga">
                                                        <strong><c:out value="${cand.carga}"/></strong>
                                                        <span>${cand.carga eq 1 ? 'peritaje' : 'peritajes'}</span>
                                                    </span>
                                                </label>
                                            </c:forEach>
                                        </div>
                                    </fieldset>
                                    <p class="sij-texto-chico">La carga de trabajo no es una restricción para la asignación manual. El estado del peritaje no cambia<c:if test="${peritaje.estado eq 'EN_PROCESO'}"> y el perito nuevo continúa el borrador del dictamen</c:if>.</p>
                                </c:otherwise>
                            </c:choose>
                            <label for="motivo" class="form-label">Justificación de la reasignación *</label>
                            <textarea id="motivo" name="motivo" class="form-control" rows="3" maxlength="500" required
                                      placeholder="Describa el motivo de la reasignación manual"><c:out value="${motivoCapturado}"/></textarea>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-sij-secundario" data-bs-dismiss="modal">Cancelar</button>
                            <button type="submit" class="btn btn-primary"${empty candidatos ? ' disabled' : ''}>Confirmar reasignación</button>
                        </div>
                    </form>
                </div>
            </div>
        </c:if>
    </jsp:body>
</t:layout>
