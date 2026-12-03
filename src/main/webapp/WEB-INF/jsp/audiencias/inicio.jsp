<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Inicio"
          modulo="audiencias"
          seccion="inicio">

    <link rel="stylesheet"
          href="<c:url value='/recursos/audiencias/css/audiencias.css'/>">

    <n:migas/>

    <div class="mb-4">

        <h2>Panel de administración</h2>

        <p class="text-muted">
            Sistema de gestión y control de audiencias.
        </p>

    </div>

    <div class="row g-3 mb-4">

        <div class="col-md-6 col-xl-3">

            <div class="card border-0 shadow-sm h-100">

                <div class="card-body">

                    <div class="d-flex justify-content-between
                                align-items-center">

                        <div>

                            <p class="text-muted mb-2">
                                Abogados activos
                            </p>

                            <h2 class="mb-0"
                                style="color: #294b38;">

                                <c:out value="${dashboard.abogadosActivos}"/>

                            </h2>

                        </div>

                        <i class="bi bi-people fs-2"
                           style="color: #294b38;">
                        </i>

                    </div>

                    <a href="<c:url value='/audiencias/abogados'/>"
                       class="text-decoration-none d-block mt-3"
                       style="color: #294b38;">

                        Ver abogados
                        <i class="bi bi-arrow-right"></i>

                    </a>

                </div>

            </div>

        </div>

        <div class="col-md-6 col-xl-3">

            <div class="card border-0 shadow-sm h-100">

                <div class="card-body">

                    <div class="d-flex justify-content-between
                                align-items-center">

                        <div>

                            <p class="text-muted mb-2">
                                Mesas activas
                            </p>

                            <h2 class="mb-0"
                                style="color: #294b38;">

                                <c:out value="${dashboard.mesasActivas}"/>

                            </h2>

                        </div>

                        <i class="bi bi-grid fs-2"
                           style="color: #294b38;">
                        </i>

                    </div>

                    <a href="<c:url value='/audiencias/mesas'/>"
                       class="text-decoration-none d-block mt-3"
                       style="color: #294b38;">

                        Ver mesas
                        <i class="bi bi-arrow-right"></i>

                    </a>

                </div>

            </div>

        </div>

        <div class="col-md-6 col-xl-3">

            <div class="card border-0 shadow-sm h-100">

                <div class="card-body">

                    <div class="d-flex justify-content-between
                                align-items-center">

                        <div>

                            <p class="text-muted mb-2">
                                Audiencias recibidas
                            </p>

                            <h2 class="mb-0"
                                style="color: #294b38;">

                                <c:out value="${dashboard.audienciasRecibidas}"/>

                            </h2>

                        </div>

                        <i class="bi bi-folder2-open fs-2"
                           style="color: #294b38;">
                        </i>

                    </div>

                    <a href="<c:url value='/audiencias/recibidas'/>"
                       class="text-decoration-none d-block mt-3"
                       style="color: #294b38;">

                        Ver audiencias
                        <i class="bi bi-arrow-right"></i>

                    </a>

                </div>

            </div>

        </div>

        <div class="col-md-6 col-xl-3">

            <div class="card border-0 shadow-sm h-100">

                <div class="card-body">

                    <div class="d-flex justify-content-between
                                align-items-center">

                        <div>

                            <p class="text-muted mb-2">
                                Audiencias pendientes
                            </p>

                            <h2 class="mb-0 text-warning">

                                <c:out value="${dashboard.audienciasPendientes}"/>

                            </h2>

                        </div>

                        <i class="bi bi-clock fs-2 text-warning">
                        </i>

                    </div>

                    <a href="<c:url value='/audiencias/recibidas'/>"
                       class="text-decoration-none d-block mt-3"
                       style="color: #294b38;">

                        Consultar audiencias
                        <i class="bi bi-arrow-right"></i>

                    </a>

                </div>

            </div>

        </div>

    </div>

    <div class="card border-0 shadow-sm mb-4">

        <div class="card-body">

            <div class="d-flex justify-content-between
                        align-items-center mb-3">

                <h5 class="mb-0">

                    Audiencias recibidas recientemente

                </h5>

                <a href="<c:url value='/audiencias/recibidas'/>"
                   class="btn btn-sm aud-btn-verde">

                    Ver todas

                </a>

            </div>

            <div class="table-responsive">

                <table class="table align-middle aud-tabla">

                    <thead>

                    <tr>

                        <th>Expediente</th>
                        <th>Materia</th>
                        <th>Mesa</th>
                        <th>Abogado</th>
                        <th>Estado</th>

                    </tr>

                    </thead>

                    <tbody>

                    <c:forEach var="audiencia"
                               items="${dashboard.ultimasAudiencias}">

                        <tr>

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

                                            <span class="aud-estado aud-estado-programada">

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

                                                Suspendida por inasistencia

                                            </span>

                                    </c:when>

                                    <c:when test="${audiencia.estado eq 'REPROGRAMADA'}">

                                            <span class="aud-estado aud-estado-pendiente">

                                                Reprogramada

                                            </span>

                                    </c:when>

                                    <c:otherwise>

                                        <c:out value="${audiencia.estado}"/>

                                    </c:otherwise>

                                </c:choose>

                            </td>

                        </tr>

                    </c:forEach>

                    <c:if test="${empty dashboard.ultimasAudiencias}">

                        <tr>

                            <td colspan="5"
                                class="text-center text-muted py-4">

                                No hay audiencias recibidas.

                            </td>

                        </tr>

                    </c:if>

                    </tbody>

                </table>

            </div>

        </div>

    </div>

    <div class="card border-0 shadow-sm">

        <div class="card-body">

            <div class="d-flex justify-content-between
                        align-items-center mb-4">

                <h5 class="mb-0">

                    Actividad reciente

                </h5>

                <a href="<c:url value='/audiencias/bitacora'/>"
                   class="btn btn-sm aud-btn-verde">

                    Ver bitácora

                </a>

            </div>

            <c:forEach var="actividad"
                       items="${dashboard.actividadesRecientes}">

                <div class="d-flex align-items-center
                            gap-3 border-bottom py-3">

                    <div class="rounded-circle bg-light p-3"
                         style="color: #294b38;">

                        <c:choose>

                            <c:when test="${actividad.operacion eq 'CREACION'}">

                                <i class="bi bi-plus-circle"></i>

                            </c:when>

                            <c:when test="${actividad.operacion eq 'EDICION'}">

                                <i class="bi bi-pencil-square"></i>

                            </c:when>

                            <c:when test="${actividad.operacion eq 'CONSULTA'}">

                                <i class="bi bi-eye"></i>

                            </c:when>

                            <c:when test="${actividad.operacion eq 'FINALIZACION'}">

                                <i class="bi bi-check-circle"></i>

                            </c:when>

                            <c:otherwise>

                                <i class="bi bi-clock-history"></i>

                            </c:otherwise>

                        </c:choose>

                    </div>

                    <div class="flex-grow-1">

                        <h6 class="mb-1">

                            <c:out value="${actividad.tipoAccion}"/>

                        </h6>

                        <p class="text-muted small mb-1">

                            <c:out value="${actividad.nombreUsuario}"/>

                            -

                            <c:out value="${actividad.referencia}"/>

                        </p>

                        <small class="text-muted">

                            <c:out value="${actividad.fechaHora}"/>

                        </small>

                    </div>

                </div>

            </c:forEach>

            <c:if test="${empty dashboard.actividadesRecientes}">

                <p class="text-center text-muted py-4 mb-0">

                    No hay actividades registradas.

                </p>

            </c:if>

        </div>

    </div>

</t:layout>