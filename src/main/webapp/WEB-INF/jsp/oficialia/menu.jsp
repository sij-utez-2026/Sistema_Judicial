<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%--
  Menú lateral de Oficialía de Partes. Lo incluye layout.tag en las pantallas con modulo="oficialia",
  también en las de Copias Certificadas, que es una sección de Oficialía.
  - Administrador general (SISTEMA_ADMIN): catálogos judiciales (los registra) y demandas (solo consulta).
  - Administrador de Oficialía (OFICIALIA_ADMIN): personal de su oficialía.
  - Personal (OFICIALIA_PERSONAL) y revisor (OFICIALIA_REVISOR): demandas y segunda instancia.
  - Copias Certificadas: OFICIALIA_PERSONAL (y el administrador general únicamente cuando consulta /copias).
--%>
<c:set var="rolOficialia" value="${usuarioSesion.rol}"/>
<c:choose>
    <c:when test="${usuarioSesion.administradorGeneral}">
        <n:menu-item clave="inicio" url="/oficialia" texto="Inicio" icono="inicio"/>
        <n:menu-item clave="distritos" url="/oficialia/distritos" texto="Distritos" icono="edificio"/>
        <n:menu-item clave="juzgados" url="/oficialia/juzgados" texto="Juzgados" icono="balanza"/>
        <n:menu-item clave="oficialias" url="/oficialia/oficialias" texto="Oficialías de Partes" icono="carpeta"/>
        <n:menu-item clave="materias" url="/oficialia/materias" texto="Materias" icono="documento"/>
        <n:menu-item clave="demandas" url="/oficialia/demandas" texto="Demandas y expedientes" icono="buscar"/>
    </c:when>
    <c:when test="${rolOficialia eq 'OFICIALIA_ADMIN'}">
        <n:menu-item clave="personal" url="/oficialia/personal" texto="Personal de Oficialía" icono="personas"/>
    </c:when>
    <c:otherwise>
        <n:menu-item clave="inicio" url="/oficialia" texto="Inicio" icono="inicio"/>
        <n:menu-item clave="registrar" url="/oficialia/demandas/nueva" texto="Registrar demanda" icono="documento"/>
        <n:menu-item clave="demandas" url="/oficialia/demandas" texto="Buscar demandas" icono="buscar"/>
        <n:menu-item clave="segunda" url="/oficialia/segunda-instancia" texto="Segunda instancia" icono="carpeta"/>
        <n:menu-item clave="perfil" url="/oficialia/perfil" texto="Perfil" icono="persona"/>
    </c:otherwise>
</c:choose>

<%-- Copias Certificadas: sección operativa de Oficialía (OFICIALIA_PERSONAL).
     Para SISTEMA_ADMIN solo se muestra cuando entra directamente al apartado de Copias. --%>
<c:if test="${rolOficialia eq 'OFICIALIA_PERSONAL' or (usuarioSesion.administradorGeneral and not empty seccionActual and seccionActual.startsWith('copias'))}">
    <div class="sij-etiqueta-menu">Copias certificadas</div>
    <jsp:include page="/WEB-INF/jsp/copias/menu.jsp"/>
</c:if>
