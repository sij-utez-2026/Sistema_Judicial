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
                <title>Perfil · Oficialía de Partes</title>
                <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
                <link rel="stylesheet" href="<c:url value='/recursos/nucleo/css/estilos.css?v=2'/>">
                <link rel="stylesheet" href="<c:url value='/recursos/oficialia/css/oficialia.css?v=2'/>">
            </head>

            <body class="sij-body">
                <div class="sij-app">
                    <jsp:include page="sidebarOperativo.jsp">
                        <jsp:param name="active" value="perfil" />
                    </jsp:include>

                    <div class="sij-contenido">
                        <jsp:include page="topbarOperativo.jsp" />

                        <main class="sij-main" id="contenido">
                            <n:mensajes />

                            <nav aria-label="Ruta de navegación" class="sij-migas">
                                <a href="<c:url value='/oficialia'/>">Inicio</a>
                                <span aria-hidden="true">›</span>
                                <span>Perfil</span>
                            </nav>

                            <div class="mb-4">
                                <h1 class="sij-titulo mt-0 mb-1">Perfil</h1>
                                <p class="sij-descripcion mb-0">Consulta tus datos institucionales y opciones de acceso.
                                </p>
                            </div>

                            <section class="sij-tarjeta">
                                <div class="d-flex align-items-center gap-3 pb-3 mb-4 border-bottom">
                                    <div class="ofi-avatar-lg">
                                        <c:out value="${empty usuarioActual ? 'OP' : usuarioActual.iniciales}" />
                                    </div>
                                    <div>
                                        <h2 class="h5 fw-bold mb-0">
                                            <c:out value="${perfilUsuario.nombreCompleto}" />
                                        </h2>
                                        <div class="sij-texto-chico">
                                            <c:out value="${usuarioActual.rol}" />
                                        </div>
                                    </div>
                                </div>

                                <div class="row g-3 mb-4">
                                    <div class="col-md-6">
                                        <div class="ofi-kv-label">Nombre completo</div>
                                        <input type="text" class="form-control bg-light" readonly
                                            value="<c:out value='${perfilUsuario.nombreCompleto}'/>">
                                    </div>
                                    <div class="col-md-6">
                                        <div class="ofi-kv-label">Correo electrónico institucional</div>
                                        <input type="text" class="form-control bg-light" readonly
                                            value="<c:out value='${perfilUsuario.correo}'/>">
                                    </div>
                                    <div class="col-md-6">
                                        <div class="ofi-kv-label">Oficialía de Partes</div>
                                        <input type="text" class="form-control bg-light" readonly
                                            value="<c:out value='${empty oficialiaAsignada ? " Sin asignación
                                            específica" : oficialiaAsignada.nombre}' />">
                                    </div>
                                    <div class="col-md-6">
                                        <div class="ofi-kv-label">Juzgado / Distrito</div>
                                        <input type="text" class="form-control bg-light" readonly
                                            value="<c:out value='${empty oficialiaAsignada ? " -" :
                                            oficialiaAsignada.juzgado}' />">
                                    </div>
                                </div>

                                <div class="d-flex justify-content-end flex-wrap gap-2">
                                    <a href="<c:url value='/cuenta/password'/>" class="btn btn-outline-secondary">
                                        Cambiar contraseña
                                    </a>
                                    <button type="button" class="btn btn-sij-primario"
                                        data-open-modal="modalEditarPerfil">
                                        Editar perfil
                                    </button>
                                </div>
                            </section>
                        </main>

                        <footer class="sij-pie text-center">
                            Poder Judicial del Estado de Morelos · Sistema Judicial Integral &copy; 2026
                        </footer>
                    </div>
                </div>

                <div id="modalEditarPerfil" class="ofi-modal-backdrop" role="dialog" aria-modal="true"
                    aria-labelledby="tituloEditarPerfil">
                    <div class="ofi-modal-dialog">
                        <div class="d-flex justify-content-between align-items-center p-3 border-bottom">
                            <h2 id="tituloEditarPerfil" class="h6 fw-bold mb-0">Editar perfil</h2>
                            <button type="button" class="ofi-modal-close" data-close-modal
                                aria-label="Cerrar">&times;</button>
                        </div>
                        <form method="post" action="<c:url value='/oficialia/perfil'/>" class="p-4">
                            <n:csrf />
                            <div class="mb-3">
                                <label for="perfil-nombre" class="form-label small fw-semibold">Nombre *</label>
                                <input id="perfil-nombre" type="text" name="nombre" class="form-control" maxlength="50"
                                    required value="<c:out value='${perfilUsuario.nombre}'/>">
                            </div>
                            <div class="mb-3">
                                <label for="perfil-paterno" class="form-label small fw-semibold">Apellido paterno
                                    *</label>
                                <input id="perfil-paterno" type="text" name="apellidoPaterno" class="form-control"
                                    maxlength="50" required value="<c:out value='${perfilUsuario.apellidoPaterno}'/>">
                            </div>
                            <div class="mb-3">
                                <label for="perfil-materno" class="form-label small fw-semibold">Apellido
                                    materno</label>
                                <input id="perfil-materno" type="text" name="apellidoMaterno" class="form-control"
                                    maxlength="50" value="<c:out value='${perfilUsuario.apellidoMaterno}'/>">
                            </div>
                            <div class="d-flex justify-content-end gap-2">
                                <button type="button" class="btn btn-outline-secondary"
                                    data-close-modal>Cancelar</button>
                                <button type="submit" class="btn btn-sij-primario">Guardar cambios</button>
                            </div>
                        </form>
                    </div>
                </div>

                <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
                <script src="<c:url value='/recursos/nucleo/js/comun.js?v=2'/>"></script>
                <script src="<c:url value='/recursos/oficialia/js/main.js?v=2'/>"></script>
            </body>

            </html>