document.addEventListener("DOMContentLoaded", function () {

    const buscador = document.getElementById("buscador");
    const filtroEstado = document.getElementById("filtroEstado");
    const btnLimpiarFiltros = document.getElementById("btnLimpiarFiltros");

    const filas = Array.from(
        document.querySelectorAll(".aud-fila-audiencia")
    );

    const filaSinResultados =
        document.getElementById("filaSinResultados");

    const totalRegistros =
        document.getElementById("totalRegistros");

    const paginacion =
        document.getElementById("paginacion");

    const modalDetalles =
        document.getElementById("modalDetalles");

    const modalProgramar =
        document.getElementById("modalProgramar");

    const formProgramar =
        document.getElementById("formProgramar");

    const tituloProgramar =
        document.getElementById("tituloProgramar");

    const subtituloProgramacion =
        document.getElementById("subtituloProgramacion");

    const avisoReprogramacion =
        document.getElementById("avisoReprogramacion");

    const accionProgramacion =
        document.getElementById("accionProgramacion");

    const idAudienciaProgramacion =
        document.getElementById("idAudienciaProgramacion");

    const numExpedienteProgramacion =
        document.getElementById("numExpedienteProgramacion");

    const fechaProgramacion =
        document.getElementById("fechaProgramacion");

    const horaProgramacion =
        document.getElementById("horaProgramacion");

    const btnGuardarProgramacion =
        document.getElementById("btnGuardarProgramacion");

    const mensajeErrorProgramacion =
        document.getElementById("mensajeErrorProgramacion");

    const errorProgramacionServidor =
        document.getElementById("errorProgramacionServidor");

    const registrosPorPagina = 10;

    let paginaActual = 1;

    let filasFiltradas = [...filas];

    let filaSeleccionada = null;

    function normalizarTexto(texto) {

        return (texto || "")
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .trim();
    }

    function colocarTexto(id, valor) {

        const elemento = document.getElementById(id);

        if (elemento) {

            elemento.textContent =
                valor && valor.trim()
                    ? valor
                    : "Sin información";
        }
    }

    function formatearFecha(fecha) {

        if (!fecha) {

            return "Sin programar";
        }

        const partes = fecha.split("T");

        const fechaPartes = partes[0].split("-");

        if (fechaPartes.length !== 3) {

            return fecha;
        }

        let resultado =
            fechaPartes[2] + "/" +
            fechaPartes[1] + "/" +
            fechaPartes[0];

        if (partes.length > 1) {

            resultado += " " + partes[1].substring(0, 5);
        }

        return resultado;
    }

    function formatearEstado(estado) {

        switch (estado) {

            case "PENDIENTE":
                return "Pendiente";

            case "PROGRAMADA":
                return "Programada";

            case "EN_PROCESO":
                return "En proceso";

            case "SUSPENDIDA_POR_INASISTENCIA":
                return "Suspendida por inasistencia";

            case "CELEBRADA":
                return "Celebrada";

            case "REPROGRAMADA":
                return "Reprogramada";

            default:
                return estado || "Sin información";
        }
    }

    function aplicarFiltros() {

        const texto = normalizarTexto(buscador.value);

        const estado = filtroEstado.value;

        filasFiltradas = filas.filter(function (fila) {

            const contenido = normalizarTexto(
                fila.textContent + " " +
                (fila.dataset.expediente || "") + " " +
                (fila.dataset.folio || "") + " " +
                (fila.dataset.demandante || "") + " " +
                (fila.dataset.demandado || "")
            );

            const coincideTexto =
                contenido.includes(texto);

            const coincideEstado =
                !estado || fila.dataset.estado === estado;

            return coincideTexto && coincideEstado;
        });

        paginaActual = 1;

        mostrarPagina();
    }

    function mostrarPagina() {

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
            filasFiltradas.length !== 0
        );

        totalRegistros.textContent =
            "Total de registros: " + filasFiltradas.length;

        generarPaginacion();
    }

    function crearBotonPagina(texto, pagina, deshabilitado, activo) {

        const li = document.createElement("li");

        li.className = "page-item";

        if (deshabilitado) {

            li.classList.add("disabled");
        }

        if (activo) {

            li.classList.add("active");
        }

        const boton = document.createElement("button");

        boton.type = "button";

        boton.className = "page-link";

        boton.textContent = texto;

        boton.disabled = deshabilitado;

        boton.addEventListener("click", function () {

            paginaActual = pagina;

            mostrarPagina();
        });

        li.appendChild(boton);

        paginacion.appendChild(li);
    }

    function generarPaginacion() {

        paginacion.textContent = "";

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
                String(i),
                i,
                false,
                paginaActual === i
            );
        }

        crearBotonPagina(
            "Siguiente",
            paginaActual + 1,
            paginaActual === totalPaginas,
            false
        );
    }

    buscador.addEventListener("input", aplicarFiltros);

    filtroEstado.addEventListener("change", aplicarFiltros);

    btnLimpiarFiltros.addEventListener("click", function () {

        buscador.value = "";

        filtroEstado.value = "";

        aplicarFiltros();
    });

    function cargarDetalles(fila) {

        colocarTexto(
            "detalleExpediente",
            fila.dataset.expediente
        );

        colocarTexto(
            "detalleFolio",
            fila.dataset.folio
        );

        colocarTexto(
            "detalleMateria",
            fila.dataset.materia
        );

        colocarTexto(
            "detalleMesa",
            fila.dataset.mesa
        );

        colocarTexto(
            "detalleDistrito",
            fila.dataset.distrito
        );

        colocarTexto(
            "detalleJuzgado",
            fila.dataset.juzgado
        );

        colocarTexto(
            "detalleAbogado",
            fila.dataset.abogado
        );

        colocarTexto(
            "detalleDemandante",
            fila.dataset.demandante
        );

        colocarTexto(
            "detalleDemandado",
            fila.dataset.demandado
        );

        colocarTexto(
            "detalleDescripcion",
            fila.dataset.descripcion
        );

        colocarTexto(
            "detalleFechaRecepcion",
            fila.dataset.fechaRecepcion
                ? formatearFecha(fila.dataset.fechaRecepcion)
                : "Sin información"
        );

        colocarTexto(
            "detalleFechaHora",
            formatearFecha(fila.dataset.fechaHora)
        );

        colocarTexto(
            "detalleEstado",
            formatearEstado(fila.dataset.estado)
        );
    }

    modalDetalles.addEventListener(
        "show.bs.modal",
        function (evento) {

            const boton = evento.relatedTarget;

            if (!boton) {

                return;
            }

            const fila = boton.closest(
                ".aud-fila-audiencia"
            );

            if (fila) {

                cargarDetalles(fila);
            }
        }
    );

    function mostrarErrorProgramacion(mensaje) {

        mensajeErrorProgramacion.textContent = mensaje;

        mensajeErrorProgramacion.classList.remove("d-none");
    }

    function limpiarErrorProgramacion() {

        mensajeErrorProgramacion.textContent = "";

        mensajeErrorProgramacion.classList.add("d-none");
    }

    function obtenerFechaHoraActual() {

        const formato = new Intl.DateTimeFormat("en-CA", {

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

        return {

            fecha:
                valores.year + "-" +
                valores.month + "-" +
                valores.day,

            hora:
                valores.hour + ":" +
                valores.minute
        };
    }

    function establecerFechaMinima() {

        const ahora = obtenerFechaHoraActual();

        fechaProgramacion.min = ahora.fecha;

        actualizarHoraMinima();
    }

    function actualizarHoraMinima() {

        const ahora = obtenerFechaHoraActual();

        if (fechaProgramacion.value === ahora.fecha) {

            horaProgramacion.min = ahora.hora;

        } else {

            horaProgramacion.removeAttribute("min");
        }
    }

    function cargarDatosProgramacion(fila) {

        numExpedienteProgramacion.value =
            fila.dataset.expediente || "";

        colocarTexto(
            "programarExpediente",
            fila.dataset.expediente
        );

        colocarTexto(
            "programarFolio",
            fila.dataset.folio
        );

        colocarTexto(
            "programarMateria",
            fila.dataset.materia
        );

        colocarTexto(
            "programarMesa",
            fila.dataset.mesa
        );

        colocarTexto(
            "programarDemandante",
            fila.dataset.demandante
        );

        colocarTexto(
            "programarDemandado",
            fila.dataset.demandado
        );
    }

    function configurarModalProgramacion(reprogramar) {

        accionProgramacion.value =
            reprogramar ? "reprogramar" : "programar";

        tituloProgramar.textContent =
            reprogramar
                ? "Reprogramar audiencia"
                : "Programar audiencia";

        subtituloProgramacion.textContent =
            reprogramar
                ? "Nueva fecha y hora de audiencia"
                : "Programación de audiencia";

        btnGuardarProgramacion.textContent =
            reprogramar
                ? "Reprogramar audiencia"
                : "Programar audiencia";

        avisoReprogramacion.classList.toggle(
            "d-none",
            !reprogramar
        );

        if (!reprogramar) {

            idAudienciaProgramacion.value = "";
        }
    }

    function abrirProgramacion(fila) {

        const estado = fila.dataset.estado;

        if (estado !== "PENDIENTE" &&
            estado !== "PROGRAMADA" &&
            estado !== "SUSPENDIDA_POR_INASISTENCIA") {

            return false;
        }

        filaSeleccionada = fila;

        formProgramar.reset();

        limpiarErrorProgramacion();

        if (errorProgramacionServidor) {

            errorProgramacionServidor.classList.add("d-none");
        }

        const reprogramar =
            estado === "PROGRAMADA" ||
            estado === "SUSPENDIDA_POR_INASISTENCIA";

        configurarModalProgramacion(reprogramar);

        idAudienciaProgramacion.value =
            reprogramar
                ? fila.dataset.idAudiencia || ""
                : "";

        fechaProgramacion.value = "";

        horaProgramacion.value = "";

        cargarDatosProgramacion(fila);

        establecerFechaMinima();

        btnGuardarProgramacion.disabled = false;

        return true;
    }

    modalProgramar.addEventListener(
        "show.bs.modal",
        function (evento) {

            const boton = evento.relatedTarget;

            if (!boton) {

                return;
            }

            const fila = boton.closest(
                ".aud-fila-audiencia"
            );

            if (!fila || !abrirProgramacion(fila)) {

                evento.preventDefault();
            }
        }
    );


    fechaProgramacion.addEventListener(
        "change",
        function () {

            limpiarErrorProgramacion();

            actualizarHoraMinima();
        }
    );

    horaProgramacion.addEventListener(
        "change",
        limpiarErrorProgramacion
    );

    function validarProgramacion() {

        limpiarErrorProgramacion();

        if (!filaSeleccionada ||
            !numExpedienteProgramacion.value.trim()) {

            mostrarErrorProgramacion(
                "No se seleccionó un expediente válido."
            );

            return false;
        }

        if (accionProgramacion.value === "reprogramar") {

            const id = Number(
                idAudienciaProgramacion.value
            );

            if (!Number.isInteger(id) || id <= 0) {

                mostrarErrorProgramacion(
                    "No se seleccionó una audiencia válida."
                );

                return false;
            }
        }

        if (!fechaProgramacion.value) {

            mostrarErrorProgramacion(
                "La fecha de audiencia es obligatoria."
            );

            fechaProgramacion.focus();

            return false;
        }

        if (!horaProgramacion.value) {

            mostrarErrorProgramacion(
                "La hora de audiencia es obligatoria."
            );

            horaProgramacion.focus();

            return false;
        }

        const ahora = obtenerFechaHoraActual();

        if (fechaProgramacion.value < ahora.fecha) {

            mostrarErrorProgramacion(
                "No puedes seleccionar una fecha anterior a la actual."
            );

            return false;
        }

        if (fechaProgramacion.value === ahora.fecha &&
            horaProgramacion.value <= ahora.hora) {

            mostrarErrorProgramacion(
                "La hora debe ser posterior a la hora actual."
            );

            return false;
        }

        return true;
    }

    formProgramar.addEventListener(
        "submit",
        function (evento) {

            if (btnGuardarProgramacion.disabled ||
                !validarProgramacion()) {

                evento.preventDefault();

                return;
            }

            btnGuardarProgramacion.disabled = true;
        }
    );

    function reabrirProgramacion() {

        if (modalProgramar.dataset.reabrir !== "true") {

            return;
        }

        const reprogramar =
            accionProgramacion.value === "reprogramar";

        const expediente =
            numExpedienteProgramacion.value;

        const idAudiencia =
            idAudienciaProgramacion.value;

        const fila = filas.find(function (elemento) {

            if (reprogramar) {

                return elemento.dataset.idAudiencia === idAudiencia &&
                    (
                        elemento.dataset.estado === "PROGRAMADA" ||
                        elemento.dataset.estado ===
                        "SUSPENDIDA_POR_INASISTENCIA"
                    );
            }

            return elemento.dataset.expediente === expediente &&
                elemento.dataset.estado === "PENDIENTE";
        });

        configurarModalProgramacion(reprogramar);

        establecerFechaMinima();

        if (fila) {

            filaSeleccionada = fila;

            cargarDatosProgramacion(fila);

            btnGuardarProgramacion.disabled = false;

        } else {

            btnGuardarProgramacion.disabled = true;

            mostrarErrorProgramacion(
                "El expediente ya no está disponible para programar."
            );
        }

        bootstrap.Modal
            .getOrCreateInstance(modalProgramar)
            .show();
    }

    document.querySelectorAll(".formIniciarAudiencia")
        .forEach(function (formulario) {

            formulario.addEventListener(
                "submit",
                function (evento) {

                    const boton =
                        formulario.querySelector(".btnIniciar");

                    if (boton.disabled) {

                        evento.preventDefault();

                        return;
                    }

                    const confirmar = confirm(
                        "¿Deseas iniciar esta audiencia?"
                    );

                    if (!confirmar) {

                        evento.preventDefault();

                        return;
                    }

                    boton.disabled = true;
                }
            );
        });

    mostrarPagina();

    establecerFechaMinima();

    reabrirProgramacion();

});