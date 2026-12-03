<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%--
  Opciones de Copias Certificadas dentro del menú de Oficialía de Partes (jsp/oficialia/menu.jsp las incluye).
  Copias es una sección de Oficialía: sus pantallas usan <t:layout modulo="oficialia" seccion="copias-...">.
  - clave: la misma que la pantalla pone en seccion="...", para marcarla activa (empiezan con "copias").
  - El administrador general solo consulta: no ve "Nueva solicitud" (se revisa con usuarioSesion, que existe siempre).
  - El bloque "Modo de prueba" solo se muestra cuando NO hay usuarioSesion real (modoPruebaActivo).
--%>
<n:menu-item clave="copias" url="/copias" texto="Inicio de Copias" icono="inicio"/>
<c:if test="${not usuarioSesion.administradorGeneral}">
    <n:menu-item clave="copias-nueva" url="/copias/solicitudes/nueva" texto="Nueva solicitud" icono="mas"/>
</c:if>
<n:menu-item clave="copias-solicitudes" url="/copias/solicitudes" texto="Registro de solicitudes" icono="buscar"/>
<n:menu-item clave="copias-validacion" url="/copias/validacion" texto="Validación de privadas" icono="documento"/>
<n:menu-item clave="copias-entregas" url="/copias/entregas" texto="Entregas" icono="carpeta"/>

<%-- TEMPORAL: "Modo de prueba" solo visible cuando NO hay sesión real del núcleo (usuarioSesion) --%>
<c:if test="${modoPruebaActivo}">
    <div class="cop-modo-prueba">
        <div class="sij-etiqueta-menu">Modo de prueba</div>
        <c:if test="${not empty usuarioCopias}">
            <div class="cop-modo-actual">
                <c:out value="${usuarioCopias.nombre}"/> · <c:out value="${usuarioCopias.rolTexto}"/>
            </div>
        </c:if>
        <form method="post" action="<c:url value='/copias/modo-prueba'/>">
            <n:csrf/>
            <label for="copiasUsuarioPrueba" class="visually-hidden">Entrar como</label>
            <select id="copiasUsuarioPrueba" name="usuarioId" class="form-select form-select-sm cop-modo-select" data-autoenvio>
                <c:forEach var="u" items="${usuariosDePrueba}">
                    <option value="<c:out value='${u.id}'/>"${u.id eq usuarioCopias.id ? ' selected' : ''}>
                        <c:out value="${u.nombre}"/> — <c:out value="${u.rolTexto}"/>
                    </option>
                </c:forEach>
            </select>
            <noscript><button type="submit" class="btn btn-sm cop-modo-opcion mt-1">Cambiar</button></noscript>
        </form>
    </div>
</c:if>
