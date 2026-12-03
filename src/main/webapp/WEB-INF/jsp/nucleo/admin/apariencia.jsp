<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="n" tagdir="/WEB-INF/tags/nucleo" %>
<%--
  Apariencia del sistema (AparienciaServlet). Solo el administrador general. INTEGRADORES.
  Color primario (menú lateral, botones principales, enlaces), color secundario (detalles dorados) e imágenes
  del menú lateral, del inicio de sesión y de la pestaña del navegador (favicon). Se aplica a todo el sistema y a todos los usuarios.
  La vista previa cambia al mover los colores o elegir una imagen (recursos/nucleo/js/apariencia.js);
  no se guarda nada hasta "Guardar cambios".
--%>
<t:layout titulo="Apariencia del sistema" seccion="apariencia">
    <jsp:attribute name="scripts">
        <script src="<c:url value='/recursos/nucleo/js/apariencia.js?v=3'/>"></script>
    </jsp:attribute>
    <jsp:body>
        <n:migas>Apariencia del sistema</n:migas>
        <n:regresar url="/" texto="Regresar a los módulos"/>

        <n:encabezado titulo="Apariencia del sistema"
                      descripcion="Colores e imágenes de todo el sistema. Los cambios se ven para todos los usuarios al guardar."/>

        <form method="post" enctype="multipart/form-data" action="<c:url value='/admin/apariencia'/>" novalidate
              class="mt-3" data-apariencia>
            <n:csrf/>
            <div class="row g-3">
                <%-- Colores --%>
                <div class="col-lg-6">
                    <n:tarjeta titulo="Colores">
                        <div class="row g-3">
                            <div class="col-sm-6">
                                <label for="colorPrimario" class="form-label">Color primario</label>
                                <div class="d-flex align-items-center gap-2">
                                    <input id="colorPrimario" name="colorPrimario" type="color" class="form-control form-control-color"
                                           value="<c:out value='${colorPrimario}'/>" data-color="primario">
                                    <code data-valor="primario"><c:out value="${colorPrimario}"/></code>
                                </div>
                                <div class="form-text">Menú lateral, botones principales y enlaces.</div>
                            </div>
                            <div class="col-sm-6">
                                <label for="colorSecundario" class="form-label">Color secundario</label>
                                <div class="d-flex align-items-center gap-2">
                                    <input id="colorSecundario" name="colorSecundario" type="color" class="form-control form-control-color"
                                           value="<c:out value='${colorSecundario}'/>" data-color="secundario">
                                    <code data-valor="secundario"><c:out value="${colorSecundario}"/></code>
                                </div>
                                <div class="form-text">Detalles: línea del menú, opción activa y bordes al pasar el mouse.</div>
                            </div>
                        </div>
                        <p class="sij-texto-chico mt-3 mb-0">
                            Si elige un color primario claro, el texto del menú y de los botones cambia solo a oscuro para que se lea.
                            Originales: primario <code><c:out value="${primarioPorOmision}"/></code> y secundario <code><c:out value="${secundarioPorOmision}"/></code>.
                        </p>
                    </n:tarjeta>
                </div>

                <%-- Vista previa del menú lateral --%>
                <div class="col-lg-6">
                    <n:tarjeta titulo="Vista previa">
                        <div data-vista-previa>
                            <div class="sij-vista-previa-menu">
                                <img src="<c:url value='${apariencia.urlImagenMenu}'/>" alt="" class="sij-vista-previa-emblema" data-vista-imagen="menu">
                                <div class="sij-vista-previa-linea"></div>
                                <div class="fw-semibold">Sistema Judicial Integral</div>
                                <div class="sij-vista-previa-opcion">Opción activa del menú</div>
                            </div>
                            <div class="d-flex flex-wrap align-items-center gap-3 mt-3">
                                <button type="button" class="btn btn-primary btn-sm" tabindex="-1">Botón principal</button>
                                <a href="#" class="sij-vista-previa-enlace" tabindex="-1" onclick="return false">Enlace</a>
                            </div>
                        </div>
                    </n:tarjeta>
                </div>

                <%-- Imágenes --%>
                <div class="col-lg-4">
                    <n:tarjeta titulo="Imagen del menú lateral">
                        <div class="sij-imagen-actual mb-3">
                            <img src="<c:url value='${apariencia.urlImagenMenu}'/>" alt="Imagen actual del menú lateral" data-vista-imagen="menu">
                        </div>
                        <n:archivo nombre="imagenMenu" etiqueta="Nueva imagen" tipos="${tiposAceptados}" maxMb="2"/>
                        <c:if test="${apariencia.imagenMenuPropia}">
                            <div class="form-check mt-2">
                                <input class="form-check-input" type="checkbox" id="quitarMenu" name="quitarMenu" value="true">
                                <label class="form-check-label" for="quitarMenu">Volver a la imagen de por omisión</label>
                            </div>
                        </c:if>
                    </n:tarjeta>
                </div>
                <div class="col-lg-4">
                    <n:tarjeta titulo="Imagen del inicio de sesión">
                        <div class="sij-imagen-actual sij-imagen-actual-login mb-3">
                            <img src="<c:url value='${apariencia.urlImagenLogin}'/>" alt="Imagen actual del inicio de sesión" data-vista-imagen="login">
                        </div>
                        <n:archivo nombre="imagenLogin" etiqueta="Nueva imagen" tipos="${tiposAceptados}" maxMb="2"/>
                        <c:if test="${apariencia.imagenLoginPropia}">
                            <div class="form-check mt-2">
                                <input class="form-check-input" type="checkbox" id="quitarLogin" name="quitarLogin" value="true">
                                <label class="form-check-label" for="quitarLogin">Volver a la imagen de por omisión</label>
                            </div>
                        </c:if>
                    </n:tarjeta>
                </div>
                <div class="col-lg-4">
                    <n:tarjeta titulo="Ícono de la pestaña (favicon)">
                        <%-- Vista previa: una pestaña del navegador con el ícono a su tamaño real y el ícono en grande --%>
                        <div class="sij-imagen-actual sij-imagen-actual-favicon mb-3">
                            <div class="sij-pestana-previa" aria-hidden="true">
                                <img src="<c:url value='${apariencia.urlImagenFavicon}'/>" alt="" data-vista-imagen="favicon">
                                <span>Sistema Judicial Integral</span>
                            </div>
                            <img src="<c:url value='${apariencia.urlImagenFavicon}'/>" alt="Ícono actual de la pestaña"
                                 class="sij-favicon-grande" data-vista-imagen="favicon">
                        </div>
                        <n:archivo nombre="imagenFavicon" etiqueta="Nuevo ícono" tipos="${tiposAceptados}" maxMb="2"/>
                        <div class="form-text">Se ve en la pestaña de todas las páginas. Use una imagen cuadrada y sencilla: se muestra muy pequeña.</div>
                        <c:if test="${apariencia.imagenFaviconPropia}">
                            <div class="form-check mt-2">
                                <input class="form-check-input" type="checkbox" id="quitarFavicon" name="quitarFavicon" value="true">
                                <label class="form-check-label" for="quitarFavicon">Volver al ícono de por omisión (el emblema)</label>
                            </div>
                        </c:if>
                    </n:tarjeta>
                </div>
            </div>

            <p class="sij-texto-chico">
                Imágenes PNG, JPG, WEBP o SVG de máximo 2 MB. Se recomienda fondo transparente (PNG o SVG): se muestran
                tal cual, sin marco. Se guardan en el servidor en <code><c:out value="${carpetaApariencia}"/></code>.
            </p>

            <div class="d-flex flex-wrap justify-content-between gap-2 mb-4">
                <button type="submit" name="restaurar" value="true" class="btn btn-outline-danger"
                        formnovalidate data-restaurar>Restaurar colores e imágenes originales</button>
                <button type="submit" class="btn btn-primary">Guardar cambios</button>
            </div>
        </form>
    </jsp:body>
</t:layout>
