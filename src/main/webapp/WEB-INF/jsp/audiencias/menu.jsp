<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>

<c:choose>

    <c:when test="${usuarioSesion.rol eq 'AUDIENCIAS_ADMIN'}">

        <n:menu-item
                clave="inicio"
                url="/audiencias"
                texto="Inicio"
                icono="inicio"/>

        <n:menu-item
                clave="mesas"
                url="/audiencias/mesas"
                texto="Mesas"
                icono="lista"/>

        <n:menu-item
                clave="abogados"
                url="/audiencias/abogados"
                texto="Abogados"
                icono="persona"/>

        <n:menu-item
                clave="recibidas"
                url="/audiencias/recibidas"
                texto="Audiencias recibidas"
                icono="documento"/>

        <n:menu-item
                clave="bitacora"
                url="/audiencias/bitacora"
                texto="Bitácora"
                icono="lista"/>

        <n:menu-item
                clave="perfil"
                url="/audiencias/perfil"
                texto="Mi perfil"
                icono="persona"/>

    </c:when>

    <c:when test="${usuarioSesion.rol eq 'AUDIENCIAS_ABOGADO'}">

        <n:menu-item
                clave="inicio"
                url="/audiencias"
                texto="Inicio"
                icono="inicio"/>

        <n:menu-item
                clave="mis-audiencias"
                url="/audiencias/mis-audiencias"
                texto="Mis audiencias"
                icono="documento"/>

        <n:menu-item
                clave="historial"
                url="/audiencias/historial"
                texto="Historial"
                icono="lista"/>

        <n:menu-item
                clave="perfil"
                url="/audiencias/perfil"
                texto="Mi perfil"
                icono="persona"/>

    </c:when>

</c:choose>