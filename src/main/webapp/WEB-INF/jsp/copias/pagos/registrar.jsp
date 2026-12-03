<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%@ taglib prefix="cop" tagdir="/WEB-INF/tags/copias" %>
<%-- RF 4.1 Registro del pago en ventanilla: resumen del cobro y confirmación del trabajador --%>
<t:layout titulo="Pago ${solicitud.folio}" modulo="oficialia" seccion="copias-solicitudes">
    <jsp:attribute name="estilos"><cop:estilos/></jsp:attribute>
    <jsp:body>
        <n:migas>
            <a href="<c:url value='/copias'/>">Copias certificadas</a> /
            <a href="<c:url value='/copias/solicitudes'/>">Registro de solicitudes</a> /
            <a href="<c:url value='/copias/solicitudes/detalle?id=${solicitud.id}'/>"><c:out value="${solicitud.folio}"/></a> /
            Pago
        </n:migas>

        <n:encabezado titulo="Registrar pago"
                      descripcion="Solicitud ${solicitud.folio} · Confirme el cobro antes de registrarlo.">
            <n:estado valor="${solicitud.estado.texto}" color="${solicitud.estado.color}"/>
        </n:encabezado>

        <n:tarjeta clase="cop-comprobante mt-3">
            <div class="d-flex flex-wrap justify-content-between align-items-start gap-3 pb-3 mb-3 cop-comprobante-encabezado">
                <div>
                    <div class="sij-texto-chico text-uppercase">Concepto</div>
                    <h2 class="sij-tarjeta-titulo mb-1">Copias certificadas</h2>
                    <div class="sij-texto-chico">Folio de la solicitud: <strong class="text-dark"><c:out value="${solicitud.folio}"/></strong></div>
                </div>
                <div class="text-md-end">
                    <div class="sij-texto-chico text-uppercase">Total a pagar</div>
                    <div class="cop-total"><c:out value="${solicitud.costoTexto}"/> <span>MXN</span></div>
                </div>
            </div>

            <div class="cop-dato">
                <span>Expediente</span>
                <strong><c:out value="${solicitud.numeroExpediente}"/> (<c:out value="${solicitud.tipoTexto}"/>)</strong>
            </div>
            <div class="cop-dato"><span>Juzgado</span><strong><c:out value="${solicitud.juzgado}"/></strong></div>
            <div class="cop-dato"><span>Materia</span><strong><c:out value="${solicitud.materia}"/></strong></div>
            <div class="cop-dato"><span>Solicitante</span><strong><c:out value="${solicitud.solicitanteNombre}"/></strong></div>
            <div class="cop-dato"><span>RFC</span><strong><c:out value="${solicitud.solicitanteRfc}"/></strong></div>
            <div class="cop-dato"><span>Correo para el comprobante</span><strong><c:out value="${solicitud.solicitanteCorreo}"/></strong></div>

            <div class="cop-aviso mt-4">
                Al confirmar, el pago queda registrado a su nombre, la solicitud pasa a
                <strong>Pagado y en preparación</strong> y el comprobante se envía al correo del solicitante.
            </div>

            <form method="post" action="<c:url value='/copias/pagos/registrar'/>" class="d-flex flex-wrap gap-2 mt-3">
                <n:csrf/>
                <input type="hidden" name="id" value="<c:out value='${solicitud.id}'/>">
                <button type="submit" class="btn btn-primary">Confirmar pago</button>
                <a class="btn btn-sij-secundario" href="<c:url value='/copias/solicitudes/detalle?id=${solicitud.id}'/>">Cancelar</a>
            </form>
        </n:tarjeta>
    </jsp:body>
</t:layout>
