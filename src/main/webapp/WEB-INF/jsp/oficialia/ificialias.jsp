<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout titulo="Oficialías de Partes" modulo="oficialia" seccion="oficialias">
    <jsp:attribute name="estilos">
        <link rel="stylesheet" href="<c:url value='/recursos/oficialia/css/oficialia.css?v=5'/>">
    </jsp:attribute>
    <jsp:attribute name="scripts">
        <script src="<c:url value='/recursos/oficialia/js/main.js?v=5'/>"></script>
    </jsp:attribute>
    <jsp:body>
        <div class="d-flex justify-content-between align-items-end mb-4 flex-wrap gap-2">
            <div>
                <div class="ofi-eyebrow mb-1">ESTRUCTURA JUDICIAL</div>
                <h1 class="sij-titulo mt-0 mb-1" style="font-size: 2rem; font-weight: 600;">Oficialías de Partes</h1>
                <p class="sij-descripcion mb-0" style="font-size: 0.95rem;">Administra las Oficialías vinculadas a los juzgados existentes y su administrador asignado.</p>
            </div>
            <div>
                <button type="button" class="btn btn-primary" data-open-modal="modalNuevaOficialia">
                    + Nueva Oficialía
                </button>
            </div>
        </div>

        <div class="sij-tarjeta p-0 overflow-hidden shadow-sm">
            <div class="d-flex justify-content-between align-items-center p-3 px-4 border-bottom bg-white flex-wrap gap-2">
                <div class="ofi-search-wrapper" style="max-width: 400px; width: 100%;">
                    <div class="position-relative">
                        <span style="position: absolute; left: 0.9rem; top: 50%; transform: translateY(-50%); color: var(--sij-texto-suave); pointer-events: none;">
                            <n:icono nombre="buscar" tamano="15"/>
                        </span>
                        <input type="text" class="form-control search-input" style="padding-left: 2.5rem;" placeholder="Buscar Oficialía..." autofocus>
                    </div>
                </div>
                <div>
                    <span class="sij-texto-chico table-records-badge"><c:out value="${oficialias.size()}"/> registros</span>
                </div>
            </div>

            <div class="table-responsive">
                <table class="table sij-tabla align-middle mb-0">
                    <thead>
                    <tr>
                        <th style="width: 120px;">CLAVE</th>
                        <th>NOMBRE DE LA OFICIALÍA</th>
                        <th>JUZGADO</th>
                        <th>ADMINISTRADOR ASIGNADO</th>
                        <th style="width: 150px;">ESTADO</th>
                        <th style="width: 145px;" class="text-center">ACCIONES</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty oficialias}">
                            <tr>
                                <td colspan="6" class="text-center py-4 text-muted">
                                    No se encontraron oficialías registradas.
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="o" items="${oficialias}">
                                <tr data-fila>
                                    <td>
                                        <span class="ofi-badge-code"><c:out value="${o.clave}"/></span>
                                    </td>
                                    <td class="fw-semibold"><c:out value="${o.nombre}"/></td>
                                    <td><c:out value="${empty o.juzgado ? '—' : o.juzgado}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${o.tieneAdministrador}">
                                                <div class="fw-semibold"><c:out value="${o.adminNombre}"/></div>
                                                <div class="sij-texto-chico"><c:out value="${o.adminCorreo}"/></div>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="ofi-sin-asignar">Sin asignar</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <form action="<c:url value='/oficialia/oficialias'/>" method="post" class="ofi-switch-form">
                                            <n:csrf/>
                                            <input type="hidden" name="action" value="toggle">
                                            <input type="hidden" name="clave" value="<c:out value='${o.clave}'/>">
                                            <label class="ofi-switch" title="Cambiar estado">
                                                <input type="checkbox"${o.activo ? ' checked' : ''} onchange="this.form.submit()">
                                                <span class="ofi-slider"></span>
                                                <span class="ofi-switch-text"><c:out value="${o.estadoTexto}"/></span>
                                            </label>
                                        </form>
                                    </td>
                                    <td class="text-center">
                                        <div class="d-inline-flex gap-2">
                                            <button type="button" class="ofi-btn-action" title="Editar oficialía"
                                                    data-editar-oficialia
                                                    data-clave="<c:out value='${o.clave}'/>"
                                                    data-nombre="<c:out value='${o.nombre}'/>"
                                                    data-clavejuzgado="<c:out value='${o.claveJuzgado}'/>">
                                                <n:icono nombre="editar" tamano="15"/>
                                            </button>
                                            <button type="button" class="ofi-btn-action" title="Crear / asignar administrador"
                                                    data-asignar-admin
                                                    data-clave="<c:out value='${o.clave}'/>"
                                                    data-nombre="<c:out value='${o.nombre}'/>"
                                                    data-admin="<c:out value='${o.adminNombre}'/>">
                                                <n:icono nombre="persona" tamano="15"/>
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                    </tbody>
                </table>
            </div>

            <div class="p-3 px-4 border-top bg-white sij-texto-chico table-footer text-muted">
                Mostrando <c:out value="${oficialias.size()}"/> de <c:out value="${oficialias.size()}"/> registros
            </div>
        </div>

        <!-- MODAL NUEVA OFICIALÍA + CREACIÓN DE ADMINISTRADOR -->
        <div class="ofi-modal-backdrop" id="modalNuevaOficialia">
            <div class="ofi-modal-dialog">
                <div class="d-flex justify-content-between align-items-center p-3 px-4 border-bottom bg-white">
                    <div>
                        <div class="sij-subtitulo-dorado text-uppercase fw-bold" style="letter-spacing: .08em; font-size: 0.72rem;">INFORMACIÓN DEL REGISTRO</div>
                        <h2 class="h5 fw-bold mb-0 text-dark">Nueva Oficialía y Administrador</h2>
                        <div class="text-muted small">Al crear la oficialía se registra y vincula su administrador (OFICIALIA_ADMIN).</div>
                    </div>
                    <button type="button" class="ofi-modal-close" data-close-modal aria-label="Cerrar">&times;</button>
                </div>

                <form action="<c:url value='/oficialia/oficialias'/>" method="post">
                    <n:csrf/>
                    <input type="hidden" name="action" value="crear">
                    <div class="p-4 bg-white">
                        <div class="ofi-modal-section-title mb-3">1. Datos de la Oficialía</div>
                        <div class="row g-3 mb-4">
                            <div class="col-12">
                                <label class="form-label fw-semibold" for="new-oficialia-nombre">
                                    Nombre de la Oficialía <span class="text-danger">*</span>
                                </label>
                                <input type="text" id="new-oficialia-nombre" name="nombre" maxlength="100" class="form-control" placeholder="Ej. Oficialía de Partes Civil" required>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-semibold" for="new-oficialia-juzgado">
                                    Juzgado <span class="text-danger">*</span>
                                </label>
                                <select id="new-oficialia-juzgado" name="claveJuzgado" class="form-select" required>
                                    <option value="" disabled selected>Selecciona un juzgado disponible</option>
                                    <c:forEach var="j" items="${juzgadosDisponibles}">
                                        <option value="<c:out value='${j.clave}'/>">
                                            #<c:out value="${j.numJuzgado}"/> · <c:out value="${j.nombre}"/> (<c:out value="${j.distrito}"/>)
                                        </option>
                                    </c:forEach>
                                </select>
                                <c:if test="${empty juzgadosDisponibles}">
                                    <div class="form-text text-danger">
                                        Todos los juzgados activos ya tienen una oficialía asignada. Crea primero un nuevo juzgado en la sección Juzgados.
                                    </div>
                                </c:if>
                            </div>
                        </div>

                        <div class="ofi-modal-section-title mb-3">2. Administrador de la Oficialía</div>
                        <div class="row g-3">
                            <div class="col-sm-4">
                                <label class="form-label fw-semibold" for="new-admin-nombre">
                                    Nombre(s) <span class="text-danger">*</span>
                                </label>
                                <input type="text" id="new-admin-nombre" name="adminNombre" maxlength="50" class="form-control" placeholder="Ej. Mariana" required>
                            </div>
                            <div class="col-sm-4">
                                <label class="form-label fw-semibold" for="new-admin-paterno">
                                    Apellido paterno <span class="text-danger">*</span>
                                </label>
                                <input type="text" id="new-admin-paterno" name="adminApellidoPaterno" maxlength="50" class="form-control" placeholder="Ej. López" required>
                            </div>
                            <div class="col-sm-4">
                                <label class="form-label fw-semibold" for="new-admin-materno">
                                    Apellido materno
                                </label>
                                <input type="text" id="new-admin-materno" name="adminApellidoMaterno" maxlength="50" class="form-control" placeholder="Ej. García">
                            </div>
                            <div class="col-sm-6">
                                <label class="form-label fw-semibold" for="new-admin-correo">
                                    Correo institucional <span class="text-danger">*</span>
                                </label>
                                <input type="email" id="new-admin-correo" name="adminCorreo" maxlength="150" class="form-control" placeholder="admin@pjmorelos.gob.mx" required>
                            </div>
                            <div class="col-sm-6">
                                <label class="form-label fw-semibold" for="new-admin-contrasena">
                                    Contraseña <span class="text-danger">*</span>
                                </label>
                                <div class="sij-campo-contrasena">
                                    <input type="password" id="new-admin-contrasena" name="adminContrasena" minlength="8" class="form-control" placeholder="Mínimo 8 caracteres" required>
                                    <button type="button" class="sij-ver-contrasena" data-ver-contrasena="new-admin-contrasena"
                                            aria-controls="new-admin-contrasena" aria-label="Mostrar contraseña" aria-pressed="false">
                                        <span data-icono-mostrar><n:icono nombre="ojo" tamano="18"/></span>
                                        <span data-icono-ocultar hidden><n:icono nombre="ojo-tachado" tamano="18"/></span>
                                    </button>
                                </div>
                                <div class="form-text">Al menos 8 caracteres, mayúscula, minúscula y número.</div>
                            </div>
                        </div>
                    </div>

                    <div class="d-flex justify-content-end gap-2 p-3 px-4 border-top bg-white">
                        <button type="button" class="btn btn-sij-secundario" data-close-modal>Cancelar</button>
                        <button type="submit" class="btn btn-primary">Guardar oficialía y administrador</button>
                    </div>
                </form>
            </div>
        </div>

        <!-- MODAL EDITAR OFICIALÍA -->
        <div class="ofi-modal-backdrop" id="modalEditarOficialia">
            <div class="ofi-modal-dialog">
                <div class="d-flex justify-content-between align-items-center p-3 px-4 border-bottom bg-white">
                    <div>
                        <div class="sij-subtitulo-dorado text-uppercase fw-bold" style="letter-spacing: .08em; font-size: 0.72rem;">INFORMACIÓN DEL REGISTRO</div>
                        <h2 class="h5 fw-bold mb-0 text-dark">Editar Oficialía</h2>
                        <div class="text-muted small">Completa los campos obligatorios para guardar.</div>
                    </div>
                    <button type="button" class="ofi-modal-close" data-close-modal aria-label="Cerrar">&times;</button>
                </div>

                <form action="<c:url value='/oficialia/oficialias'/>" method="post">
                    <n:csrf/>
                    <input type="hidden" name="action" value="editar">
                    <input type="hidden" id="edit-oficialia-clave-hidden" name="clave">

                    <div class="p-4 bg-white">
                        <div class="row g-3">
                            <div class="col-sm-4">
                                <label class="form-label fw-semibold">Clave</label>
                                <input type="text" id="edit-oficialia-clave-display" class="form-control" readonly>
                            </div>
                            <div class="col-sm-8">
                                <label class="form-label fw-semibold" for="edit-oficialia-nombre">
                                    Nombre de la Oficialía <span class="text-danger">*</span>
                                </label>
                                <input type="text" id="edit-oficialia-nombre" name="nombre" maxlength="100" class="form-control" required>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-semibold" for="edit-oficialia-juzgado">
                                    Juzgado <span class="text-danger">*</span>
                                </label>
                                <select id="edit-oficialia-juzgado" name="claveJuzgado" class="form-select" required>
                                    <option value="" disabled>Selecciona un juzgado</option>
                                    <c:forEach var="j" items="${juzgados}">
                                        <option value="<c:out value='${j.clave}'/>">
                                            <c:out value="${j.nombre}"/> (<c:out value="${j.distrito}"/>)
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                        </div>
                    </div>

                    <div class="d-flex justify-content-end gap-2 p-3 px-4 border-top bg-white">
                        <button type="button" class="btn btn-sij-secundario" data-close-modal>Cancelar</button>
                        <button type="submit" class="btn btn-primary">Guardar cambios</button>
                    </div>
                </form>
            </div>
        </div>

        <!-- MODAL CREAR / ASIGNAR ADMINISTRADOR DE OFICIALÍA -->
        <div class="ofi-modal-backdrop" id="modalAsignarAdmin">
            <div class="ofi-modal-dialog">
                <div class="d-flex justify-content-between align-items-center p-3 px-4 border-bottom bg-white">
                    <div>
                        <div class="sij-subtitulo-dorado text-uppercase fw-bold" style="letter-spacing: .08em; font-size: 0.72rem;">ADMINISTRACIÓN DE OFICIALÍA</div>
                        <h2 class="h5 fw-bold mb-0 text-dark">Crear y asignar administrador</h2>
                        <div id="assign-oficialia-nombre" class="text-dark fw-semibold small mt-1"></div>
                        <div id="assign-admin-actual" class="text-muted small"></div>
                    </div>
                    <button type="button" class="ofi-modal-close" data-close-modal aria-label="Cerrar">&times;</button>
                </div>

                <form action="<c:url value='/oficialia/oficialias'/>" method="post">
                    <n:csrf/>
                    <input type="hidden" name="action" value="asignarAdmin">
                    <input type="hidden" id="assign-oficialia-clave" name="clave">

                    <div class="p-4 bg-white">
                        <div class="row g-3">
                            <div class="col-sm-4">
                                <label class="form-label fw-semibold" for="assign-admin-nombre">
                                    Nombre(s) <span class="text-danger">*</span>
                                </label>
                                <input type="text" id="assign-admin-nombre" name="adminNombre" maxlength="50" class="form-control" required>
                            </div>
                            <div class="col-sm-4">
                                <label class="form-label fw-semibold" for="assign-admin-paterno">
                                    Apellido paterno <span class="text-danger">*</span>
                                </label>
                                <input type="text" id="assign-admin-paterno" name="adminApellidoPaterno" maxlength="50" class="form-control" required>
                            </div>
                            <div class="col-sm-4">
                                <label class="form-label fw-semibold" for="assign-admin-materno">
                                    Apellido materno
                                </label>
                                <input type="text" id="assign-admin-materno" name="adminApellidoMaterno" maxlength="50" class="form-control">
                            </div>
                            <div class="col-sm-6">
                                <label class="form-label fw-semibold" for="assign-admin-correo">
                                    Correo institucional <span class="text-danger">*</span>
                                </label>
                                <input type="email" id="assign-admin-correo" name="adminCorreo" maxlength="150" class="form-control" required>
                            </div>
                            <div class="col-sm-6">
                                <label class="form-label fw-semibold" for="assign-admin-contrasena">
                                    Contraseña <span class="text-danger">*</span>
                                </label>
                                <div class="sij-campo-contrasena">
                                    <input type="password" id="assign-admin-contrasena" name="adminContrasena" minlength="8" class="form-control" placeholder="Mínimo 8 caracteres" required>
                                    <button type="button" class="sij-ver-contrasena" data-ver-contrasena="assign-admin-contrasena"
                                            aria-controls="assign-admin-contrasena" aria-label="Mostrar contraseña" aria-pressed="false">
                                        <span data-icono-mostrar><n:icono nombre="ojo" tamano="18"/></span>
                                        <span data-icono-ocultar hidden><n:icono nombre="ojo-tachado" tamano="18"/></span>
                                    </button>
                                </div>
                                <div class="form-text">Al menos 8 caracteres, mayúscula, minúscula y número.</div>
                            </div>
                        </div>
                    </div>

                    <div class="d-flex justify-content-end gap-2 p-3 px-4 border-top bg-white">
                        <button type="button" class="btn btn-sij-secundario" data-close-modal>Cancelar</button>
                        <button type="submit" class="btn btn-primary">Guardar y asignar administrador</button>
                    </div>
                </form>
            </div>
        </div>
    </jsp:body>
</t:layout>
