<%--
  Created by IntelliJ IDEA.
  User: jimeb
  Date: 27/11/2026
  Time: 10:46 p. m.
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Inicio" modulo="audiencias" seccion="inicio">

    <jsp:attribute name="estilos">
        <link rel="stylesheet"
              href="<c:url value='/recursos/audiencias/css/audiencias.css'/>">
    </jsp:attribute>

  <jsp:body>

    <n:migas/>

    <n:encabezado
            titulo="Panel del abogado de audiencias"
            descripcion="Consulta y administra tus audiencias asignadas."/>

    <div class="row g-3 mb-4">

      <div class="col-md-6 col-xl-3">
        <div class="card h-100 shadow-sm">
          <div class="card-body">

            <div class="text-muted mb-2">
              Audiencias recibidas
            </div>

            <h2 class="fw-bold mb-0"
                style="color: #294b38;">

              <c:out value="${dashboard.audienciasRecibidas}"/>

            </h2>

            <small class="text-muted">
              Expedientes asignados
            </small>

          </div>
        </div>
      </div>

      <div class="col-md-6 col-xl-3">
        <div class="card h-100 shadow-sm">
          <div class="card-body">

            <div class="text-muted mb-2">
              Pendientes de programar
            </div>

            <h2 class="fw-bold text-warning mb-0">

              <c:out value="${dashboard.audienciasPendientes}"/>

            </h2>

            <small class="text-muted">
              Sin fecha y hora asignadas
            </small>

          </div>
        </div>
      </div>

      <div class="col-md-6 col-xl-3">
        <div class="card h-100 shadow-sm">
          <div class="card-body">

            <div class="text-muted mb-2">
              Audiencias programadas
            </div>

            <h2 class="fw-bold text-primary mb-0">

              <c:out value="${dashboard.audienciasProgramadas}"/>

            </h2>

            <small class="text-muted">
              Con fecha y hora asignadas
            </small>

          </div>
        </div>
      </div>

      <div class="col-md-6 col-xl-3">
        <div class="card h-100 shadow-sm">
          <div class="card-body">

            <div class="text-muted mb-2">
              Audiencias celebradas
            </div>

            <h2 class="fw-bold text-success mb-0">

              <c:out value="${dashboard.audienciasCelebradas}"/>

            </h2>

            <small class="text-muted">
              Audiencias realizadas
            </small>

          </div>
        </div>
      </div>

    </div>

    <div class="card shadow-sm mb-4">

      <div class="card-body">

        <h5 class="fw-semibold mb-3"
            style="color: #294b38;">
          Próximas audiencias
        </h5>

        <div class="table-responsive">

          <table class="table aud-tabla align-middle">

            <thead>
            <tr>
              <th>Expediente</th>
              <th>Materia</th>
              <th>Mesa</th>
              <th>Fecha y hora</th>
              <th>Estado</th>
            </tr>
            </thead>

            <tbody>

            <c:forEach
                    var="audiencia"
                    items="${dashboard.proximasAudiencias}">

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
                  <c:out value="${audiencia.fechaHoraInicio.toLocalDate()}"/>

                  <c:out value="${audiencia.fechaHoraInicio.toLocalTime()}"/>
                </td>

                <td>
                                        <span class="aud-estado aud-estado-programada">
                                            Programada
                                        </span>
                </td>

              </tr>

            </c:forEach>

            <c:if test="${empty dashboard.proximasAudiencias}">

              <tr>
                <td colspan="5"
                    class="text-center text-muted py-5">

                  No tienes próximas audiencias
                  programadas.

                </td>
              </tr>

            </c:if>

            </tbody>

          </table>

        </div>

      </div>

    </div>

    <div class="card shadow-sm">

      <div class="card-body">

        <h5 class="fw-semibold mb-3"
            style="color: #294b38;">
          Accesos rápidos
        </h5>

        <div class="d-flex flex-wrap gap-2">

          <a href="<c:url value='/audiencias/mis-audiencias'/>"
             class="btn aud-btn-verde">

            Mis audiencias

          </a>

          <a href="<c:url value='/audiencias/historial'/>"
             class="btn btn-sij-secundario">

            Consultar historial

          </a>

        </div>

      </div>

    </div>

  </jsp:body>

</t:layout>