<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%--
  RF 5.3 Panel de carga de trabajo (PanelCargaServlet). Administrador y administrador general (solo consulta).
  Carga activa = Asignado + En Proceso (peritajes.md 6.1). Solo peritos activos, de mayor a menor carga.
  Las barras se dibujan con CSS (per-barra en peritajes.css): su ancho es la carga del perito comparada con la
  mayor carga del panel. Filtro opcional por materia (DFR: "si filtra por materia, solo los peritos de esa materia").
--%>
<t:layout titulo="Panel de carga de trabajo" modulo="peritajes" seccion="panel">
    <jsp:attribute name="estilos">
        <link rel="stylesheet" href="<c:url value='/recursos/peritajes/css/peritajes.css?v=4'/>">
    </jsp:attribute>
    <jsp:body>
        <n:migas>Panel de carga de trabajo</n:migas>
        <n:regresar url="/peritajes" texto="Regresar al inicio"/>

        <n:encabezado titulo="Panel de carga de trabajo"
                      descripcion="Peritajes activos de cada perito (Asignado + En Proceso) para supervisar el balance de la carga."/>

        <%-- Resumen --%>
        <div class="row g-3 mt-1 mb-3">
            <div class="col-6 col-lg-3">
                <div class="sij-tarjeta p-3 h-100">
                    <div class="sij-texto-chico">Peritos activos<c:if test="${not empty materiaNombre}"> · <c:out value="${materiaNombre}"/></c:if></div>
                    <div class="per-numero"><c:out value="${peritos.size()}"/></div>
                </div>
            </div>
            <div class="col-6 col-lg-3">
                <div class="sij-tarjeta p-3 h-100">
                    <div class="sij-texto-chico">Asignados</div>
                    <div class="per-numero"><c:out value="${totalAsignados}"/></div>
                </div>
            </div>
            <div class="col-6 col-lg-3">
                <div class="sij-tarjeta p-3 h-100">
                    <div class="sij-texto-chico">En Proceso</div>
                    <div class="per-numero"><c:out value="${totalEnProceso}"/></div>
                </div>
            </div>
            <div class="col-6 col-lg-3">
                <a class="sij-tarjeta p-3 h-100 d-block" href="<c:url value='/peritajes/casos?estado=PENDIENTE_ASIGNACION'/>">
                    <div class="sij-texto-chico">Pendientes de asignación</div>
                    <div class="per-numero"><c:out value="${pendientes}"/></div>
                    <div class="sij-texto-chico">Sin perito activo de su materia</div>
                </a>
            </div>
        </div>

        <%-- Filtro por materia (opcional) --%>
        <form method="get" action="<c:url value='/peritajes/panel'/>" class="row g-2 mb-3">
            <div class="col-md-4 col-lg-3">
                <select class="form-select" name="materia" aria-label="Materia" data-autoenvio>
                    <option value="">Materia: Todas</option>
                    <c:forEach var="m" items="${materias}">
                        <option value="<c:out value='${m.id}'/>"${m.id eq materia ? ' selected' : ''}><c:out value="${m.nombre}"/></option>
                    </c:forEach>
                </select>
            </div>
            <noscript><div class="col-auto"><button type="submit" class="btn btn-sij-secundario">Filtrar</button></div></noscript>
        </form>

        <n:tarjeta>
            <c:choose>
                <c:when test="${empty peritos}">
                    <p class="sij-descripcion mb-0">
                        No hay peritos activos<c:if test="${not empty materiaNombre}"> con la materia <c:out value="${materiaNombre}"/></c:if>.
                    </p>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-wrap gap-3 mb-3 sij-texto-chico">
                        <span><span class="per-leyenda per-barra-asignado"></span> Asignado</span>
                        <span><span class="per-leyenda per-barra-proceso"></span> En Proceso</span>
                        <c:if test="${sinCarga gt 0}"><span>· <c:out value="${sinCarga}"/> sin peritajes activos</span></c:if>
                    </div>
                    <div class="table-responsive">
                        <table class="table sij-tabla align-middle mb-0">
                            <thead>
                            <tr>
                                <th>Perito</th>
                                <th>Materias</th>
                                <th class="text-center">Asignado</th>
                                <th class="text-center">En Proceso</th>
                                <th class="per-columna-barra">Carga activa</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="p" items="${peritos}">
                                <tr>
                                    <td>
                                        <div class="fw-semibold"><c:out value="${p.nombreCompleto}"/></div>
                                        <div class="sij-texto-chico"><c:out value="${p.numeroRegistro}"/> · <c:out value="${p.rol}"/></div>
                                    </td>
                                    <td><c:out value="${empty p.materiasTexto ? 'Sin materias' : p.materiasTexto}"/></td>
                                    <td class="text-center"><c:out value="${p.cargaAsignados}"/></td>
                                    <td class="text-center"><c:out value="${p.cargaEnProceso}"/></td>
                                    <td>
                                        <div class="d-flex align-items-center gap-2">
                                            <%-- Ancho de cada parte: su cantidad entre la mayor carga del panel --%>
                                            <div class="per-barra" role="img"
                                                 aria-label="<c:out value='${p.cargaTotal}'/> peritajes activos">
                                                <c:if test="${cargaMaxima gt 0}">
                                                    <%-- EL escribe los decimales con punto (33.3), que es lo que espera CSS --%>
                                                    <span class="per-barra-asignado" style="width: ${p.cargaAsignados * 100 / cargaMaxima}%"></span>
                                                    <span class="per-barra-proceso" style="width: ${p.cargaEnProceso * 100 / cargaMaxima}%"></span>
                                                </c:if>
                                            </div>
                                            <strong class="per-barra-total"><c:out value="${p.cargaTotal}"/></strong>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </n:tarjeta>
    </jsp:body>
</t:layout>
