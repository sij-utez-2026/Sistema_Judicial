<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:if test="${not empty _csrf}">
        <meta name="_csrf" content="<c:out value='${_csrf.token}'/>">
        <meta name="_csrf_header" content="<c:out value='${_csrf.headerName}'/>">
    </c:if>
    <title>Personal de Oficialía · Oficialía de Partes</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<c:url value='/recursos/nucleo/css/estilos.css?v=3'/>">
    <link rel="stylesheet" href="<c:url value='/recursos/oficialia/css/oficialia.css?v=3'/>">
</head>
<body class="sij-body">
<div class="sij-app">
    <jsp:include page="sidebarAdminOficialia.jsp">
        <jsp:param name="active" value="personal"/>
    </jsp:include>

    <div class="sij-contenido">
        <jsp:include page="topbarAdminOficialia.jsp"/>

        <main class="sij-main" id="contenido">
            <n:mensajes/>

            <div class="d-flex justify-content-between align-items-end mb-4 flex-wrap gap-2">
                <div>
                    <div class="ofi-eyebrow mb-1">GESTIÓN DE PERSONAL</div>
                    <h1 class="sij-titulo mt-0 mb-1" style="font-size: 2rem; font-weight: 600;">Personal de Oficialía</h1>
                    <p class="sij-descripcion mb-0" style="font-size: 0.95rem;">
                        Registra y administra únicamente a los usuarios operativos de tu Oficialía de Partes<c:if test="${not empty oficialiaActual}"> (<c:out value="${oficialiaActual.nombre}"/>)</c:if>.
                    </p>
                </div>
                <c:if test="${not empty oficialiaActual}">
                    <div>
                        <button type="button" class="btn btn-primary" data-open-modal="modalRegistrarTrabajador">
                            + Registrar trabajador
                        </button>
                    </div>
                </c:if>
            </div>

            <!-- 3 Tarjetas KPI -->
            <div class="ofi-kpi-grid">
                <div class="ofi-kpi-card">
                    <div class="ofi-kpi-titulo">Total de trabajadores</div>
                    <div class="ofi-kpi-numero"><c:out value="${totalTrabajadores lt 10 ? '0' : ''}${totalTrabajadores}"/></div>
                    <div class="ofi-kpi-sub">Personal registrado</div>
                </div>
                <div class="ofi-kpi-card">
                    <div class="ofi-kpi-titulo">Activos</div>
                    <div class="ofi-kpi-numero ofi-kpi-numero-activo"><c:out value="${totalActivos lt 10 ? '0' : ''}${totalActivos}"/></div>
                    <div class="ofi-kpi-sub">Personal activo</div>
                </div>
                <div class="ofi-kpi-card">
                    <div class="ofi-kpi-titulo">Inactivos</div>
                    <div class="ofi-kpi-numero ofi-kpi-numero-inactivo"><c:out value="${totalInactivos lt 10 ? '0' : ''}${totalInactivos}"/></div>
                    <div class="ofi-kpi-sub">Personal inactivo</div>
                </div>
            </div>

            <!-- Tabla de trabajadores -->
            <div class="sij-tarjeta p-0 overflow-hidden shadow-sm">
                <div class="d-flex justify-content-between align-items-center p-3 px-4 border-bottom bg-white flex-wrap gap-2">
                    <div class="ofi-search-wrapper" style="max-width: 400px; width: 100%;">
                        <div class="position-relative">
                            <span style="position: absolute; left: 0.9rem; top: 50%; transform: translateY(-50%); color: var(--sij-texto-suave); pointer-events: none;">
                                <n:icono nombre="buscar" tamano="15"/>
                            </span>
                            <input type="text" class="form-control search-input" style="padding-left: 2.5rem;" placeholder="Buscar por nombre o correo electrónico" autofocus>
                        </div>
                    </div>
                    <div>
                        <span class="sij-texto-chico table-records-badge"><c:out value="${trabajadores.size()}"/> registros</span>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="table sij-tabla align-middle mb-0">
                        <thead>
                        <tr>
                            <th style="width: 90px;">#</th>
                            <th>NOMBRE</th>
                            <th>CORREO ELECTRÓNICO</th>
                            <th style="width: 160px;">ESTADO</th>
                            <th style="width: 110px;" class="text-center">ACCIONES</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:choose>
                            <c:when test="${empty trabajadores}">
                                <tr>
                                    <td colspan="5" class="text-center py-4 text-muted">
                                        No hay trabajadores registrados en esta oficialía.
                                    </td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="t" items="${trabajadores}" varStatus="st">
                                    <tr data-fila>
                                        <td>
                                            <span class="ofi-badge-code">
                                                <c:out value="${st.count lt 10 ? '0' : ''}${st.count}"/>
                                            </span>
                                        </td>
                                        <td class="fw-semibold"><c:out value="${t.nombreCompleto}"/></td>
                                        <td class="sij-texto-suave"><c:out value="${t.correo}"/></td>
                                        <td>
                                            <form action="<c:url value='/oficialia/personal'/>" method="post" class="ofi-switch-form">
                                                <n:csrf/>
                                                <input type="hidden" name="action" value="toggle">
                                                <input type="hidden" name="idUsuario" value="<c:out value='${t.id}'/>">
                                                <label class="ofi-switch" title="Cambiar estado">
                                                    <input type="checkbox"${t.activo ? ' checked' : ''} onchange="this.form.submit()">
                                                    <span class="ofi-slider"></span>
                                                    <span class="ofi-switch-text"><c:out value="${t.activo ? 'Activo' : 'Inactivo'}"/></span>
                                                </label>
                                            </form>
                                        </td>
                                        <td class="text-center">
                                            <button type="button" class="ofi-btn-action" title="Editar trabajador"
                                                    data-editar-trabajador
                                                    data-id="<c:out value='${t.id}'/>"
                                                    data-nombre="<c:out value='${t.nombre}'/>"
                                                    data-paterno="<c:out value='${t.apellidoPaterno}'/>"
                                                    data-materno="<c:out value='${t.apellidoMaterno}'/>"
                                                    data-correo="<c:out value='${t.correo}'/>">
                                                <n:icono nombre="editar" tamano="15"/>
                                            </button>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                        </tbody>
                    </table>
                </div>

                <div class="p-3 px-4 border-top bg-white sij-texto-chico table-footer text-muted">
                    Mostrando <c:out value="${trabajadores.size()}"/> de <c:out value="${trabajadores.size()}"/> registros
                </div>
            </div>
        </main>

        <footer class="sij-pie text-center">
            Poder Judicial del Estado de Morelos · Sistema Judicial Integral &copy; 2026
        </footer>
    </div>
