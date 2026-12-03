<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%--
  Menú lateral del módulo de Peritajes (EQUIPO 3). Lo incluye layout.tag cuando la pantalla usa modulo="peritajes".
  - clave: la misma que la pantalla pone en <t:layout seccion="...">, para marcarla activa.
  - Sin url = pantalla pendiente (aparece desactivada).
  - Cada opción se muestra solo a sus roles (peritajes.md, sección 3). Se calcula con usuarioSesion (núcleo), que
    existe en todas las pantallas: así el menú es el mismo también en las del núcleo (Cambiar contraseña).
    Son las mismas reglas de UsuarioPeritajes (isAtiendeCasos, isConsulta).
    Ocultar la opción NO es el permiso: cada servlet vuelve a revisar el rol.
  - "Cambiar contraseña" y "Cerrar sesión" son del núcleo (están en el layout).
--%>
<c:set var="perAtiendeCasos" value="${usuarioSesion.rol eq 'PERITAJES_PERITO'}"/>
<c:set var="perConsulta" value="${usuarioSesion.rol eq 'PERITAJES_ADMIN' or usuarioSesion.administradorGeneral}"/>
<c:if test="${not empty usuarioSesion}">
    <n:menu-item clave="inicio" url="/peritajes" texto="Inicio" icono="inicio"/>

    <%-- Perito --%>
    <c:if test="${perAtiendeCasos}">
        <n:menu-item clave="mis-casos" url="/peritajes/mis-casos" texto="Mis peritajes" icono="documento"/>
    </c:if>

    <%-- Administrador y administrador general (este solo consulta) --%>
    <c:if test="${perConsulta}">
        <n:menu-item clave="casos" url="/peritajes/casos" texto="Solicitudes y peritajes" icono="carpeta"/>
        <n:menu-item clave="peritos" url="/peritajes/peritos" texto="Catálogo de peritos" icono="personas"/>
        <n:menu-item clave="bitacora" url="/peritajes/bitacora" texto="Bitácora de auditoría" icono="bitacora"/>
        <n:menu-item clave="panel" url="/peritajes/panel" texto="Panel de carga de trabajo" icono="grafica"/>
    </c:if>
</c:if>
