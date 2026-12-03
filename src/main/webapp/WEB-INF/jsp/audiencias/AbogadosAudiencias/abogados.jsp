<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Abogados" modulo="audiencias" seccion="abogados">

    <jsp:attribute name="estilos">
        <link rel="stylesheet" href="<c:url value='/recursos/audiencias/css/audiencias.css'/>">
    </jsp:attribute>

    <jsp:attribute name="scripts">
        <script src="<c:url value='/recursos/audiencias/js/abogados.js'/>"></script>
    </jsp:attribute>

    <jsp:body>

        <n:migas>Abogados</n:migas>

        <div class="d-flex justify-content-between align-items-center flex-wrap gap-3">

            <n:encabezado
                    titulo="Gestión de abogados"
                    descripcion="Consulta y administra los abogados de audiencias registrados"/>

            <c:if test="${not usuarioSesion.administradorGeneral}">
            <button type="button"
                    id="btnNuevoAbogado"
                    class="btn aud-btn-verde">
                + Registrar abogado
            </button>
            </c:if>

        </div>

        <c:if test="${not empty contrasenaTemporal}">
            <div class="modal fade aud-modal" id="modalCredenciales"
                 tabindex="-1" aria-labelledby="tituloCredenciales" aria-hidden="true">
                <div class="modal-dialog modal-dialog-centered">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h5 class="modal-title" id="tituloCredenciales">Credenciales temporales</h5>
                        </div>
                        <div class="modal-body">
                            <p>Entrega esta contraseña al abogado de forma segura.
                                Solo se muestra en esta respuesta.</p>
                            <label for="contrasenaTemporal" class="form-label">Contraseña temporal</label>
                            <input id="contrasenaTemporal" class="form-control" type="text"
                                   autocomplete="off" readonly
                                   value="<c:out value='${contrasenaTemporal}'/>">
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn aud-btn-verde" data-bs-dismiss="modal">Cerrar</button>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>

        <n:tarjeta titulo="Abogados registrados" clase="mt-4">

            <div class="row g-3 mb-4">

                <div class="col-md-8">

                    <label for="buscador" class="form-label">
                        Buscar abogado
                    </label>

                    <input type="text"
                           id="buscador"
                           class="form-control"
                           placeholder="Buscar por nombre, correo o teléfono">

                </div>

                <div class="col-md-4">

                    <label for="filtroEstado" class="form-label">
                        Estado
                    </label>

                    <select id="filtroEstado" class="form-select">

                        <option value="">Todos los estados</option>
                        <option value="Activo">Activo</option>
                        <option value="Inactivo">Inactivo</option>

                    </select>

                </div>

            </div>

            <div class="table-responsive">

                <table class="table table-hover aud-tabla">

                    <thead>
                    <tr>
                        <th>Nombre completo</th>
                        <th>Correo electrónico</th>
                        <th>Teléfono</th>
                        <th>Materia</th>
                        <th>Mesa</th>
                        <th>Estado</th>
                        <th>Acciones</th>
                    </tr>
                    </thead>

                    <tbody id="tablaAbogados">

                    <c:forEach var="abogado" items="${abogados}">

                        <tr class="aud-fila-abogado"
                            data-id="<c:out value='${abogado.idUsuario}'/>"
                            data-nombre="<c:out value='${abogado.nombre}'/>"
                            data-apellido-paterno="<c:out value='${abogado.apellidoPaterno}'/>"
                            data-apellido-materno="<c:out value='${abogado.apellidoMaterno}'/>"
                            data-correo="<c:out value='${abogado.correo}'/>"
                            data-telefono="<c:out value='${abogado.telefono}'/>"
                            data-cedula="<c:out value='${abogado.cedulaProfesional}'/>"
                            data-fecha="<c:out value='${abogado.fechaNombramiento}'/>"
                            data-materia="<c:out value='${abogado.claveMateria}'/>"
                            data-estado="${abogado.status ? 'Activo' : 'Inactivo'}">

                            <td>
                                <c:out value="${abogado.nombreCompleto}"/>
                            </td>

                            <td>
                                <c:out value="${abogado.correo}"/>
                            </td>

                            <td>
                                <c:out value="${abogado.telefono}"/>
                            </td>

                            <td>
                                <c:out value="${abogado.nombreMateria}"
                                       default="Sin materia"/>
                            </td>

                            <td>
                                <c:choose>
                                    <c:when test="${empty abogado.nombreMesa}">
                                        <span class="text-muted">
                                            Sin asignar
                                        </span>
                                    </c:when>

                                    <c:otherwise>
                                        <c:out value="${abogado.nombreMesa}"/>
                                    </c:otherwise>
                                </c:choose>
                            </td>

                            <td>

                                <c:choose>

                                    <c:when test="${abogado.status}">
                                        <span class="aud-estado aud-estado-activo">
                                            Activo
                                        </span>
                                    </c:when>

                                    <c:otherwise>
                                        <span class="aud-estado aud-estado-inactivo">
                                            Inactivo
                                        </span>
                                    </c:otherwise>

                                </c:choose>

                            </td>

                            <td class="text-nowrap">

                                <c:if test="${not usuarioSesion.administradorGeneral}">
                                <button type="button"
                                        class="btn btn-sm aud-btn-editar me-2 btnEditarAbogado">
                                    Editar
                                </button>

                                <button type="button"
                                        class="btn btn-sm aud-btn-estado btnCambiarEstado">

                                    <c:choose>
                                        <c:when test="${abogado.status}">
                                            Desactivar
                                        </c:when>

                                        <c:otherwise>
                                            Activar
                                        </c:otherwise>
                                    </c:choose>

                                </button>
                                </c:if>

                            </td>

                        </tr>

                    </c:forEach>

                    <tr id="filaSinResultados" class="d-none">
                        <td colspan="7"
                            class="text-center text-muted py-4">
                            No se encontraron abogados
                        </td>
                    </tr>

                    </tbody>

                </table>

            </div>

            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mt-3">

                <small id="totalRegistros" class="text-muted"></small>

                <div id="paginacion" class="d-flex gap-1"></div>

            </div>

        </n:tarjeta>

        <div class="modal fade aud-modal"
             id="modalAbogado"
             tabindex="-1"
             aria-labelledby="tituloModal"
             aria-hidden="true">

            <div class="modal-dialog modal-lg modal-dialog-centered">

                <div class="modal-content">

                    <div class="modal-header">

                        <h5 class="modal-title" id="tituloModal">
                            Registrar abogado
                        </h5>

                        <button type="button"
                                class="btn-close btn-close-white"
                                data-bs-dismiss="modal"
                                aria-label="Cerrar">
                        </button>

                    </div>

                    <form id="formAbogado"
                          method="post"
                          action="<c:url value='/audiencias/abogados'/>">
                        <n:csrf/>

                        <div class="modal-body">

                            <input type="hidden"
                                   id="accionAbogado"
                                   name="accion"
                                   value="registrar">

                            <input type="hidden"
                                   id="idAbogado"
                                   name="idUsuario">

                            <p class="small text-muted mb-3">Los campos marcados con <span class="text-danger">*</span> son obligatorios.</p>

                            <div class="row g-3">

                                <div class="col-md-12">

                                    <label for="nombre" class="form-label">
                                        Nombre(s) <span class="text-danger" aria-hidden="true">*</span>
                                    </label>

                                    <input type="text"
                                           id="nombre"
                                           name="nombre"
                                           class="form-control"
                                           maxlength="50"
                                           required>

                                </div>

                                <div class="col-md-6">

                                    <label for="apellidoPaterno" class="form-label">
                                        Apellido paterno <span class="text-danger" aria-hidden="true">*</span>
                                    </label>

                                    <input type="text"
                                           id="apellidoPaterno"
                                           name="apellidoPaterno"
                                           class="form-control"
                                           maxlength="50"
                                           required>

                                </div>

                                <div class="col-md-6">

                                    <label for="apellidoMaterno" class="form-label">
                                        Apellido materno
                                    </label>

                                    <input type="text"
                                           id="apellidoMaterno"
                                           name="apellidoMaterno"
                                           class="form-control"
                                           maxlength="50">

                                </div>

                                <div class="col-md-6">

                                    <label for="correo" class="form-label">
                                        Correo electrónico <span class="text-danger" aria-hidden="true">*</span>
                                    </label>

                                    <input type="email"
                                           id="correo"
                                           name="correo"
                                           class="form-control"
                                           maxlength="150"
                                           required>

                                </div>

                                <div class="col-md-6">

                                    <label for="telefono" class="form-label">
                                        Teléfono <span class="text-danger" aria-hidden="true">*</span>
                                    </label>

                                    <input type="tel"
                                           id="telefono"
                                           name="telefono"
                                           class="form-control"
                                           maxlength="10"
                                           minlength="10"
                                           pattern="[0-9]{10}"
                                           inputmode="numeric"
                                           placeholder="10 dígitos"
                                           required>

                                </div>

                                <div class="col-md-6">

                                    <label for="cedulaProfesional" class="form-label">
                                        Cédula profesional <span class="text-danger" aria-hidden="true">*</span>
                                    </label>

                                    <input type="text"
                                           id="cedulaProfesional"
                                           name="cedulaProfesional"
                                           class="form-control"
                                           maxlength="20" required>

                                </div>

                                <div class="col-md-6">

                                    <label for="fechaNombramiento" class="form-label">
                                        Fecha de nombramiento
                                    </label>

                                    <input type="date"
                                           id="fechaNombramiento"
                                           name="fechaNombramiento"
                                           class="form-control">

                                </div>

                                <div class="col-md-12">

                                    <label for="materia" class="form-label">
                                        Materia <span class="text-danger" aria-hidden="true">*</span>
                                    </label>

                                    <select id="materia"
                                            name="claveMateria"
                                            class="form-select"
                                            required>

                                        <option value="">
                                            Seleccionar materia
                                        </option>

                                        <c:forEach var="materia" items="${materias}">

                                            <option value="<c:out value='${materia.claveMateria}'/>">
                                                <c:out value="${materia.nombre}"/>
                                            </option>

                                        </c:forEach>

                                    </select>

                                    <small class="text-muted">
                                        La mesa se asignará posteriormente
                                        desde Gestión de mesas.
                                    </small>

                                </div>

                            </div>

                            <div id="mensajeError"
                                 class="alert alert-danger mt-3 d-none">
                            </div>

                        </div>

                        <div class="modal-footer">

                            <button type="button"
                                    class="btn btn-outline-secondary"
                                    data-bs-dismiss="modal">
                                Cancelar
                            </button>

                            <button type="submit"
                                    id="btnGuardarAbogado"
                                    class="btn aud-btn-verde">
                                Guardar abogado
                            </button>

                        </div>

                    </form>

                </div>

            </div>

        </div>

        <form id="formEstadoAbogado"
              method="post"
              action="<c:url value='/audiencias/abogados'/>">
            <n:csrf/>

            <input type="hidden"
                   name="accion"
                   value="cambiarEstado">

            <input type="hidden"
                   id="idEstadoAbogado"
                   name="idUsuario">

            <input type="hidden"
                   id="nuevoEstado"
                   name="status">

        </form>

    </jsp:body>

</t:layout>