</div>

<!-- MODAL REGISTRAR TRABAJADOR -->
<div class="ofi-modal-backdrop" id="modalRegistrarTrabajador">
    <div class="ofi-modal-dialog">
        <div class="d-flex justify-content-between align-items-center p-3 px-4 border-bottom bg-white">
            <div>
                <div class="sij-subtitulo-dorado text-uppercase fw-bold" style="letter-spacing: .08em; font-size: 0.72rem;">INFORMACIÓN DEL REGISTRO</div>
                <h2 class="h5 fw-bold mb-0 text-dark">Registrar trabajador</h2>
                <div class="text-muted small">El usuario quedará adscrito a tu oficialía con rol operativo.</div>
            </div>
            <button type="button" class="ofi-modal-close" data-close-modal aria-label="Cerrar">&times;</button>
        </div>

        <form action="<c:url value='/oficialia/personal'/>" method="post">
            <n:csrf/>
            <input type="hidden" name="action" value="crear">

            <div class="p-4 bg-white">
                <div class="row g-3">
                    <div class="col-sm-6">
                        <label class="form-label fw-semibold" for="new-trab-nombre">
                            Nombre <span class="text-danger">*</span>
                        </label>
                        <input type="text" id="new-trab-nombre" name="nombre" maxlength="50" class="form-control" placeholder="Ej. María" required>
                    </div>
                    <div class="col-sm-6">
                        <label class="form-label fw-semibold" for="new-trab-paterno">
                            Apellido Paterno <span class="text-danger">*</span>
                        </label>
                        <input type="text" id="new-trab-paterno" name="apellidoPaterno" maxlength="50" class="form-control" placeholder="Ej. Flores" required>
                    </div>
                    <div class="col-sm-6">
                        <label class="form-label fw-semibold" for="new-trab-materno">
                            Apellido Materno
                        </label>
                        <input type="text" id="new-trab-materno" name="apellidoMaterno" maxlength="50" class="form-control" placeholder="Ej. Sánchez">
                    </div>
                    <div class="col-sm-6">
                        <label class="form-label fw-semibold" for="new-trab-correo">
                            Correo electrónico <span class="text-danger">*</span>
                        </label>
                        <input type="email" id="new-trab-correo" name="correo" maxlength="150" class="form-control" placeholder="Ej. persona@pjmorelos.gob.mx" required>
                    </div>
                    <div class="col-sm-6">
                        <label class="form-label fw-semibold" for="new-trab-contrasena">
                            Contraseña temporal <span class="text-danger">*</span>
                        </label>
                        <div class="sij-campo-contrasena">
                            <input type="password" id="new-trab-contrasena" name="contrasena" minlength="8" class="form-control" placeholder="Mínimo 8 caracteres" required>
                            <button type="button" class="sij-ver-contrasena" data-ver-contrasena="new-trab-contrasena"
                                    aria-controls="new-trab-contrasena" aria-label="Mostrar contraseña" aria-pressed="false">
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
                <button type="submit" class="btn btn-primary">Guardar registro</button>
            </div>
        </form>
    </div>
