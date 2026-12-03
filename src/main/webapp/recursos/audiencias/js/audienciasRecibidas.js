let audiencias = [];

let paginaActual = 1;

const registrosPorPagina = 5;

function cargarDatos() {

    audiencias = Array.from(
        document.querySelectorAll(
            "#tablaAudiencias .aud-fila-audiencia"
        )
    );

    audiencias.forEach(function (fila) {

        fila.querySelector(".fecha-recepcion").textContent =
            formatearFecha(fila.dataset.recepcion, false);
    });
}

function mostrarAudiencias() {

    const buscador = document.getElementById("buscador")
        .value.toLowerCase().trim();

    const materia = document.getElementById("filtroMateria").value;

    const estado = document.getElementById("filtroEstado").value;

    const resultados = audiencias.filter(function (fila) {

        const texto = (
            fila.dataset.expediente + " " +
            fila.dataset.folio + " " +
            fila.dataset.mesa + " " +
            fila.dataset.abogado
        ).toLowerCase();

        return texto.includes(buscador)
            && (materia === "" || fila.dataset.materia === materia)
            && (estado === "" || fila.dataset.estado === estado);
    });

    const totalPaginas = Math.ceil(
        resultados.length / registrosPorPagina
    );

    paginaActual = Math.max(
        1, Math.min(paginaActual, totalPaginas)
    );

    const inicio = (paginaActual - 1) * registrosPorPagina;

    const fin = inicio + registrosPorPagina;

    const registros = resultados.slice(inicio, fin);

    audiencias.forEach(function (fila) {

        fila.classList.add("d-none");
    });

    registros.forEach(function (fila) {

        fila.classList.remove("d-none");
    });

    document.getElementById("filaSinResultados")
        .classList.toggle("d-none", registros.length > 0);

    document.getElementById("totalRegistros").textContent =
        resultados.length === 0
            ? "0 registros"
            : "Mostrando " + (inicio + 1) + " a " +
            Math.min(fin, resultados.length) + " de " +
            resultados.length + " expedientes";

    mostrarPaginacion(totalPaginas);
}

function mostrarPaginacion(totalPaginas) {

    const paginacion = document.getElementById("paginacion");

    paginacion.replaceChildren();

    for (let i = 1; i <= totalPaginas; i++) {

        const boton = document.createElement("button");

        boton.type = "button";

        boton.className = i === paginaActual
            ? "btn btn-sm aud-pagina-activa"
            : "btn btn-sm btn-outline-secondary";

        boton.textContent = i;

        boton.addEventListener("click", function () {

            paginaActual = i;

            mostrarAudiencias();
        });

        paginacion.appendChild(boton);
    }
}

function filtrarAudiencias() {

    paginaActual = 1;

    mostrarAudiencias();
}

function formatearFecha(fecha, mostrarHora) {

    if (!fecha || fecha.trim() === "") {

        return "Sin registrar";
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

    if (mostrarHora && partes.length > 1) {

        return fechaFormateada + " " +
            partes[1].substring(0, 5);
    }

    return fechaFormateada;
}

function obtenerNombreEstado(estado) {

    switch (estado) {

        case "PENDIENTE":
            return "Pendiente";

        case "PROGRAMADA":
            return "Programada";

        case "EN_PROCESO":
            return "En proceso";

        case "CELEBRADA":
            return "Celebrada";

        case "SUSPENDIDA_POR_INASISTENCIA":
            return "Suspendida por inasistencia";

        case "REPROGRAMADA":
            return "Reprogramada";

        default:
            return estado || "Sin registrar";
    }
}

function mostrarDato(id, valor) {

    document.getElementById(id).textContent =
        valor && valor.trim() !== ""
            ? valor
            : "Sin registrar";
}

function verDetalles(fila) {

    mostrarDato(
        "detalleExpediente",
        fila.dataset.expediente
    );

    mostrarDato(
        "detalleFolio",
        fila.dataset.folio
    );

    mostrarDato(
        "detalleMateria",
        fila.dataset.materia
    );

    mostrarDato(
        "detalleMesa",
        fila.dataset.mesa
    );

    mostrarDato(
        "detalleAbogado",
        fila.dataset.abogado
    );

    mostrarDato(
        "detalleDistrito",
        fila.dataset.distrito
    );

    mostrarDato(
        "detalleJuzgado",
        fila.dataset.juzgado
    );

    mostrarDato(
        "detalleDemandante",
        fila.dataset.demandante
    );

    mostrarDato(
        "detalleDemandado",
        fila.dataset.demandado
    );

    mostrarDato(
        "detalleDescripcion",
        fila.dataset.descripcion
    );

    mostrarDato(
        "detalleEstado",
        obtenerNombreEstado(fila.dataset.estado)
    );

    mostrarDato(
        "detalleRecepcion",
        formatearFecha(fila.dataset.recepcion, true)
    );

    mostrarDato(
        "detalleProgramacion",
        fila.dataset.programacion
            ? formatearFecha(fila.dataset.programacion, true)
            : "Pendiente de programación"
    );

    bootstrap.Modal.getOrCreateInstance(
        document.getElementById("modalDetalles")
    ).show();
}

document.addEventListener("DOMContentLoaded", function () {

    cargarDatos();

    document.getElementById("buscador")
        .addEventListener("input", filtrarAudiencias);

    document.getElementById("filtroMateria")
        .addEventListener("change", filtrarAudiencias);

    document.getElementById("filtroEstado")
        .addEventListener("change", filtrarAudiencias);

    audiencias.forEach(function (fila) {

        fila.querySelector(".btnVerDetalles")
            .addEventListener("click", function () {

                verDetalles(fila);
            });
    });

    mostrarAudiencias();
});