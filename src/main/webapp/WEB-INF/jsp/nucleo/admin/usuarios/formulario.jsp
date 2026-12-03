<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%--
  Registrar o editar un usuario de cualquier módulo (UsuarioNuevoServlet / UsuarioEditarServlet). INTEGRADORES.
  edicion = true: el correo no se cambia y el tipo de usuario solo puede ser del mismo módulo (rolesAgrupados ya
  viene filtrado). La baja y la reactivación van abajo, con confirmación (UsuarioEstadoServlet).
--%>
<c:set var="titulo" value="${edicion ? 'Editar usuario' : 'Registrar usuario'}"/>
<t:layout titulo="${titulo}" seccion="usuarios">
    <n:migas><a href="<c:url value='/admin/usuarios'/>">Usuarios del sistema</a> / <c:out value="${titulo}"/></n:migas>
    <n:regresar url="/admin/usuarios" texto="Regresar a usuarios"/>

    <n:encabezado titulo="${titulo}"
                  descripcion="${edicion ? usuarioActualEditado.correo : 'Datos base de la cuenta. Lo propio de cada módulo se completa en ese módulo.'}">
        <c:if test="${edicion}">
            <n:estado valor="${usuarioActualEditado.activo ? 'Activo' : 'Dado de baja'}" color="${usuarioActualEditado.activo ? 'verde' : 'gris'}"/>
        </c:if>
    </n:encabezado>

    <div class="row g-3 mt-1">
        <div class="col-lg-8">
            <form method="post" novalidate
                  action="<c:url value='${edicion ? "/admin/usuarios/editar" : "/admin/usuarios/nuevo"}'/>">
                <n:csrf/>
                <c:if test="${edicion}">
                    <input type="hidden" name="tabla" value="<c:out value='${usuarioActualEditado.tabla}'/>">
                    <input type="hidden" name="id" value="<c:out value='${usuarioActualEditado.id}'/>">
                </c:if>
                <n:tarjeta>
                    <div class="row g-3">
                        <div class="col-md-4">
                            <label for="nombre" class="form-label">Nombre(s) *</label>
                            <input id="nombre" name="nombre" type="text" maxlength="50" required
                                   class="form-control${not empty errores.nombre ? ' is-invalid' : ''}"
                                   value="<c:out value='${usuarioForm.nombre}'/>">
                            <n:error campo="nombre"/>
                        </div>
                        <div class="col-md-4">
                            <label for="apellidoPaterno" class="form-label">Apellido paterno *</label>
                            <input id="apellidoPaterno" name="apellidoPaterno" type="text" maxlength="50" required
                                   class="form-control${not empty errores.apellidoPaterno ? ' is-invalid' : ''}"
                                   value="<c:out value='${usuarioForm.apellidoPaterno}'/>">
                            <n:error campo="apellidoPaterno"/>
                        </div>
                        <div class="col-md-4">
                            <label for="apellidoMaterno" class="form-label">Apellido materno</label>
                            <input id="apellidoMaterno" name="apellidoMaterno" type="text" maxlength="50"
                                   class="form-control${not empty errores.apellidoMaterno ? ' is-invalid' : ''}"
                                   value="<c:out value='${usuarioForm.apellidoMaterno}'/>">
                            <n:error campo="apellidoMaterno"/>
                        </div>

                        <div class="col-md-6">
                            <label for="correo" class="form-label">Correo *</label>
                            <c:choose>
                                <c:when test="${edicion}">
                                    <input id="correo" type="email" class="form-control" readonly
                                           value="<c:out value='${usuarioActualEditado.correo}'/>">
                                    <div class="form-text">Con este correo inicia sesión: no se cambia.</div>
                                </c:when>
                                <c:otherwise>
                                    <input id="correo" name="correo" type="email" maxlength="150" required
                                           class="form-control${not empty errores.correo ? ' is-invalid' : ''}"
                                           value="<c:out value='${usuarioForm.correo}'/>">
                                    <n:error campo="correo"/>
                                    <div class="form-text">Con este correo iniciará sesión. No se podrá cambiar después.</div>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <div class="col-md-6">
                            <label for="rol" class="form-label">Tipo de usuario *</label>
                            <select id="rol" name="rol" required class="form-select${not empty errores.rol ? ' is-invalid' : ''}">
                                <option value="">Seleccione…</option>
                                <c:forEach var="grupo" items="${rolesAgrupados}">
                                    <optgroup label="<c:out value='${grupo.key}'/>">
                                        <c:forEach var="r" items="${grupo.value}">
                                            <option value="<c:out value='${r.nombre}'/>"${r.nombre eq usuarioForm.rol ? ' selected' : ''}><c:out value="${r.texto}"/></option>
                                        </c:forEach>
                                    </optgroup>
                                </c:forEach>
                            </select>
                            <n:error campo="rol"/>
                            <div class="form-text">
                                <c:choose>
                                    <c:when test="${edicion}">Solo tipos del mismo módulo. Para otro módulo, registre una cuenta nueva.</c:when>
                                    <c:otherwise>Copias Certificadas es parte de Oficialía de Partes: la usan sus administradores y su personal.</c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <c:if test="${not edicion}">
                            <div class="col-12 sij-texto-chico">
                                La contraseña temporal la genera el sistema al guardar y se muestra una sola vez.
                            </div>
                        </c:if>
                    </div>
                    <div class="d-flex justify-content-end gap-2 mt-4">
                        <a class="btn btn-sij-secundario" href="<c:url value='/admin/usuarios'/>">Cancelar</a>
                        <button type="submit" class="btn btn-primary">${edicion ? 'Guardar cambios' : 'Registrar usuario'}</button>
                    </div>
                </n:tarjeta>
            </form>
        </div>

        <%-- Baja y reactivación (no se borra: el usuario puede tener datos ligados en su módulo) --%>
        <c:if test="${edicion}">
            <div class="col-lg-4">
                <n:tarjeta titulo="Estado de la cuenta">
                    <c:choose>
                        <c:when test="${usuarioActualEditado.activo}">
                            <p class="sij-descripcion">Al darlo de baja ya no podrá iniciar sesión. Sus datos se conservan.</p>
                            <n:confirmar accion="/admin/usuarios/estado" boton="Dar de baja" clase="btn btn-outline-danger"
                                         texto="¿Dar de baja a ${usuarioActualEditado.nombreCompleto}? Ya no podrá iniciar sesión.">
                                <input type="hidden" name="tabla" value="<c:out value='${usuarioActualEditado.tabla}'/>">
                                <input type="hidden" name="id" value="<c:out value='${usuarioActualEditado.id}'/>">
                                <input type="hidden" name="activo" value="false">
                            </n:confirmar>
                        </c:when>
                        <c:otherwise>
                            <p class="sij-descripcion">La cuenta está dada de baja. Al reactivarla podrá volver a iniciar sesión.</p>
                            <n:confirmar accion="/admin/usuarios/estado" boton="Reactivar" clase="btn btn-primary"
                                         texto="¿Reactivar a ${usuarioActualEditado.nombreCompleto}?">
                                <input type="hidden" name="tabla" value="<c:out value='${usuarioActualEditado.tabla}'/>">
                                <input type="hidden" name="id" value="<c:out value='${usuarioActualEditado.id}'/>">
                                <input type="hidden" name="activo" value="true">
                            </n:confirmar>
                        </c:otherwise>
                    </c:choose>
                </n:tarjeta>
            </div>
        </c:if>
    </div>
</t:layout>
