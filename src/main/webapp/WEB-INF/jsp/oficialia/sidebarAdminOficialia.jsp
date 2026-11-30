<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<c:set var="sec" value="${empty param.active ? 'personal' : param.active}"/>
<aside class="sij-sidebar offcanvas-lg offcanvas-start" tabindex="-1" id="sijMenu" aria-label="Menú de Administrador de Oficialía">
    <div class="offcanvas-body">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <a class="ofi-sidebar-logo mb-0" href="<c:url value='/oficialia/personal'/>">
                <div class="ofi-circle-logo">PJ</div>
                <div class="ofi-pj-text">
                    <div class="ofi-pj-title" style="font-size: 0.82rem;">Poder Judicial</div>
                    <div class="ofi-pj-sub" style="font-size: 0.62rem;">del Estado de Morelos</div>
                </div>
            </a>
            <button type="button" class="btn-close btn-close-white d-lg-none" data-bs-dismiss="offcanvas"
                    data-bs-target="#sijMenu" aria-label="Cerrar menú"></button>
        </div>

        <div class="sij-linea-dorada mt-0 mb-2"></div>

        <div class="sij-etiqueta-menu mt-2 mb-2">Mi Oficialía</div>
        <nav class="nav flex-column sij-menu" aria-label="Menú de Administrador de Oficialía">
            <a href="<c:url value='/oficialia/personal'/>" class="nav-link${sec eq 'personal' ? ' active' : ''}">
                <n:icono nombre="personas" tamano="16"/>
                <span>Personal de Oficialía</span>
            </a>
        </nav>

        <div class="sij-etiqueta-menu">Cuenta</div>
        <nav class="nav flex-column sij-menu" aria-label="Opciones de cuenta">
            <a href="<c:url value='/cuenta/password'/>" class="nav-link">
                <n:icono nombre="editar" tamano="16"/>
                <span>Cambiar contraseña</span>
            </a>
        </nav>

        <div class="sij-usuario">
            <div class="ofi-user-badge">
                <div class="d-flex align-items-center gap-2 overflow-hidden">
                    <div class="sij-avatar" style="width: 34px; height: 34px; font-size: 0.82rem;">
                        <c:out value="${empty usuarioActual ? 'AO' : usuarioActual.iniciales}"/>
                    </div>
                    <div class="overflow-hidden">
                        <div class="fw-semibold text-truncate text-white" style="font-size: 0.82rem;">
                            <c:out value="${empty usuarioActual ? 'Administrador de Oficialía' : usuarioActual.nombre}"/>
                        </div>
                        <div class="text-truncate sij-subtitulo-dorado" style="font-size: 0.7rem;">
                            <c:out value="${empty usuarioActual ? 'Administrador de Oficialía' : usuarioActual.rol}"/>
                        </div>
                    </div>
                </div>
            </div>

            <form method="post" action="<c:url value='/logout'/>">
                <n:csrf/>
                <button type="submit" class="btn sij-btn-salir w-100 d-flex align-items-center gap-2">
                    <n:icono nombre="salir" tamano="15"/>
                    <span>Cerrar sesión</span>
                </button>
            </form>
        </div>
    </div>
</aside>
