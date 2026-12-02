<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%-- Inicio del sistema (/): una tarjeta por módulo. Solo la ve el administrador general (los demás roles
     van directo a su módulo, ver InicioServlet). INTEGRADORES.
     Copias Certificadas es una opción de Oficialía de Partes: no tiene tarjeta propia, va dentro de la de Oficialía. --%>
<t:layout titulo="Inicio" seccion="inicio-sistema">
    <n:migas>Módulos del sistema</n:migas>
    <n:encabezado titulo="Sistema Judicial Integral"
                  descripcion="Elija el módulo en el que va a trabajar."/>

    <%-- modulosSistema: solo los módulos a los que puede entrar (FiltroNucleo) --%>
    <c:set var="copias" value="${null}"/>
    <c:forEach var="m" items="${modulosSistema}">
        <c:if test="${m.prefijo eq 'copias'}"><c:set var="copias" value="${m}"/></c:if>
    </c:forEach>

    <div class="row g-3 mt-1">
        <c:forEach var="m" items="${modulosSistema}">
            <c:if test="${m.prefijo ne 'copias'}">
                <div class="col-md-6 col-xl-4">
                    <%-- La tarjeta completa abre el módulo (stretched-link); la opción de Copias va encima con su propio enlace --%>
                    <div class="sij-tarjeta p-4 h-100 position-relative">
                        <div class="sij-texto-chico mb-1">
                            <c:out value="${m.sigla}"/> · Equipo <c:out value="${m.equipo}"/>
                        </div>
                        <h2 class="sij-tarjeta-titulo mb-1">
                            <a class="stretched-link text-reset text-decoration-none" href="<c:url value='/${m.prefijo}'/>"><c:out value="${m.nombre}"/></a>
                        </h2>
                        <p class="sij-descripcion mb-0"><c:out value="${m.descripcion}"/></p>
                        <c:if test="${m.prefijo eq 'oficialia' and not empty copias}">
                            <a class="btn btn-sm btn-sij-secundario mt-3 position-relative sij-subopcion" href="<c:url value='/${copias.prefijo}'/>">
                                <c:out value="${copias.nombre}"/> &rarr;
                            </a>
                        </c:if>
                    </div>
                </div>
            </c:if>
        </c:forEach>
    </div>
</t:layout>
