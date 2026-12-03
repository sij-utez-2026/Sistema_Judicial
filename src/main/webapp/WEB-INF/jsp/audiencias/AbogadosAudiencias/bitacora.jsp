<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Bitácora"
          modulo="audiencias"
          seccion="bitacora">

    <link rel="stylesheet"
          href="<c:url value='/recursos/audiencias/css/audiencias.css'/>">

    <n:migas/>

    <div class="mb-4">

        <h2>Bitácora de actividades</h2>

        <p class="text-muted">
            Consulta el historial de operaciones realizadas
            dentro del sistema de audiencias.
        </p>

    </div>

    <div class="row g-3 mb-4">

        <div class="col">

            <div class="card border-0 shadow-sm h-100">

                <div class="card-body">

                    <div class="d-flex justify-content-between">

                        <div>
                            <p class="text-muted mb-1">
                                Total de registros
                            </p>

                            <h3>${totalRegistros}</h3>
                        </div>

                        <i class="bi bi-clipboard-data fs-2"></i>

                    </div>

                </div>

            </div>

        </div>

        <div class="col">

            <div class="card border-0 shadow-sm h-100">

                <div class="card-body">

                    <div class="d-flex justify-content-between">

                        <div>
                            <p class="text-muted mb-1">
                                Consultas
                            </p>

                            <h3>${totalConsultas}</h3>
                        </div>

                        <i class="bi bi-eye fs-2 text-primary"></i>

                    </div>

                </div>

            </div>

        </div>

        <div class="col">

            <div class="card border-0 shadow-sm h-100">

                <div class="card-body">

                    <div class="d-flex justify-content-between">

                        <div>
                            <p class="text-muted mb-1">
                                Creaciones
                            </p>

                            <h3>${totalCreaciones}</h3>
                        </div>

                        <i class="bi bi-plus-circle fs-2 text-success"></i>

                    </div>

                </div>

            </div>

        </div>

        <div class="col">

            <div class="card border-0 shadow-sm h-100">

                <div class="card-body">

                    <div class="d-flex justify-content-between">

                        <div>
                            <p class="text-muted mb-1">
                                Ediciones
                            </p>

                            <h3>${totalEdiciones}</h3>
                        </div>

                        <i class="bi bi-pencil-square fs-2 text-warning"></i>

                    </div>

                </div>

            </div>

        </div>

        <div class="col">

            <div class="card border-0 shadow-sm h-100">

                <div class="card-body">

                    <div class="d-flex justify-content-between">

                        <div>
                            <p class="text-muted mb-1">
                                Finalizaciones
                            </p>

                            <h3>${totalFinalizaciones}</h3>
                        </div>

                        <i class="bi bi-check-circle fs-2 text-success"></i>

                    </div>

                </div>

            </div>

        </div>

    </div>

    <div class="card border-0 shadow-sm">

        <div class="card-body">

            <div class="row g-3 mb-3">

                <div class="col-md-6">

                    <input type="search"
                           class="form-control"
                           id="buscador"
                           placeholder="Buscar usuario, acción o referencia...">

                </div>

                <div class="col-md-3">

                    <select class="form-select"
                            id="filtroOperacion">

                        <option value="">
                            Todas las operaciones
                        </option>

                        <option value="CONSULTA">
                            Consulta
                        </option>

                        <option value="CREACION">
                            Creación
                        </option>

                        <option value="EDICION">
                            Edición
                        </option>

                        <option value="FINALIZACION">
                            Finalización
                        </option>

                    </select>

                </div>

                <div class="col-md-3">

                    <select class="form-select"
                            id="filtroRol">

                        <option value="">
                            Todos los roles
                        </option>

                        <option value="AUDIENCIAS_ADMIN">
                            Administrador
                        </option>

                        <option value="AUDIENCIAS_ABOGADO">
                            Abogado de audiencias
                        </option>

                    </select>

                </div>

            </div>

            <div class="row g-3 mb-4 align-items-end">

                <div class="col-md-3">

                    <label for="fechaDesde"
                           class="form-label">
                        Desde
                    </label>

                    <input type="date"
                           class="form-control"
                           id="fechaDesde">

                </div>

                <div class="col-md-3">

                    <label for="fechaHasta"
                           class="form-label">
                        Hasta
                    </label>

                    <input type="date"
                           class="form-control"
                           id="fechaHasta">

                </div>

                <div class="col-md-3">

                    <button type="button"
                            class="btn btn-outline-secondary"
                            id="btnLimpiarFiltros">

                        <i class="bi bi-arrow-counterclockwise"></i>

                        Limpiar filtros

                    </button>

                </div>

            </div>

            <div id="mensajeFechas"
                 class="alert alert-warning d-none">

                La fecha inicial no puede ser mayor
                que la fecha final.

            </div>

            <div class="table-responsive">

                <table class="table aud-tabla align-middle">

                    <thead>

                    <tr>
                        <th>Usuario</th>
                        <th>Rol</th>
                        <th>Acción realizada</th>
                        <th>Operación</th>
                        <th>Referencia</th>
                        <th>Fecha y hora</th>
                    </tr>

                    </thead>

                    <tbody id="tablaBitacora">

                    <c:forEach var="registro" items="${registros}">

                        <tr class="aud-fila-bitacora"

                            data-operacion="<c:out value='${registro.operacion}'/>"
                            data-rol="<c:out value='${registro.rol}'/>"
                            data-fecha="${registro.fechaHora}">

                            <td>

                                <c:choose>

                                    <c:when test="${empty registro.nombreUsuario}">
                                        Usuario no disponible
                                    </c:when>

                                    <c:otherwise>
                                        <c:out value="${registro.nombreUsuario}"/>
                                    </c:otherwise>

                                </c:choose>

                            </td>

                            <td>

                                <c:choose>

                                    <c:when test="${registro.rol eq 'AUDIENCIAS_ADMIN'}">
                                        Administrador
                                    </c:when>

                                    <c:when test="${registro.rol eq 'AUDIENCIAS_ABOGADO'}">
                                        Abogado de audiencias
                                    </c:when>

                                    <c:otherwise>
                                        <c:out value="${registro.rol}"
                                               default="No disponible"/>
                                    </c:otherwise>

                                </c:choose>

                            </td>

                            <td>
                                <c:out value="${registro.tipoAccion}"/>
                            </td>

                            <td>

                                <c:choose>

                                    <c:when test="${registro.operacion eq 'CONSULTA'}">

                                        <span class="aud-estado aud-estado-programada">
                                            Consulta
                                        </span>

                                    </c:when>

                                    <c:when test="${registro.operacion eq 'CREACION'}">

                                        <span class="aud-estado aud-estado-activo">
                                            Creación
                                        </span>

                                    </c:when>

                                    <c:when test="${registro.operacion eq 'EDICION'}">

                                        <span class="aud-estado aud-estado-pendiente">
                                            Edición
                                        </span>

                                    </c:when>

                                    <c:when test="${registro.operacion eq 'FINALIZACION'}">

                                        <span class="badge bg-secondary">
                                            Finalización
                                        </span>

                                    </c:when>

                                    <c:otherwise>

                                        <c:out value="${registro.operacion}"/>

                                    </c:otherwise>

                                </c:choose>

                            </td>

                            <td>
                                <c:out value="${registro.referencia}"/>
                            </td>

                            <td class="fecha-registro">
                                    ${registro.fechaHora}
                            </td>

                        </tr>

                    </c:forEach>

                    <tr id="filaSinResultados" class="d-none">

                        <td colspan="6"
                            class="text-center text-muted py-4">

                            No se encontraron registros.

                        </td>

                    </tr>

                    </tbody>

                </table>

            </div>

            <div class="d-flex justify-content-between align-items-center">

                <span id="totalRegistros"
                      class="text-muted">
                </span>

                <div id="paginacion"
                     class="d-flex gap-1">
                </div>

            </div>

        </div>

    </div>

    <script src="<c:url value='/recursos/audiencias/js/bitacora.js'/>"
            defer>
    </script>

</t:layout>