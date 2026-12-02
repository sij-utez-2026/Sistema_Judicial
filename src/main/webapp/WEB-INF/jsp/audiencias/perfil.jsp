<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Mi perfil"
          modulo="audiencias"
          seccion="perfil">

  <link rel="stylesheet"
        href="<c:url value='/recursos/audiencias/css/audiencias.css'/>">

  <n:migas/>

  <c:set var="nombreRol"
         value="${esAbogado ? 'Abogado de audiencias' : 'Administrador de audiencias'}"/>

  <div class="mb-4">

    <h2>Mi perfil</h2>

    <p class="text-muted">
      Consulta y administra tu información personal.
    </p>

  </div>

  <div class="card border-0 shadow-sm mb-4">

    <div class="card-body p-4">

      <div class="d-flex align-items-center gap-3">

        <div class="rounded-circle bg-light p-3">

          <i class="bi bi-person-circle fs-1"
             style="color: #294b38;">
          </i>

        </div>

        <div>

          <h4 class="mb-1">

            <c:out value="${perfil.nombreCompleto}"/>

          </h4>

          <p class="text-muted mb-2">

            <c:out value="${nombreRol}"/>

          </p>

          <c:choose>

            <c:when test="${perfil.status}">

                            <span class="aud-estado aud-estado-activo">
                                Cuenta activa
                            </span>

            </c:when>

            <c:otherwise>

                            <span class="aud-estado aud-estado-inactivo">
                                Cuenta inactiva
                            </span>

            </c:otherwise>

          </c:choose>

        </div>

      </div>

    </div>

  </div>

  <div class="card border-0 shadow-sm mb-4">

    <div class="card-body p-4">

      <div class="d-flex justify-content-between
                        align-items-center mb-4">

        <h5 class="mb-0">
          Información personal
        </h5>

        <button type="button"
                class="btn aud-btn-verde"
                id="btnEditarPerfil">

          <i class="bi bi-pencil-square me-1"></i>

          Editar perfil

        </button>

      </div>

      <div id="mensajeError"
           class="alert alert-danger d-none"
           role="alert">
      </div>

      <form id="formPerfil"
            method="post"
            data-es-abogado="${esAbogado}"
            action="<c:url value='/audiencias/perfil'/>">

        <n:csrf/>

        <input type="hidden"
               name="accion"
               value="actualizar">

        <div class="row g-4">

          <div class="col-md-12">

            <label for="nombre"
                   class="form-label">

              Nombre

            </label>

            <input type="text"
                   class="form-control ${esAdministrador ? 'campo-editable' : ''}"
                   id="nombre"
                   name="nombre"
                   maxlength="50"
                   value="<c:out value='${perfil.nombre}'/>"
                   required
                   readonly>

          </div>

          <div class="col-md-6">

            <label for="apellidoPaterno"
                   class="form-label">

              Apellido paterno

            </label>

            <input type="text"
                   class="form-control ${esAdministrador ? 'campo-editable' : ''}"
                   id="apellidoPaterno"
                   name="apellidoPaterno"
                   maxlength="50"
                   value="<c:out value='${perfil.apellidoPaterno}'/>"
                   required
                   readonly>

          </div>

          <div class="col-md-6">

            <label for="apellidoMaterno"
                   class="form-label">

              Apellido materno

            </label>

            <input type="text"
                   class="form-control ${esAdministrador ? 'campo-editable' : ''}"
                   id="apellidoMaterno"
                   name="apellidoMaterno"
                   maxlength="50"
                   value="<c:out value='${perfil.apellidoMaterno}'/>"
                   readonly>

          </div>

          <div class="col-md-6">

            <label for="correo"
                   class="form-label">

              Correo electrónico

            </label>

            <input type="email"
                   class="form-control"
                   id="correo"
                   value="<c:out value='${perfil.correo}'/>"
                   readonly>

            <small class="text-muted">

              Correo asociado a tu cuenta de acceso.

            </small>

          </div>

          <div class="col-md-6">

            <label for="telefono"
                   class="form-label">

              Teléfono

            </label>

            <input type="tel"
                   class="form-control campo-editable"
                   id="telefono"
                   name="telefono"
                   maxlength="10"
                   minlength="10"
                   pattern="[0-9]{10}"
                   inputmode="numeric"
                   value="<c:out value='${perfil.telefono}'/>"
                   required
                   readonly>

          </div>

          <div class="col-md-12">

            <label for="rol"
                   class="form-label">

              Rol

            </label>

            <input type="text"
                   class="form-control"
                   id="rol"
                   value="<c:out value='${nombreRol}'/>"
                   readonly>

          </div>

        </div>

        <c:if test="${esAbogado}">

          <div class="alert alert-light border mt-4 mb-0">

            <i class="bi bi-info-circle me-2"></i>

            Únicamente puedes modificar tu número
            de teléfono. Para actualizar los demás
            datos, contacta al administrador de audiencias.

          </div>

        </c:if>

        <div id="accionesPerfil"
             class="d-none justify-content-end gap-2 mt-4">

          <button type="button"
                  class="btn btn-outline-secondary"
                  id="btnCancelarPerfil">

            Cancelar

          </button>

          <button type="submit"
                  class="btn aud-btn-verde"
                  id="btnGuardarPerfil">

            <i class="bi bi-check-lg me-1"></i>

            Guardar cambios

          </button>

        </div>

      </form>

    </div>

  </div>

  <c:if test="${esAbogado}">

    <div class="card border-0 shadow-sm mb-4">

      <div class="card-body p-4">

        <h5 class="mb-4">

          Información profesional

        </h5>

        <div class="row g-4">

          <div class="col-md-6">

            <label for="cedulaProfesional"
                   class="form-label">

              Cédula profesional

            </label>

            <input type="text"
                   class="form-control"
                   id="cedulaProfesional"
                   value="<c:out value='${empty perfil.cedulaProfesional ? "No registrada" : perfil.cedulaProfesional}'/>"
                   readonly>

          </div>

          <div class="col-md-6">

            <label for="fechaNombramiento"
                   class="form-label">

              Fecha de nombramiento

            </label>

            <input type="text"
                   class="form-control"
                   id="fechaNombramiento"
                   value="<c:out value='${empty perfil.fechaNombramiento ? "No registrada" : perfil.fechaNombramiento}'/>"
                   readonly>

          </div>

          <div class="col-md-6">

            <label for="materia"
                   class="form-label">

              Materia asignada

            </label>

            <input type="text"
                   class="form-control"
                   id="materia"
                   value="<c:out value='${empty perfil.materia ? "Sin asignar" : perfil.materia}'/>"
                   readonly>

          </div>

          <div class="col-md-6">

            <label for="mesa"
                   class="form-label">

              Mesa asignada

            </label>

            <input type="text"
                   class="form-control"
                   id="mesa"
                   value="<c:out value='${empty perfil.mesa ? "Sin asignar" : perfil.mesa}'/>"
                   readonly>

          </div>

          <div class="col-md-6">

            <label for="distrito"
                   class="form-label">

              Distrito

            </label>

            <input type="text"
                   class="form-control"
                   id="distrito"
                   value="<c:out value='${empty perfil.distrito ? "Sin asignar" : perfil.distrito}'/>"
                   readonly>

          </div>

          <div class="col-md-6">

            <label for="juzgado"
                   class="form-label">

              Juzgado

            </label>

            <input type="text"
                   class="form-control"
                   id="juzgado"
                   value="<c:out value='${empty perfil.juzgado ? "Sin asignar" : perfil.juzgado}'/>"
                   readonly>

          </div>

        </div>

        <div class="alert alert-light border mt-4 mb-0">

          <i class="bi bi-info-circle me-2"></i>

          La información profesional es administrada
          por el administrador de audiencias.

        </div>

      </div>

    </div>

  </c:if>

  <script src="<c:url value='/recursos/audiencias/js/perfil.js'/>"
          defer>
  </script>

</t:layout>