</div>

<!-- MODAL EDITAR TRABAJADOR -->
<div class="ofi-modal-backdrop" id="modalEditarTrabajador">
    <div class="ofi-modal-dialog">
        <div class="d-flex justify-content-between align-items-center p-3 px-4 border-bottom bg-white">
            <div>
                <div class="sij-subtitulo-dorado text-uppercase fw-bold" style="letter-spacing: .08em; font-size: 0.72rem;">INFORMACIÓN DEL REGISTRO</div>
                <h2 class="h5 fw-bold mb-0 text-dark">Editar trabajador</h2>
                <div class="text-muted small">Actualiza los datos del trabajador seleccionado.</div>
            </div>
            <button type="button" class="ofi-modal-close" data-close-modal aria-label="Cerrar">&times;</button>
        </div>

        <form action="<c:url value='/oficialia/personal'/>" method="post">
            <n:csrf/>
            <input type="hidden" name="action" value="editar">
            <input type="hidden" id="edit-trabajador-id" name="idUsuario">

            <div class="p-4 bg-white">
                <div class="row g-3">
                    <div class="col-sm-6">
                        <label class="form-label fw-semibold" for="edit-trabajador-nombre">
                            Nombre <span class="text-danger">*</span>
                        </label>
                        <input type="text" id="edit-trabajador-nombre" name="nombre" maxlength="50" class="form-control" required>
                    </div>
                    <div class="col-sm-6">
                        <label class="form-label fw-semibold" for="edit-trabajador-paterno">
                            Apellido Paterno <span class="text-danger">*</span>
                        </label>
                        <input type="text" id="edit-trabajador-paterno" name="apellidoPaterno" maxlength="50" class="form-control" required>
                    </div>
                    <div class="col-sm-6">
                        <label class="form-label fw-semibold" for="edit-trabajador-materno">
                            Apellido Materno
                        </label>
                        <input type="text" id="edit-trabajador-materno" name="apellidoMaterno" maxlength="50" class="form-control">
                    </div>
                    <div class="col-sm-6">
                        <label class="form-label fw-semibold" for="edit-trabajador-correo">
                            Correo electrónico <span class="text-danger">*</span>
                        </label>
                        <input type="email" id="edit-trabajador-correo" name="correo" maxlength="150" class="form-control" required>
                    </div>
                    <div class="col-sm-6">
                        <label class="form-label fw-semibold" for="edit-trabajador-contrasena">
                            Nueva contraseña (opcional)
                        </label>
                        <div class="sij-campo-contrasena">
                            <input type="password" id="edit-trabajador-contrasena" name="contrasena" minlength="8" class="form-control" placeholder="Dejar vacío para conservar">
                            <button type="button" class="sij-ver-contrasena" data-ver-contrasena="edit-trabajador-contrasena"
                                    aria-controls="edit-trabajador-contrasena" aria-label="Mostrar contraseña" aria-pressed="false">
                                <span data-icono-mostrar><n:icono nombre="ojo" tamano="18"/></span>
                                <span data-icono-ocultar hidden><n:icono nombre="ojo-tachado" tamano="18"/></span>
                            </button>
                        </div>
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

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="<c:url value='/recursos/nucleo/js/comun.js?v=3'/>"></script>
<script src="<c:url value='/recursos/oficialia/js/main.js?v=3'/>"></script>
</body>
</html>
