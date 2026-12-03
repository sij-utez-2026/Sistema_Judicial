<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<t:layout titulo="Solicitudes de Oficialía" modulo="segunda" seccion="tocas">
    <jsp:body>
        <div class="sin-pantalla">
            <n:migas><a href="<c:url value='/segunda/tocas'/>">Mis tocas</a> / Solicitudes</n:migas>
            <n:encabezado titulo="Solicitudes de Oficialía"
                          descripcion="Acepta las solicitudes enviadas a tu sala para crear la toca."/>

            <div class="d-flex flex-wrap gap-2 my-3">
                <a class="btn btn-sij-secundario" href="<c:url value='/segunda/tocas'/>">Volver a Mis tocas</a>
            </div>

            <c:choose>
                <c:when test="${empty pendientes}">
                    <div class="sij-tarjeta p-4 text-center sij-descripcion">
                        No hay solicitudes pendientes para tu sala.
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="sij-tarjeta p-0 overflow-hidden">
                        <div class="table-responsive">
                            <table class="table sij-tabla align-middle mb-0">
                                <thead>
                                <tr>
                                    <th>Expediente</th>
                                    <th>Materia</th>
                                    <th>Partes</th>
                                    <th>Sala</th>
                                    <th class="text-end">Acción</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="p" items="${pendientes}">
                                    <tr>
                                        <td class="fw-semibold"><c:out value="${p.numeroExpediente}"/></td>
                                        <td><c:out value="${p.materiaNombre}"/></td>
                                        <td class="sij-texto-chico">
                                            <div><c:out value="${p.demandante}"/></div>
                                            <div><c:out value="${p.demandado}"/></div>
                                        </td>
                                        <td><c:out value="${p.salaNombre}"/></td>
                                        <td class="text-end">
                                            <form method="post" action="<c:url value='/segunda/tocas/recibir'/>">
                                                <n:csrf/>
                                                <button class="btn btn-primary btn-sm" type="submit">
                                                    Aceptar y crear toca
                                                </button>
                                                <input type="hidden" name="numeroExpediente"
                                                       value="<c:out value='${p.numeroExpediente}'/>"/>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </jsp:body>
</t:layout>
