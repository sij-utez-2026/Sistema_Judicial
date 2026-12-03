<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%-- Usuarios del sistema, todos los módulos (UsuariosListarServlet). Solo el administrador general. INTEGRADORES.
     Registra y edita solo administradores; a los demás usuarios solo los consulta (ARQUITECTURA 7.3). --%>
<t:layout titulo="Usuarios del sistema" seccion="usuarios">
    <n:migas>Usuarios del sistema</n:migas>
    <n:regresar url="/" texto="Regresar a los módulos"/>

    <n:encabezado titulo="Usuarios del sistema"
                  descripcion="Registre y edite administradores. Al resto de los usuarios los administra su módulo: aquí solo se consultan.">
        <a class="btn btn-primary" href="<c:url value='/admin/usuarios/nuevo'/>">+ Registrar administrador</a>
    </n:encabezado>

    <%-- Contraseña temporal del usuario recién registrado. Solo llega una vez (FlashMessage). --%>
    <c:if test="${not empty contrasenaTemporal}">
        <div class="sij-aviso sij-aviso-advertencia p-3 my-3" role="status">
            <div class="fw-semibold">Contraseña temporal de <c:out value="${correoNuevo}"/></div>
            <div class="fs-5 font-monospace my-1"><c:out value="${contrasenaTemporal}"/></div>
            <div class="sij-texto-chico">
                Entréguesela al usuario: solo se muestra esta vez. Podrá cambiarla en "Cambiar contraseña"
                o con "¿Olvidó su contraseña?".
            </div>
        </div>
    </c:if>

    <%-- Filtros: texto, tipo de usuario y estado. Las listas se aplican al cambiar. --%>
    <form method="get" action="<c:url value='/admin/usuarios'/>" class="row g-2 my-3">
        <div class="col-lg-5 col-md-6">
            <div class="input-group">
                <button type="submit" class="btn btn-sij-secundario" aria-label="Buscar"><n:icono nombre="buscar" tamano="14"/></button>
                <input type="search" class="form-control" name="q" value="<c:out value='${q}'/>"
                       placeholder="Buscar por nombre o correo" aria-label="Buscar">
            </div>
        </div>
        <div class="col-lg-4 col-md-6">
            <select class="form-select" name="rol" aria-label="Tipo de usuario" data-autoenvio>
                <option value="">Tipo de usuario: Todos</option>
                <c:forEach var="grupo" items="${rolesAgrupados}">
                    <optgroup label="<c:out value='${grupo.key}'/>">
                        <c:forEach var="r" items="${grupo.value}">
                            <option value="<c:out value='${r.nombre}'/>"${r.nombre eq rol ? ' selected' : ''}><c:out value="${r.texto}"/></option>
                        </c:forEach>
                    </optgroup>
                </c:forEach>
            </select>
        </div>
        <div class="col-lg-3 col-md-6">
            <select class="form-select" name="estado" aria-label="Estado" data-autoenvio>
                <option value="">Estado: Todos</option>
                <option value="activo"${estado eq 'activo' ? ' selected' : ''}>Activo</option>
                <option value="inactivo"${estado eq 'inactivo' ? ' selected' : ''}>Dado de baja</option>
            </select>
        </div>
    </form>

    <n:tarjeta>
        <c:choose>
            <c:when test="${empty pagina.content}">
                <p class="sij-descripcion mb-0">
                    <c:choose>
                        <c:when test="${hayFiltros}">No se encontraron usuarios con esos filtros.</c:when>
                        <c:otherwise>Todavía no hay usuarios registrados.</c:otherwise>
                    </c:choose>
                </p>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table sij-tabla align-middle mb-0">
                        <thead>
                        <tr>
                            <th>Usuario</th>
                            <th>Tipo de usuario</th>
                            <th>Estado</th>
                            <th class="text-end">Acciones</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="u" items="${pagina.content}">
                            <tr>
                                <td>
                                    <div class="fw-semibold"><c:out value="${u.nombreCompleto}"/></div>
                                    <div class="sij-texto-chico"><c:out value="${u.correo}"/></div>
                                </td>
                                <td>
                                    <div><c:out value="${u.rolTexto}"/></div>
                                    <div class="sij-texto-chico"><c:out value="${u.moduloTexto}"/></div>
                                </td>
                                <td><n:estado valor="${u.activo ? 'Activo' : 'Dado de baja'}" color="${u.activo ? 'verde' : 'gris'}"/></td>
                                <td class="text-end">
                                    <c:url var="urlEditar" value="/admin/usuarios/editar">
                                        <c:param name="tabla" value="${u.tabla}"/>
                                        <c:param name="id" value="${u.id}"/>
                                    </c:url>
                                    <%-- Administradores: editar. Los demás: solo ver (los administra su módulo) --%>
                                    <a class="btn btn-sm btn-sij-secundario" href="${urlEditar}" title="${u.administrador ? 'Editar' : 'Ver'}"
                                       aria-label="${u.administrador ? 'Editar' : 'Ver'} a <c:out value='${u.nombreCompleto}'/>"><n:icono nombre="${u.administrador ? 'editar' : 'ojo'}" tamano="14"/></a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
                <n:paginacion pagina="${pagina}" url="/admin/usuarios"/>
            </c:otherwise>
        </c:choose>
    </n:tarjeta>
</t:layout>
