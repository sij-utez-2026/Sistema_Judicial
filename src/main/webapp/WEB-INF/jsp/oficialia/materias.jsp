<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout titulo="Materias" modulo="oficialia" seccion="materias">
    <jsp:attribute name="estilos">
        <link rel="stylesheet" href="<c:url value='/recursos/oficialia/css/oficialia.css?v=5'/>">
    </jsp:attribute>
    <jsp:attribute name="scripts">
        <script src="<c:url value='/recursos/oficialia/js/main.js?v=5'/>"></script>
    </jsp:attribute>
    <jsp:body>
        <div class="d-flex justify-content-between align-items-end mb-4 flex-wrap gap-2">
            <div>
                <div class="ofi-eyebrow mb-1">CATÁLOGO INSTITUCIONAL</div>
                <h1 class="sij-titulo mt-0 mb-1" style="font-size: 2rem; font-weight: 600;">Materias</h1>
                <p class="sij-descripcion mb-0" style="font-size: 0.95rem;">Gestiona el catálogo independiente de materias judiciales.</p>
            </div>
            <div>
                <button type="button" class="btn btn-primary" data-open-modal="modalNuevaMateria">
                    + Nueva materia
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
                        <input type="text" class="form-control search-input" style="padding-left: 2.5rem;" placeholder="Buscar materia..." autofocus>
                    </div>
                </div>
                <div>
                    <span class="sij-texto-chico table-records-badge"><c:out value="${materias.size()}"/> registros</span>
                </div>
            </div>

            <div class="table-responsive">
                <table class="table sij-tabla align-middle mb-0">
                    <thead>
                    <tr>
                        <th style="width: 140px;">CLAVE</th>
                        <th style="width: 220px;">NOMBRE</th>
                        <th>DESCRIPCIÓN</th>
                        <th style="width: 170px;">ESTADO</th>
                        <th style="width: 110px;" class="text-center">ACCIONES</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty materias}">
                            <tr>
                                <td colspan="5" class="text-center py-4 text-muted">
                                    No se encontraron materias registradas.
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="m" items="${materias}">
                                <tr data-fila>
                                    <td>
                                        <span class="ofi-badge-code"><c:out value="${m.clave}"/></span>
                                    </td>
                                    <td class="fw-semibold"><c:out value="${m.nombre}"/></td>
                                    <td class="sij-texto-suave"><c:out value="${empty m.descripcion ? '—' : m.descripcion}"/></td>
                                    <td>
                                        <form action="<c:url value='/oficialia/materias'/>" method="post" class="ofi-switch-form">
                                            <n:csrf/>
                                            <input type="hidden" name="action" value="toggle">
                                            <input type="hidden" name="clave" value="<c:out value='${m.clave}'/>">
                                            <label class="ofi-switch" title="Cambiar estado">
                                                <input type="checkbox"${m.activo ? ' checked' : ''} onchange="this.form.submit()">
                                                <span class="ofi-slider"></span>
                                                <span class="ofi-switch-text"><c:out value="${m.estadoTexto}"/></span>
                                            </label>
                                        </form>
                                    </td>
                                    <td class="text-center">
                                        <div class="d-inline-flex gap-2">
                                            <button type="button" class="ofi-btn-action" title="Editar materia"
                                                    data-editar-materia
                                                    data-clave="<c:out value='${m.clave}'/>"
                                                    data-nombre="<c:out value='${m.nombre}'/>"
                                                    data-descripcion="<c:out value='${m.descripcion}'/>">
                                                <n:icono nombre="editar" tamano="15"/>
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
                Mostrando <c:out value="${materias.size()}"/> de <c:out value="${materias.size()}"/> registros
            </div>
        </div>

        <!-- MODAL NUEVA MATERIA -->
        <div class="ofi-modal-backdrop" id="modalNuevaMateria">
            <div class="ofi-modal-dialog">
                <div class="d-flex justify-content-between align-items-center p-3 px-4 border-bottom bg-white">
                    <div>
                        <div class="sij-subtitulo-dorado text-uppercase fw-bold" style="letter-spacing: .08em; font-size: 0.72rem;">INFORMACIÓN DEL REGISTRO</div>
                        <h2 class="h5 fw-bold mb-0 text-dark">Nueva materia</h2>
                        <div class="text-muted small">Completa los campos obligatorios para guardar.</div>
                    </div>
                    <button type="button" class="ofi-modal-close" data-close-modal aria-label="Cerrar">&times;</button>
                </div>

                <form action="<c:url value='/oficialia/materias'/>" method="post">
                    <n:csrf/>
                    <input type="hidden" name="action" value="crear">
                    <div class="p-4 bg-white">
                        <div class="row g-3">
                            <div class="col-12">
                                <label class="form-label fw-semibold" for="new-materia-nombre">
                                    Nombre de la materia <span class="text-danger">*</span>
                                </label>
                                <input type="text" id="new-materia-nombre" name="nombre" maxlength="100" class="form-control" placeholder="Ej. Laboral" required>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-semibold" for="new-materia-desc">
                                    Descripción <span class="text-danger">*</span>
                                </label>
                                <textarea id="new-materia-desc" name="descripcion" maxlength="255" class="form-control" rows="3" placeholder="Descripción breve de la materia" required></textarea>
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

        <!-- MODAL EDITAR MATERIA -->
        <div class="ofi-modal-backdrop" id="modalEditarMateria">
            <div class="ofi-modal-dialog">
                <div class="d-flex justify-content-between align-items-center p-3 px-4 border-bottom bg-white">
                    <div>
                        <div class="sij-subtitulo-dorado text-uppercase fw-bold" style="letter-spacing: .08em; font-size: 0.72rem;">INFORMACIÓN DEL REGISTRO</div>
                        <h2 class="h5 fw-bold mb-0 text-dark">Editar materia</h2>
                        <div class="text-muted small">Completa los campos obligatorios para guardar.</div>
                    </div>
                    <button type="button" class="ofi-modal-close" data-close-modal aria-label="Cerrar">&times;</button>
                </div>

                <form action="<c:url value='/oficialia/materias'/>" method="post">
                    <n:csrf/>
                    <input type="hidden" name="action" value="editar">
                    <input type="hidden" id="edit-materia-clave-hidden" name="clave">

                    <div class="p-4 bg-white">
                        <div class="row g-3">
                            <div class="col-sm-5">
                                <label class="form-label fw-semibold">Clave</label>
                                <input type="text" id="edit-materia-clave-display" class="form-control" readonly>
                            </div>
                            <div class="col-sm-7">
                                <label class="form-label fw-semibold" for="edit-materia-nombre">
                                    Nombre de la materia <span class="text-danger">*</span>
                                </label>
                                <input type="text" id="edit-materia-nombre" name="nombre" maxlength="100" class="form-control" required>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-semibold" for="edit-materia-desc">
                                    Descripción <span class="text-danger">*</span>
                                </label>
                                <textarea id="edit-materia-desc" name="descripcion" maxlength="255" class="form-control" rows="3" required></textarea>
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
    </jsp:body>
</t:layout>
