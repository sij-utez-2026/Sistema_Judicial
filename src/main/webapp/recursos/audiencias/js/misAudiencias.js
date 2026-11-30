document.addEventListener("DOMContentLoaded", function () {

    const tabla = document.getElementById("tablaMisAudiencias");
    const buscador = document.getElementById("buscador");
    const filtroEstado = document.getElementById("filtroEstado");
    const btnLimpiarFiltros = document.getElementById("btnLimpiarFiltros");

    const filaSinResultados = document.getElementById("filaSinResultados");
    const totalRegistros = document.getElementById("totalRegistros");
    const paginacion = document.getElementById("paginacion");

    const modalProgramar = document.getElementById("modalProgramar");
    const formProgramar = document.getElementById("formProgramar");
    const numExpedienteProgramacion = document.getElementById("numExpedienteProgramacion");
    const fechaProgramacion = document.getElementById("fechaProgramacion");
    const horaProgramacion = document.getElementById("horaProgramacion");
    const btnGuardarProgramacion = document.getElementById("btnGuardarProgramacion");
    const mensajeErrorProgramacion = document.getElementById("mensajeErrorProgramacion");
    const errorProgramacionServidor = document.getElementById("errorProgramacionServidor");

    if (!tabla) {
        return;
    }

    const filas = Array.from(
        tabla.querySelectorAll(".aud-fila-audiencia")
    );

    const registrosPorPagina = 5;

    let paginaActual = 1;
    let filasFiltradas = [...filas];

    function normalizarTexto(texto) {

        return (texto || "")
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .trim();
    }

    function obtenerEstadoTexto(estado) {

        switch (estado) {

            case "PENDIENTE":
                return "Pendiente";

            case "PROGRAMADA":
                return "Programada";

            case "EN_PROCESO":
                return "En proceso";

            case "SUSPENDIDA_POR_INASISTENCIA":
                return "Suspendida por inasistencia";

            case "REPROGRAMADA":
                return "Reprogramada";

            case "CELEBRADA":
                return "Celebrada";

            default:
                return estado || "Sin información";
        }
    }

    function formatearFecha(fecha) {

        if (!fecha) {
            return "Sin información";
        }

        const partes = fecha.split("T");
        const fechaPartes = partes[0].split("-");

        if (fechaPartes.length !== 3) {
            return fecha;
        }

        const anio = fechaPartes[0];
        const mes = fechaPartes[1];
        const dia = fechaPartes[2];

        let resultado = dia + "/" + mes + "/" + anio;

        if (partes.length > 1) {

            resultado += " " + partes[1].substring(0, 5);
        }

        return resultado;
    }

    function aplicarFiltros() {

        const texto = normalizarTexto(buscador.value);
        const estado = filtroEstado.value;

        filasFiltradas = filas.filter(function (fila) {

            const contenido = normalizarTexto(
                [
                    fila.dataset.expediente,
                    fila.dataset.folio,
                    fila.dataset.materia,
                    fila.dataset.mesa,
                    fila.dataset.distrito,
                    fila.dataset.juzgado,
                    fila.dataset.demandante,
                    fila.dataset.demandado
                ].join(" ")
            );

            const coincideTexto =
                contenido.includes(texto);

            const coincideEstado =
                estado === "" ||
                fila.dataset.estado === estado;

            return coincideTexto && coincideEstado;
        });

        paginaActual = 1;

        mostrarPagina();
    }

    function mostrarPagina() {

        filas.forEach(function (fila) {

            fila.classList.add("d-none");
        });

        const total = filasFiltradas.length;

        const inicio =
            (paginaActual - 1) * registrosPorPagina;

        const fin =
            inicio + registrosPorPagina;

        const filasPagina =
            filasFiltradas.slice(inicio, fin);

        filasPagina.forEach(function (fila) {

            fila.classList.remove("d-none");
        });

        if (total === 0) {

            filaSinResultados.classList.remove("d-none");

            totalRegistros.textContent =
                "Mostrando 0 de 0 registros";

        } else {

            filaSinResultados.classList.add("d-none");

            totalRegistros.textContent =
                "Mostrando " +
                (inicio + 1) +
                " a " +
                Math.min(fin, total) +
                " de " +
                total +
                " registros";
        }

        generarPaginacion();
    }

    function generarPaginacion() {

        paginacion.innerHTML = "";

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

        for (let i = 1; i <= totalPaginas; i++) {

            crearBotonPagina(
                i,
                i,
                false,
                i === paginaActual
            );
        }

        crearBotonPagina(
            "Siguiente",
            paginaActual + 1,
            paginaActual === totalPaginas,
            false
        );
    }

    function crearBotonPagina(
        texto,
        pagina,
        deshabilitado,
        activo
    ) {

        const li = document.createElement("li");
        const boton = document.createElement("button");

        li.classList.add("page-item");

        boton.type = "button";
        boton.classList.add("page-link");
        boton.textContent = texto;

        if (deshabilitado) {

            li.classList.add("disabled");
            boton.disabled = true;
        }

        if (activo) {

            li.classList.add("active");
            boton.classList.add("aud-pagina-activa");
            boton.setAttribute("aria-current", "page");
        }

        boton.addEventListener("click", function () {

            if (!deshabilitado) {

                paginaActual = pagina;

                mostrarPagina();
            }
        });

        li.appendChild(boton);
        paginacion.appendChild(li);
    }

    function limpiarFiltros() {

        buscador.value = "";
        filtroEstado.value = "";

        aplicarFiltros();
    }

    function colocarDetalle(id, valor) {

        const elemento = document.getElementById(id);

        if (elemento) {

            elemento.textContent =
                valor && valor.trim()
                    ? valor
                    : "Sin información";
        }
    }

    function mostrarDetalles(fila) {

        colocarDetalle(
            "detalleExpediente",
            fila.dataset.expediente
        );

        colocarDetalle(
            "detalleFolio",
            fila.dataset.folio
        );

        colocarDetalle(
            "detalleMateria",
            fila.dataset.materia
        );

        colocarDetalle(
            "detalleMesa",
            fila.dataset.mesa
        );

        colocarDetalle(
            "detalleDistrito",
            fila.dataset.distrito
        );

        colocarDetalle(
            "detalleJuzgado",
            fila.dataset.juzgado
        );

        colocarDetalle(
            "detalleAbogado",
            fila.dataset.abogado
        );

        colocarDetalle(
            "detalleDemandante",
            fila.dataset.demandante
        );

        colocarDetalle(
            "detalleDemandado",
            fila.dataset.demandado
        );

        colocarDetalle(
            "detalleDescripcion",
            fila.dataset.descripcion
        );

        colocarDetalle(
            "detalleFechaRecepcion",
            formatearFecha(fila.dataset.fechaRecepcion)
        );

        colocarDetalle(
            "detalleFechaHora",
            fila.dataset.fechaHora
                ? formatearFecha(fila.dataset.fechaHora)
                : "Sin programar"
        );

        colocarDetalle(
            "detalleEstado",
            obtenerEstadoTexto(fila.dataset.estado)
        );
    }

    function obtenerFechaHoraActual() {

        const formato = new Intl.DateTimeFormat("sv-SE", {
            timeZone: "America/Mexico_City",
            year: "numeric",
            month: "2-digit",
            day: "2-digit",
            hour: "2-digit",
            minute: "2-digit",
            hourCycle: "h23"
        });

        const partes = formato.formatToParts(new Date());

        const valores = {};

        partes.forEach(function (parte) {

            valores[parte.type] = parte.value;
        });

        return valores.year + "-" +
            valores.month + "-" +
            valores.day + "T" +
            valores.hour + ":" +
            valores.minute;
    }

    function establecerFechaMinima() {

        fechaProgramacion.min =
            obtenerFechaHoraActual().substring(0, 10);
    }

    function mostrarErrorProgramacion(mensaje) {

        mensajeErrorProgramacion.textContent = mensaje;

        mensajeErrorProgramacion.classList.remove("d-none");
    }

    function limpiarErrorProgramacion() {

        mensajeErrorProgramacion.textContent = "";

        mensajeErrorProgramacion.classList.add("d-none");

        if (errorProgramacionServidor) {

            errorProgramacionServidor.classList.add("d-none");
        }
    }

    function cargarDatosProgramacion(fila) {

        numExpedienteProgramacion.value =
            fila.dataset.expediente;

        colocarDetalle(
            "programarExpediente",
            fila.dataset.expediente
        );

        colocarDetalle(
            "programarFolio",
            fila.dataset.folio
        );

        colocarDetalle(
            "programarMateria",
            fila.dataset.materia
        );

        colocarDetalle(
            "programarMesa",
            fila.dataset.mesa
        );

        colocarDetalle(
            "programarDemandante",
            fila.dataset.demandante
        );

        colocarDetalle(
            "programarDemandado",
            fila.dataset.demandado
        );
    }

    function abrirProgramacion(fila) {

        if (fila.dataset.estado !== "PENDIENTE") {
            return;
        }

        formProgramar.reset();

        fechaProgramacion.value = "";
        horaProgramacion.value = "";

        btnGuardarProgramacion.disabled = false;

        limpiarErrorProgramacion();

        establecerFechaMinima();

        cargarDatosProgramacion(fila);

        bootstrap.Modal
            .getOrCreateInstance(modalProgramar)
            .show();
    }

    function validarProgramacion() {

        limpiarErrorProgramacion();

        if (!numExpedienteProgramacion.value.trim()) {

            mostrarErrorProgramacion(
                "No se seleccionó un expediente."
            );

            return false;
        }

        if (!fechaProgramacion.value) {

            mostrarErrorProgramacion(
                "La fecha de audiencia es obligatoria."
            );

            return false;
        }

        if (!horaProgramacion.value) {

            mostrarErrorProgramacion(
                "La hora de audiencia es obligatoria."
            );

            return false;
        }

        const fechaHoraSeleccionada =
            fechaProgramacion.value + "T" +
            horaProgramacion.value;

        const fechaHoraActual =
            obtenerFechaHoraActual();

        if (fechaHoraSeleccionada <= fechaHoraActual) {

            mostrarErrorProgramacion(
                "La fecha y hora deben ser posteriores a las actuales."
            );

            return false;
        }

        return true;
    }

    function reabrirProgramacion() {

        if (modalProgramar.dataset.reabrir !== "true") {
            return;
        }

        const expediente =
            numExpedienteProgramacion.value;

        const fila = filas.find(function (fila) {

            return fila.dataset.expediente === expediente &&
                fila.dataset.estado === "PENDIENTE";
        });

        establecerFechaMinima();

        if (fila) {

            cargarDatosProgramacion(fila);

        } else {

            numExpedienteProgramacion.value = "";

            btnGuardarProgramacion.disabled = true;

            mostrarErrorProgramacion(
                "El expediente ya no está disponible para programar."
            );
        }

        bootstrap.Modal
            .getOrCreateInstance(modalProgramar)
            .show();
    }

    document.querySelectorAll(".btnVerDetalles")
        .forEach(function (boton) {

            boton.addEventListener("click", function () {

                const fila = boton.closest(
                    ".aud-fila-audiencia"
                );

                if (fila) {

                    mostrarDetalles(fila);
                }
            });
        });

    document.querySelectorAll(".btnProgramar")
        .forEach(function (boton) {

            boton.addEventListener("click", function () {

                const fila = boton.closest(
                    ".aud-fila-audiencia"
                );

                if (fila) {

                    abrirProgramacion(fila);
                }
            });
        });

    formProgramar.addEventListener("submit", function (evento) {

        if (!validarProgramacion()) {

            evento.preventDefault();

            return;
        }

        btnGuardarProgramacion.disabled = true;
    });

    fechaProgramacion.addEventListener(
        "change",
        limpiarErrorProgramacion
    );

    horaProgramacion.addEventListener(
        "change",
        limpiarErrorProgramacion
    );

    buscador.addEventListener("input", aplicarFiltros);

    filtroEstado.addEventListener("change", aplicarFiltros);

    btnLimpiarFiltros.addEventListener(
        "click",
        limpiarFiltros
    );

    mostrarPagina();

    establecerFechaMinima();

    reabrirProgramacion();
});