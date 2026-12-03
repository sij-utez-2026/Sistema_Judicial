<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<t:layout titulo="Mesas" modulo="audiencias" seccion="mesas">

  <link rel="stylesheet"
        href="<c:url value='/recursos/audiencias/css/audiencias.css'/>">

  <n:migas/>

  <div class="d-flex justify-content-between align-items-center mb-4">

    <div>
      <h2>Gestión de mesas</h2>
      <p class="text-muted">
        Administra las mesas de audiencias y sus abogados asignados.
      </p>
    </div>

    <c:if test="${not usuarioSesion.administradorGeneral}">
    <button type="button"
            class="btn aud-btn-verde d-inline-flex align-items-center gap-2"
            id="btnNuevaMesa">

      <svg xmlns="http://www.w3.org/2000/svg"
           width="16"
           height="16"
           viewBox="0 0 16 16"
           fill="none"
           stroke="currentColor"
           stroke-width="2"
           stroke-linecap="round"
           aria-hidden="true">

        <path d="M8 3v10M3 8h10"/>

      </svg>

      Nueva mesa

    </button>
    </c:if>

  </div>

  <div class="card border-0 shadow-sm">

    <div class="card-body">

      <div class="row g-3 mb-4">

        <div class="col-md-6">

          <input type="search"
                 class="form-control"
                 id="buscador"
                 placeholder="Buscar mesa, juzgado o abogado...">

        </div>

        <div class="col-md-3">

          <select class="form-select" id="filtroMateria">

            <option value="">Todas las materias</option>

            <c:forEach var="materia" items="${materias}">

              <option value="${materia.claveMateria}">
                <c:out value="${materia.nombre}"/>
              </option>

            </c:forEach>

          </select>

        </div>

        <div class="col-md-3">

          <select class="form-select" id="filtroEstado">

            <option value="">Todos los estados</option>
            <option value="ACTIVO">Activo</option>
            <option value="INACTIVO">Inactivo</option>

          </select>

        </div>

      </div>

      <div class="table-responsive">

        <table class="table aud-tabla align-middle">

          <thead>

          <tr>
            <th>Mesa</th>
            <th>Materia</th>
            <th>Distrito</th>
            <th>Juzgado</th>
            <th>Abogado</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>

          </thead>

          <tbody id="tablaMesas">

          <c:forEach var="mesa" items="${mesas}">

            <tr class="aud-fila-mesa"
                data-id="${mesa.idMesa}"
                data-nombre="<c:out value='${mesa.nombreMesa}'/>"
                data-materia="${mesa.claveMateria}"
                data-distrito="${mesa.idDistrito}"
                data-juzgado="${mesa.claveJuzgado}"
                data-abogado="${mesa.idAbogadoAsignado}"
                data-estado="${mesa.estado}">

              <td>
                <c:out value="${mesa.nombreMesa}"/>
              </td>

              <td>
                <c:out value="${mesa.nombreMateria}"/>
              </td>

              <td>
                <c:out value="${mesa.nombreDistrito}"/>
              </td>

              <td>
                <c:out value="${mesa.nombreJuzgado}"/>
              </td>

              <td>
                <c:out value="${mesa.nombreAbogado}"/>
              </td>

              <td>

                <c:choose>

                  <c:when test="${mesa.estado eq 'ACTIVO'}">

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

              <td>

                <div class="d-flex flex-wrap gap-2">

                  <c:if test="${not usuarioSesion.administradorGeneral}">
                  <button type="button"
                          class="btn aud-btn-editar btnEditarMesa w-auto px-2 d-inline-flex align-items-center gap-1"
                          title="Editar mesa"
                          aria-label="Editar mesa">

                    <i class="bi bi-pencil-square"></i>
                    <span>Editar</span>

                  </button>

                  <button type="button"
                          class="btn aud-btn-estado btnCambiarEstado w-auto px-2 d-inline-flex align-items-center gap-1"
                          title="${mesa.estado eq 'ACTIVO' ? 'Desactivar mesa' : 'Activar mesa'}"
                          aria-label="${mesa.estado eq 'ACTIVO' ? 'Desactivar mesa' : 'Activar mesa'}">

                    <i class="bi bi-arrow-repeat"></i>

                    <c:choose>

                      <c:when test="${mesa.estado eq 'ACTIVO'}">
                        <span>Desactivar</span>
                      </c:when>

                      <c:otherwise>
                        <span>Activar</span>
                      </c:otherwise>

                    </c:choose>

                  </button>
                  </c:if>

                </div>

              </td>

            </tr>

          </c:forEach>

          <tr id="filaSinResultados" class="d-none">

            <td colspan="7" class="text-center py-4 text-muted">
              No se encontraron mesas.
            </td>

          </tr>

          </tbody>

        </table>

      </div>

      <div class="d-flex justify-content-between align-items-center">

        <span id="totalRegistros" class="text-muted"></span>

        <div id="paginacion" class="d-flex gap-1"></div>

      </div>

    </div>

  </div>

  <div class="modal fade aud-modal"
       id="modalMesa"
       tabindex="-1"
       aria-labelledby="tituloModal">

    <div class="modal-dialog modal-dialog-centered">

      <div class="modal-content">

        <div class="modal-header">

          <h5 class="modal-title" id="tituloModal">
            Registrar mesa
          </h5>

          <button type="button"
                  class="btn-close"
                  data-bs-dismiss="modal"
                  aria-label="Cerrar">
          </button>

        </div>

        <form id="formMesa"
              method="post"
              action="<c:url value='/audiencias/mesas'/>">

          <n:csrf/>

          <input type="hidden"
                 name="accion"
                 id="accionMesa"
                 value="registrar">

          <input type="hidden"
                 name="idMesa"
                 id="idMesa">

          <div class="modal-body">

            <div class="mb-3">

              <label for="nombreMesa" class="form-label">
                Nombre de la mesa
                <span class="text-danger">*</span>
              </label>

              <input type="text"
                     class="form-control"
                     id="nombreMesa"
                     name="nombreMesa"
                     maxlength="100"
                     required>

            </div>

            <div class="mb-3">

              <label for="materia" class="form-label">
                Materia
                <span class="text-danger">*</span>
              </label>

              <select class="form-select"
                      id="materia"
                      name="claveMateria"
                      required>

                <option value="">
                  Selecciona una materia
                </option>

                <c:forEach var="materia" items="${materias}">

                  <option value="${materia.claveMateria}">
                    <c:out value="${materia.nombre}"/>
                  </option>

                </c:forEach>

              </select>

            </div>

            <div class="mb-3">

              <label for="distrito" class="form-label">
                Distrito
                <span class="text-danger">*</span>
              </label>

              <select class="form-select"
                      id="distrito"
                      disabled>

                <option value="${idDistrito}" selected>
                  <c:out value="${nombreDistrito}"/>
                </option>

              </select>

            </div>

            <div class="mb-3">

              <label for="juzgado" class="form-label">
                Juzgado
                <span class="text-danger">*</span>
              </label>

              <select class="form-select"
                      id="juzgado"
                      disabled>

                <option value="${claveJuzgado}"
                        data-distrito="${idDistrito}"
                        selected>

                  <c:out value="${nombreJuzgado}"/>

                </option>

              </select>

              <small class="text-muted">
                El distrito y juzgado corresponden a tu asignación
                como administrador.
              </small>

            </div>

            <div class="mb-3">

              <label for="abogado" class="form-label">
                Abogado asignado
                <span class="text-danger">*</span>
              </label>

              <select class="form-select"
                      id="abogado"
                      name="idAbogadoAsignado"
                      required>

                <option value="">
                  Selecciona un abogado
                </option>

                <c:forEach var="abogado" items="${abogados}">

                  <option value="${abogado.idUsuario}"
                          data-materia="${abogado.claveMateria}"
                          data-ocupado="${not empty abogado.nombreMesa}">

                    <c:out value="${abogado.nombreCompleto}"/>

                  </option>

                </c:forEach>

              </select>

              <small class="text-muted">
                Solo se mostrarán abogados activos y disponibles
                de la materia seleccionada.
              </small>

            </div>

            <small class="text-muted">
              <span class="text-danger">*</span>
              Campos obligatorios.
            </small>

            <div id="mensajeError"
                 class="alert alert-danger d-none mt-3">
            </div>

          </div>

          <div class="modal-footer">

            <button type="button"
                    class="btn btn-outline-secondary"
                    data-bs-dismiss="modal">
              Cancelar
            </button>

            <button type="submit"
                    class="btn aud-btn-verde"
                    id="btnGuardarMesa">
              Guardar mesa
            </button>

          </div>

        </form>

      </div>

    </div>

  </div>

  <form id="formEstadoMesa"
        method="post"
        action="<c:url value='/audiencias/mesas'/>">

    <n:csrf/>

    <input type="hidden"
           name="accion"
           value="cambiarEstado">

    <input type="hidden"
           name="idMesa"
           id="idEstadoMesa">

    <input type="hidden"
           name="estado"
           id="nuevoEstado">

  </form>

  <script src="<c:url value='/recursos/audiencias/js/mesas.js'/>"
          defer>
  </script>

</t:layout>