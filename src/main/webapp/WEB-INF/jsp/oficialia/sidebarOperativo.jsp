<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<c:set var="sec" value="${empty param.active ? 'inicio' : param.active}"/>
<aside class="sij-sidebar offcanvas-lg offcanvas-start" tabindex="-1" id="sijMenu" aria-label="Menú principal de Oficialía">
    <div class="offcanvas-body">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <a class="ofi-sidebar-logo mb-0" href="<c:url value='/oficialia'/>">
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

        <div class="sij-etiqueta-menu mt-2 mb-2">Oficialía de Partes</div>
        <nav class="nav flex-column sij-menu" aria-label="Menú de Oficialía de Partes">
            <a href="<c:url value='/oficialia'/>" class="nav-link${sec eq 'inicio' ? ' active' : ''}">
                <n:icono nombre="inicio" tamano="16"/>
                <span>Inicio</span>
            </a>
            <a href="<c:url value='/oficialia/demandas/nueva'/>" class="nav-link${sec eq 'registrar' ? ' active' : ''}">
                <n:icono nombre="documento" tamano="16"/>
                <span>Registrar demanda</span>
            </a>
            <a href="<c:url value='/oficialia/demandas'/>" class="nav-link${sec eq 'demandas' ? ' active' : ''}">
                <n:icono nombre="buscar" tamano="16"/>
                <span>Buscar demandas</span>
            </a>
            <a href="<c:url value='/oficialia/segunda-instancia'/>" class="nav-link${sec eq 'segunda' ? ' active' : ''}">
                <n:icono nombre="carpeta" tamano="16"/>
                <span>Segunda instancia</span>
            </a>
            <a href="<c:url value='/oficialia/perfil'/>" class="nav-link${sec eq 'perfil' ? ' active' : ''}">
                <n:icono nombre="persona" tamano="16"/>
                <span>Perfil</span>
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
                        <c:out value="${empty usuarioActual ? 'OP' : usuarioActual.iniciales}"/>
                    </div>
                    <div class="overflow-hidden">
                        <div class="fw-semibold text-truncate text-white" style="font-size: 0.82rem;">
                            <c:out value="${empty usuarioActual ? 'Personal de Oficialía' : usuarioActual.nombre}"/>
                        </div>
                        <div class="text-truncate sij-subtitulo-dorado" style="font-size: 0.7rem;">
                            <c:out value="${empty usuarioActual ? 'Oficialía de Partes' : usuarioActual.rol}"/>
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
