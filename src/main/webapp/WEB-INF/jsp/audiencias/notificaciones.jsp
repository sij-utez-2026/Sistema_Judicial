<%--
  Created by IntelliJ IDEA.
  User: jimeb
  Date: 02/12/2026
  Time: 08:30 p. m.
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Notificaciones"
          modulo="audiencias"
          seccion="notificaciones-aud">

    <link rel="stylesheet"
          href="<c:url value='/recursos/audiencias/css/audiencias.css'/>">

    <n:migas/>

    <div class="d-flex justify-content-between
                align-items-center mb-4">

        <div>
            <h2>Notificaciones</h2>

            <p class="text-muted mb-0">
                Consulta las novedades de tus audiencias.
            </p>
        </div>

        <a href="<c:url value='/audiencias/notificaciones'/>"
           class="btn aud-btn-verde">
            Actualizar
        </a>

    </div>

    <div class="card border-0 shadow-sm mb-4">

        <div class="card-body">

            <div class="d-flex align-items-center gap-3">

                <div class="aud-notificacion-icono">
                    <i class="bi bi-bell"></i>
                </div>

                <div>
                    <h3 class="mb-0">
                        <c:out value="${totalNotificaciones}"/>
                    </h3>

                    <span class="text-muted">
                        Nuevas audiencias pendientes
                    </span>
                </div>

            </div>

        </div>

    </div>

    <div class="card border-0 shadow-sm">

        <div class="card-body">

            <h5 class="mb-4">
                Audiencias recibidas
            </h5>

            <c:choose>

                <c:when test="${empty notificaciones}">

                    <div class="text-center py-5 text-muted">

                        <i class="bi bi-bell-slash fs-1"></i>

                        <h5 class="mt-3">
                            No tienes notificaciones pendientes
                        </h5>

                        <p class="mb-0">
                            Aquí aparecerán los nuevos expedientes.
                        </p>

                    </div>

                </c:when>

                <c:otherwise>

                    <c:forEach var="notificacion"
                               items="${notificaciones}">

                        <div class="aud-notificacion">

                            <div class="aud-notificacion-icono">
                                <i class="bi bi-file-earmark-text"></i>
                            </div>

                            <div class="flex-grow-1">

                                <div class="d-flex
                                            align-items-center
                                            flex-wrap gap-2 mb-2">

                                    <h6 class="mb-0 fw-bold">
                                        Nueva audiencia recibida
                                    </h6>

                                    <span class="aud-notificacion-nueva">
                                        Pendiente
                                    </span>

                                </div>

                                <p class="mb-2">
                                    Se ha recibido un nuevo expediente
                                    de materia
                                    <strong>
                                        <c:out value="${notificacion.materia}"/>
                                    </strong>.
                                </p>

                                <div class="small text-muted mb-1">

                                    <strong>Expediente:</strong>

                                    <c:out value="${notificacion.numExpediente}"/>

                                </div>

                                <div class="small text-muted mb-1">

                                    <strong>Mesa:</strong>

                                    <c:out value="${notificacion.mesa}"/>

                                </div>

                                <div class="small text-muted mb-1">

                                    <strong>Juzgado:</strong>

                                    <c:out value="${notificacion.juzgado}"/>

                                </div>

                                <div class="small text-muted mb-3">

                                    <strong>Fecha de registro:</strong>

                                    <c:out value="${notificacion.fechaRecepcion}"/>

                                </div>

                                <c:choose>

                                    <c:when test="${usuarioSesion.rol eq 'AUDIENCIAS_ADMIN'}">

                                        <a href="<c:url value='/audiencias/recibidas'/>"
                                           class="aud-notificacion-enlace">
                                            Ver audiencias recibidas
                                        </a>

                                    </c:when>

                                    <c:otherwise>

                                        <a href="<c:url value='/audiencias/mis-audiencias'/>"
                                           class="aud-notificacion-enlace">
                                            Ir a mis audiencias
                                        </a>

                                    </c:otherwise>

                                </c:choose>

                            </div>

                        </div>

                    </c:forEach>

                </c:otherwise>

            </c:choose>

        </div>

    </div>

</t:layout>
