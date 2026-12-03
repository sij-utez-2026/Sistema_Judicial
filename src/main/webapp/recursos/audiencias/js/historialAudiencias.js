document.addEventListener("DOMContentLoaded", function () {

    const tabla = document.getElementById("tablaHistorialAudiencias");

    if (!tabla) {
        return;
    }

    const buscador = document.getElementById("buscador");
    const filtroEstado = document.getElementById("filtroEstado");
    const filtroMateria = document.getElementById("filtroMateria");
    const filtroFechaDesde = document.getElementById("filtroFechaDesde");
    const filtroFechaHasta = document.getElementById("filtroFechaHasta");
    const btnLimpiarFiltros = document.getElementById("btnLimpiarFiltros");

    const filaSinResultados = document.getElementById("filaSinResultados");
    const totalRegistros = document.getElementById("totalRegistros");
    const paginacion = document.getElementById("paginacion");
    const errorFiltros = document.getElementById("errorFiltros");

    const modalDetalles = document.getElementById("modalDetalles");
    const cargandoDetalles = document.getElementById("cargandoDetalles");
    const errorDetalles = document.getElementById("errorDetalles");

    const contenidoDetallesHistorial =
        document.getElementById("contenidoDetallesHistorial");

    const detalleParticipantes =
        document.getElementById("detalleParticipantes");

    const detalleActa = document.getElementById("detalleActa");

    const filas = Array.from(
        tabla.querySelectorAll(".aud-fila-historial")
    );

    const registrosPorPagina = 10;

    let paginaActual = 1;
    let filasFiltradas = [...filas];
    let consultaDetalles = null;

    function normalizarTexto(texto) {

        return String(texto || "")
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .toLowerCase()
            .trim();
    }

    function obtenerNombreEstado(estado) {

        const estados = {
            CELEBRADA: "Celebrada",
            SUSPENDIDA_POR_INASISTENCIA: "Suspendida por inasistencia",
            REPROGRAMADA: "Reprogramada",
            CONCLUIDA: "Concluido",
            ACTIVA: "Activo",
            PROGRAMADA: "Programada",
            EN_PROCESO: "En proceso"
        };

        return estados[estado] || estado || "No registrado";
    }

    function obtenerNombreRol(rol) {

        const roles = {
            DEMANDANTE: "Demandante",
            DEMANDADO: "Demandado",
            REP_LEGAL: "Representante legal",
            PERITO: "Perito",
            TESTIGO: "Testigo",
            OTRO: "Otro participante"
        };

        return roles[rol] || rol || "No registrado";
    }

    function formatearFecha(fecha) {

        if (!fecha) {
            return "No registrada";
        }

        const partes = fecha.split("T");
        const fechaPartes = partes[0].split("-");

        if (fechaPartes.length !== 3) {
            return fecha;
        }

        const fechaFormateada =
            fechaPartes[2] + "/" +
            fechaPartes[1] + "/" +
            fechaPartes[0];

        if (partes.length > 1) {

            return fechaFormateada +
                " " + partes[1].substring(0, 5);
        }

        return fechaFormateada;
    }

    function mostrarErrorFiltros(mensaje) {

        errorFiltros.textContent = mensaje;
        errorFiltros.classList.remove("d-none");
    }

    function limpiarErrorFiltros() {

        errorFiltros.textContent = "";
        errorFiltros.classList.add("d-none");
    }

    function aplicarFiltros() {

        limpiarErrorFiltros();

        const texto = normalizarTexto(buscador.value);
        const estado = filtroEstado.value;
        const materia = filtroMateria.value;
        const fechaDesde = filtroFechaDesde.value;
        const fechaHasta = filtroFechaHasta.value;

        if (fechaDesde && fechaHasta && fechaDesde > fechaHasta) {

            mostrarErrorFiltros(
                "La fecha inicial no puede ser mayor que la fecha final."
            );

            return;
        }

        filasFiltradas = filas.filter(function (fila) {

            const datos = fila.dataset;

            const contenido = normalizarTexto([
                datos.expediente,
                datos.folio,
                datos.demandante,
                datos.demandado,
                datos.abogado,
                datos.materia,
                datos.mesa
            ].join(" "));

            const coincideBusqueda =
                !texto || contenido.includes(texto);

            let coincideEstado = true;

            if (estado === "CONCLUIDA") {

                coincideEstado =
                    datos.estadoExpediente === "CONCLUIDA";

            } else if (estado) {

                coincideEstado =
                    datos.estado === estado;
            }

            const coincideMateria =
                !materia || datos.materia === materia;

            const fechaAudiencia =
                (datos.fechaHora || "").substring(0, 10);

            const coincideFechaDesde =
                !fechaDesde ||
                (fechaAudiencia && fechaAudiencia >= fechaDesde);

            const coincideFechaHasta =
                !fechaHasta ||
                (fechaAudiencia && fechaAudiencia <= fechaHasta);

            return coincideBusqueda &&
                coincideEstado &&
                coincideMateria &&
                coincideFechaDesde &&
                coincideFechaHasta;
        });

        paginaActual = 1;

        mostrarPagina();
    }

    function mostrarPagina() {

        const totalPaginas = Math.max(
            1,
            Math.ceil(filasFiltradas.length / registrosPorPagina)
        );

        paginaActual = Math.min(paginaActual, totalPaginas);

        filas.forEach(function (fila) {

            fila.classList.add("d-none");
        });

        const inicio =
            (paginaActual - 1) * registrosPorPagina;

        const fin =
            inicio + registrosPorPagina;

        filasFiltradas
            .slice(inicio, fin)
            .forEach(function (fila) {

                fila.classList.remove("d-none");
            });

        filaSinResultados.classList.toggle(
            "d-none",
            filasFiltradas.length > 0
        );

        totalRegistros.textContent =
            "Total de registros: " + filasFiltradas.length;

        generarPaginacion();
    }

    function crearBotonPagina(
        texto,
        pagina,
        deshabilitado,
        activo
    ) {

        const elemento = document.createElement("li");

        elemento.classList.add("page-item");

        if (deshabilitado) {

            elemento.classList.add("disabled");
        }

        if (activo) {

            elemento.classList.add("active");
        }

        const boton = document.createElement("button");

        boton.type = "button";
        boton.classList.add("page-link");
        boton.textContent = texto;
        boton.disabled = deshabilitado;

        if (activo) {
            boton.setAttribute("aria-current", "page");
        }

        boton.addEventListener("click", function () {

            if (!deshabilitado) {

                paginaActual = pagina;
                mostrarPagina();
            }
        });

        elemento.appendChild(boton);
        paginacion.appendChild(elemento);
    }

    function generarPaginacion() {

        paginacion.replaceChildren();

        const totalPaginas = Math.ceil(
            filasFiltradas.length / registrosPorPagina
        );

        if (totalPaginas <= 1) {
            return;
        }

        crearBotonPagina(
            "Anterior",
            paginaActual - 1,
            paginaActual === 1,
            false
        );

        const inicio = Math.max(1, paginaActual - 2);
        const fin = Math.min(totalPaginas, paginaActual + 2);

        if (inicio > 1) {

            crearBotonPagina("1", 1, false, false);

            if (inicio > 2) {
                crearBotonPagina("...", 1, true, false);
            }
        }

        for (let i = inicio; i <= fin; i++) {

            crearBotonPagina(
                String(i),
                i,
                false,
                i === paginaActual
            );
        }

        if (fin < totalPaginas) {

            if (fin < totalPaginas - 1) {

                crearBotonPagina(
                    "...",
                    totalPaginas,
                    true,
                    false
                );
            }

            crearBotonPagina(
                String(totalPaginas),
                totalPaginas,
                false,
                false
            );
        }

        crearBotonPagina(
            "Siguiente",
            paginaActual + 1,
            paginaActual === totalPaginas,
            false
        );
    }

    function limpiarFiltros() {

        buscador.value = "";
        filtroEstado.value = "";
        filtroMateria.value = "";
        filtroFechaDesde.value = "";
        filtroFechaHasta.value = "";

        aplicarFiltros();
    }

    function colocarTexto(id, valor) {

        const elemento = document.getElementById(id);

        if (elemento) {

            elemento.textContent =
                valor || "No registrado";
        }
    }

    function mostrarInformacionGeneral(fila) {

        const datos = fila.dataset;

        colocarTexto("detalleExpediente", datos.expediente);
        colocarTexto("detalleFolio", datos.folio);
        colocarTexto("detalleMateria", datos.materia);
        colocarTexto("detalleMesa", datos.mesa);
        colocarTexto("detalleDistrito", datos.distrito);
        colocarTexto("detalleJuzgado", datos.juzgado);
        colocarTexto("detalleAbogado", datos.abogado);
        colocarTexto("detalleDemandante", datos.demandante);
        colocarTexto("detalleDemandado", datos.demandado);
        colocarTexto("detalleDescripcion", datos.descripcion);

        colocarTexto(
            "detalleFechaRecepcion",
            formatearFecha(datos.fechaRecepcion)
        );

        colocarTexto(
            "detalleFechaHora",
            formatearFecha(datos.fechaHora)
        );

        colocarTexto(
            "detalleFechaInicioReal",
            formatearFecha(datos.fechaInicioReal)
        );

        colocarTexto(
            "detalleFechaFinReal",
            formatearFecha(datos.fechaFinReal)
        );

        colocarTexto(
            "detalleEstado",
            obtenerNombreEstado(datos.estado)
        );

        colocarTexto(
            "detalleEstadoExpediente",
            obtenerNombreEstado(datos.estadoExpediente)
        );

        colocarTexto(
            "detalleMotivo",
            datos.motivo
        );

        document.getElementById("contenedorMotivo")
            .classList.toggle(
            "d-none",
            !datos.motivo || !datos.motivo.trim()
        );
    }

    function crearCelda(texto) {

        const celda = document.createElement("td");

        celda.textContent = texto || "No registrado";

        return celda;
    }

    function mostrarParticipantes(participantes) {

        detalleParticipantes.replaceChildren();

        if (!participantes || participantes.length === 0) {

            const fila = document.createElement("tr");
            const celda = document.createElement("td");

            celda.colSpan = 4;
            celda.className = "text-center text-muted py-3";

            celda.textContent =
                "No existen participantes registrados.";

            fila.appendChild(celda);
            detalleParticipantes.appendChild(fila);

            return;
        }

        participantes.forEach(function (participante) {

            const fila = document.createElement("tr");

            const nombreCompleto = [
                participante.nombre,
                participante.apellidoPaterno,
                participante.apellidoMaterno
            ].filter(Boolean).join(" ");

            fila.appendChild(
                crearCelda(nombreCompleto)
            );

            fila.appendChild(
                crearCelda(
                    obtenerNombreRol(participante.rolParticipante)
                )
            );

            const celdaAsistencia = document.createElement("td");
            const estado = document.createElement("span");

            estado.classList.add("badge");

            if (participante.asistencia === true) {

                estado.classList.add("bg-success");
                estado.textContent = "Presente";

            } else if (participante.asistencia === false) {

                estado.classList.add("bg-danger");
                estado.textContent = "Ausente";

            } else {

                estado.classList.add("bg-secondary");
                estado.textContent = "Sin registrar";
            }

            celdaAsistencia.appendChild(estado);

            fila.appendChild(celdaAsistencia);

            fila.appendChild(
                crearCelda(
                    participante.motivoAusencia || "—"
                )
            );

            detalleParticipantes.appendChild(fila);
        });
    }

    function agregarDeclaracion(titulo, contenido) {

        if (!contenido || !contenido.trim()) {
            return;
        }

        const encabezado = document.createElement("h6");

        encabezado.className = "fw-semibold mt-3";
        encabezado.textContent = titulo;

        const parrafo = document.createElement("p");

        parrafo.textContent = contenido;
        parrafo.style.whiteSpace = "pre-wrap";

        detalleActa.appendChild(encabezado);
        detalleActa.appendChild(parrafo);
    }

    function convertirHtmlATexto(html) {

        const documento = new DOMParser()
            .parseFromString(html, "text/html");

        const bloques = new Set([
            "P", "DIV", "UL", "OL", "LI"
        ]);

        const ignorados = new Set([
            "SCRIPT", "STYLE", "IFRAME", "OBJECT",
            "EMBED", "TEMPLATE", "NOSCRIPT"
        ]);

        let texto = "";

        function recorrer(nodo) {

            if (nodo.nodeType === Node.TEXT_NODE) {

                texto += nodo.textContent;
                return;
            }

            if (nodo.nodeType !== Node.ELEMENT_NODE) {
                return;
            }

            const etiqueta = nodo.tagName;

            if (ignorados.has(etiqueta)) {
                return;
            }

            if (etiqueta === "BR") {

                texto += "\n";
                return;
            }

            if (bloques.has(etiqueta) &&
                texto &&
                !texto.endsWith("\n")) {

                texto += "\n";
            }

            if (etiqueta === "LI") {
                texto += "- ";
            }

            nodo.childNodes.forEach(recorrer);

            if (bloques.has(etiqueta) &&
                !texto.endsWith("\n")) {

                texto += "\n";
            }
        }

        documento.body.childNodes.forEach(recorrer);

        return texto.trim();
    }

    function mostrarActa(datos) {

        detalleActa.replaceChildren();

        const marcaHtml = "<!--ACTA_HTML_V1-->";

        const acta = datos.actaAudiencia || "";

        if (acta.startsWith(marcaHtml)) {

            const contenido = convertirHtmlATexto(
                acta.substring(marcaHtml.length)
            );

            if (contenido) {

                const parrafo = document.createElement("p");

                parrafo.textContent = contenido;
                parrafo.style.whiteSpace = "pre-wrap";

                detalleActa.appendChild(parrafo);
            }

        } else {

            agregarDeclaracion(
                "Declaración del demandante",
                datos.declaracionDemandante
            );

            agregarDeclaracion(
                "Declaración del demandado",
                datos.declaracionDemandado
            );

            agregarDeclaracion(
                "Declaraciones de representantes legales",
                datos.declaracionRepresentantes
            );

            agregarDeclaracion(
                "Acta de audiencia",
                acta
            );
        }

        if (!detalleActa.hasChildNodes()) {

            const mensaje = document.createElement("p");

            mensaje.className = "text-muted mb-0";

            mensaje.textContent =
                "No existe contenido registrado en el acta.";

            detalleActa.appendChild(mensaje);
        }
    }

    async function consultarDetalles(idAudiencia) {

        if (consultaDetalles) {

            consultaDetalles.abort();
        }

        const controlador = new AbortController();

        consultaDetalles = controlador;

        cargandoDetalles.classList.remove("d-none");
        errorDetalles.classList.add("d-none");
        contenidoDetallesHistorial.classList.add("d-none");

        detalleParticipantes.replaceChildren();
        detalleActa.replaceChildren();

        try {

            const url = new URL(window.location.href);

            url.search = "";
            url.hash = "";

            url.searchParams.set("accion", "detalles");
            url.searchParams.set("idAudiencia", idAudiencia);

            const respuesta = await fetch(url.toString(), {

                method: "GET",
                credentials: "same-origin",
                redirect: "error",
                cache: "no-store",

                headers: {
                    "Accept": "application/json"
                },

                signal: controlador.signal
            });

            if (!respuesta.ok) {

                throw new Error(
                    "No fue posible consultar los detalles."
                );
            }

            const tipoContenido =
                respuesta.headers.get("Content-Type") || "";

            if (!tipoContenido.includes("application/json")) {

                throw new Error(
                    "La respuesta del servidor no es válida."
                );
            }

            const datos = await respuesta.json();

            if (datos.exito !== true) {

                throw new Error(
                    datos.mensaje ||
                    "No fue posible recuperar la audiencia."
                );
            }

            if (consultaDetalles !== controlador) {
                return;
            }

            mostrarParticipantes(datos.participantes);
            mostrarActa(datos);

            contenidoDetallesHistorial
                .classList.remove("d-none");

        } catch (error) {

            if (error.name === "AbortError" ||
                consultaDetalles !== controlador) {

                return;
            }

            errorDetalles.textContent =
                "No fue posible cargar los participantes y el acta.";

            errorDetalles.classList.remove("d-none");

        } finally {

            if (consultaDetalles === controlador) {

                cargandoDetalles.classList.add("d-none");

                consultaDetalles = null;
            }
        }
    }

    tabla.addEventListener("click", function (evento) {

        const boton = evento.target.closest(".btnVerDetalles");

        if (!boton) {
            return;
        }

        const fila = boton.closest(".aud-fila-historial");

        if (!fila) {
            return;
        }

        mostrarInformacionGeneral(fila);

        consultarDetalles(fila.dataset.idAudiencia);
    });

    modalDetalles.addEventListener("hidden.bs.modal", function () {

        if (consultaDetalles) {

            consultaDetalles.abort();
            consultaDetalles = null;
        }

        cargandoDetalles.classList.add("d-none");
        errorDetalles.classList.add("d-none");

        contenidoDetallesHistorial
            .classList.add("d-none");

        detalleParticipantes.replaceChildren();
        detalleActa.replaceChildren();
    });

    buscador.addEventListener("input", aplicarFiltros);

    filtroEstado.addEventListener("change", aplicarFiltros);

    filtroMateria.addEventListener("change", aplicarFiltros);

    filtroFechaDesde.addEventListener("change", aplicarFiltros);

    filtroFechaHasta.addEventListener("change", aplicarFiltros);

    btnLimpiarFiltros.addEventListener("click", limpiarFiltros);

    mostrarPagina();
});