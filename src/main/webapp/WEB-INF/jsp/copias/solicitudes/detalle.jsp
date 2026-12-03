<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%@ taglib prefix="cop" tagdir="/WEB-INF/tags/copias" %>
<%-- Detalle de una solicitud: datos, estado actual, revisión (privadas) y entrega física --%>
<t:layout titulo="Solicitud ${solicitud.folio}" modulo="oficialia" seccion="copias-solicitudes">
    <jsp:attribute name="estilos"><cop:estilos/></jsp:attribute>
    <jsp:body>
        <n:migas><a href="<c:url value='/copias'/>">Copias certificadas</a> / <a href="<c:url value='/copias/solicitudes'/>">Registro de solicitudes</a> / <c:out value="${solicitud.folio}"/></n:migas>
        <n:encabezado titulo="Solicitud ${solicitud.folio}"
                      descripcion="Expediente ${solicitud.numeroExpediente} · ${solicitud.tipoTexto}">
            <n:estado valor="${solicitud.estado.texto}" color="${solicitud.estado.color}"/>
        </n:encabezado>

        <%-- Siguiente paso según el estado --%>
        <c:set var="estado" value="${solicitud.estado}"/>
        <div class="cop-aviso d-flex flex-wrap justify-content-between align-items-center gap-2 my-3">
            <c:choose>
                <c:when test="${estado eq 'EN_ESPERA_VALIDACION'}">
                    <span>Debe esperar la aprobación antes de pagar.</span>
                    <a class="btn btn-primary btn-sm" href="<c:url value='/copias/validacion/detalle?id=${solicitud.id}'/>">${usuarioCopias.soloConsulta ? 'Ver validación' : 'Validar solicitud'}</a>
                </c:when>
                <c:when test="${estado eq 'APROBADO' or estado eq 'LISTO_PARA_PAGO'}">
                    <span>La solicitud está lista para el pago.</span>
                    <c:if test="${not usuarioCopias.soloConsulta}">
                        <a class="btn btn-primary btn-sm" href="<c:url value='/copias/pagos/registrar?id=${solicitud.id}'/>">Ir al pago</a>
                    </c:if>
                </c:when>
                <c:when test="${estado eq 'PAGADO_EN_PREPARACION' or estado eq 'LISTO_PARA_RECOGER'}">
                    <span>
                        <c:out value="${estado eq 'LISTO_PARA_RECOGER' ? 'Ya se avisó al solicitante. Falta entregar la copia.' : 'Pagada. La copia está en preparación.'}"/>
                    </span>
                    <span class="d-flex flex-wrap gap-2">
                        <a class="btn btn-sij-secundario btn-sm" href="<c:url value='/copias/pagos/comprobante?id=${solicitud.id}'/>">Ver comprobante</a>
                        <c:if test="${not usuarioCopias.soloConsulta}">
                            <n:confirmar accion="/copias/entregas/avisar"
                                         texto="¿Enviar a ${solicitud.solicitanteCorreo} el aviso de que su copia está lista para recoger?"
                                         boton="Avisar que está lista" clase="btn btn-sij-secundario btn-sm">
                                <input type="hidden" name="id" value="<c:out value='${solicitud.id}'/>">
                                <input type="hidden" name="volver" value="detalle">
                            </n:confirmar>
                            <n:confirmar accion="/copias/entregas/entregar"
                                         texto="Verifique la identificación del solicitante en ventanilla. ¿Registrar la entrega de ${solicitud.folio}? El folio quedará inhabilitado."
                                         boton="Imprimir y entregar" clase="btn btn-primary btn-sm">
                                <input type="hidden" name="id" value="<c:out value='${solicitud.id}'/>">
                                <input type="hidden" name="volver" value="detalle">
                            </n:confirmar>
                        </c:if>
                    </span>
                </c:when>
                <c:when test="${estado eq 'ENTREGADO'}">
                    <span>Copia entregada el <c:out value="${solicitud.fechaEntregaTexto}"/>. El folio está inhabilitado.</span>
                </c:when>
                <c:when test="${estado eq 'CANCELADO'}">
                    <span>Solicitud rechazada: <c:out value="${solicitud.motivoRechazo}"/></span>
                </c:when>
            </c:choose>
        </div>

        <div class="row g-3">
            <div class="col-lg-7">
                <n:tarjeta titulo="Datos de la solicitud">
                    <div class="cop-dato"><span>Folio</span><strong><c:out value="${solicitud.folio}"/></strong></div>
                    <div class="cop-dato"><span>Fecha de solicitud</span><strong><c:out value="${solicitud.fechaSolicitudTexto}"/></strong></div>
                    <c:if test="${not empty solicitud.capturadoPorNombre}">
                        <div class="cop-dato"><span>Capturada por</span><strong><c:out value="${solicitud.capturadoPorNombre}"/></strong></div>
                    </c:if>
                    <div class="cop-dato"><span>Expediente</span><strong><c:out value="${solicitud.numeroExpediente}"/> (<c:out value="${solicitud.tipoTexto}"/>)</strong></div>
                    <div class="cop-dato"><span>Juzgado</span><strong><c:out value="${solicitud.juzgado}"/></strong></div>
                    <div class="cop-dato"><span>Materia</span><strong><c:out value="${solicitud.materia}"/></strong></div>
                    <div class="cop-dato"><span>Costo</span><strong><c:out value="${solicitud.costoTexto}"/></strong></div>
                </n:tarjeta>

                <n:tarjeta titulo="Solicitante">
                    <div class="cop-dato"><span>Nombre</span><strong><c:out value="${solicitud.solicitanteNombre}"/></strong></div>
                    <div class="cop-dato"><span>RFC</span><strong><c:out value="${solicitud.solicitanteRfc}"/></strong></div>
                    <div class="cop-dato"><span>Correo</span><strong><c:out value="${solicitud.solicitanteCorreo}"/></strong></div>
                    <c:if test="${solicitud.privada}">
                        <div class="cop-dato">
                            <span>Identificación (INE)</span>
                            <a href="<c:url value='/copias/validacion/detalle?id=${solicitud.id}'/>">Ver en la validación</a>
                        </div>
                    </c:if>
                </n:tarjeta>
            </div>

            <div class="col-lg-5">
                <n:tarjeta titulo="Estado y revisión">
                    <div class="cop-dato">
                        <span>Estado actual</span>
                        <n:estado valor="${solicitud.estado.texto}" color="${solicitud.estado.color}"/>
                    </div>
                    <c:choose>
                        <c:when test="${not solicitud.privada}">
                            <p class="sij-descripcion mt-2 mb-0">
                                Expediente público: no requiere revisión de identidad.
                            </p>
                        </c:when>
                        <c:when test="${not empty solicitud.fechaValidacion}">
                            <div class="cop-dato"><span>Resultado</span><strong><c:out value="${solicitud.resultadoRevisionTexto}"/></strong></div>
                            <div class="cop-dato"><span>Fecha de revisión</span><strong><c:out value="${solicitud.fechaValidacionTexto}"/></strong></div>
                            <c:if test="${not empty solicitud.validadoPorNombre}">
                                <div class="cop-dato"><span>Revisada por</span><strong><c:out value="${solicitud.validadoPorNombre}"/></strong></div>
                            </c:if>
                            <c:if test="${not empty solicitud.motivoRechazo}">
                                <div class="cop-dato"><span>Motivo de rechazo</span><strong><c:out value="${solicitud.motivoRechazo}"/></strong></div>
                            </c:if>
                        </c:when>
                        <c:otherwise>
                            <p class="sij-descripcion mt-2 mb-0">
                                Solicitud privada en espera de revisión por personal de Copias.
                            </p>
                        </c:otherwise>
                    </c:choose>
                </n:tarjeta>

                <n:tarjeta titulo="Entrega física">
                    <c:choose>
                        <c:when test="${not empty solicitud.fechaEntrega}">
                            <div class="cop-dato"><span>Estado</span><n:estado valor="Entregado" color="gris"/></div>
                            <div class="cop-dato"><span>Fecha de entrega</span><strong><c:out value="${solicitud.fechaEntregaTexto}"/></strong></div>
                            <c:if test="${not empty solicitud.entregadoPorNombre}">
                                <div class="cop-dato"><span>Entregada por</span><strong><c:out value="${solicitud.entregadoPorNombre}"/></strong></div>
                            </c:if>
                            <p class="sij-texto-chico mt-2 mb-0">El folio quedó inhabilitado tras la entrega.</p>
                        </c:when>
                        <c:when test="${estado eq 'PAGADO_EN_PREPARACION' or estado eq 'LISTO_PARA_RECOGER'}">
                            <p class="sij-descripcion mb-0">
                                <c:out value="${estado eq 'LISTO_PARA_RECOGER' ? 'Lista para recoger en ventanilla.' : 'Pagada y en preparación para entrega.'}"/>
                            </p>
                        </c:when>
                        <c:when test="${estado eq 'CANCELADO'}">
                            <p class="sij-descripcion mb-0">No aplica: la solicitud fue rechazada.</p>
                        </c:when>
                        <c:otherwise>
                            <p class="sij-descripcion mb-0">Aún no se ha registrado la entrega.</p>
                        </c:otherwise>
                    </c:choose>
                </n:tarjeta>
            </div>
        </div>
    </jsp:body>
</t:layout>
