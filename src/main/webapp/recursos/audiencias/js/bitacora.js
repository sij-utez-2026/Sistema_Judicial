let registros = [];

let paginaActual = 1;

const registrosPorPagina = 15;

function cargarDatos() {

    registros = Array.from(
        document.querySelectorAll(
            "#tablaBitacora .aud-fila-bitacora"
        )
    );

    registros.forEach(function (fila) {

        fila.querySelector(".fecha-registro").textContent =
            formatearFecha(fila.dataset.fecha);
    });
}

function formatearFecha(fecha) {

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

    if (partes.length > 1) {

        return fechaFormateada + " " +
            partes[1].substring(0, 8);
    }

    return fechaFormateada;
}

function mostrarRegistros() {

    const buscador = document.getElementById("buscador")
        .value.toLowerCase().trim();

    const operacion =
        document.getElementById("filtroOperacion").value;

    const rol =
        document.getElementById("filtroRol").value;

    const fechaDesde =
        document.getElementById("fechaDesde").value;

    const fechaHasta =
        document.getElementById("fechaHasta").value;

    const mensaje =
        document.getElementById("mensajeFechas");

    const fechasInvalidas =
        fechaDesde !== "" &&
        fechaHasta !== "" &&
        fechaDesde > fechaHasta;

    mensaje.classList.toggle(
        "d-none",
        !fechasInvalidas
    );

    const resultados = fechasInvalidas
        ? []
        : registros.filter(function (fila) {

            const texto =
                fila.textContent.toLowerCase();

            const fecha =
                fila.dataset.fecha.substring(0, 10);

            const coincideBusqueda =
                texto.includes(buscador);

            const coincideOperacion =
                operacion === "" ||
                fila.dataset.operacion === operacion;

            const coincideRol =
                rol === "" ||
                fila.dataset.rol === rol;

            const coincideDesde =
                fechaDesde === "" ||
                (fecha !== "" && fecha >= fechaDesde);

            const coincideHasta =
                fechaHasta === "" ||
                (fecha !== "" && fecha <= fechaHasta);

            return coincideBusqueda
                && coincideOperacion
                && coincideRol
                && coincideDesde
                && coincideHasta;
        });

    const totalPaginas = Math.ceil(
        resultados.length / registrosPorPagina
    );

    paginaActual = Math.max(
        1, Math.min(paginaActual, totalPaginas)
    );

    const inicio =
        (paginaActual - 1) * registrosPorPagina;

    const fin =
        inicio + registrosPorPagina;

    const registrosVisibles =
        resultados.slice(inicio, fin);

    registros.forEach(function (fila) {

        fila.classList.add("d-none");
    });

    registrosVisibles.forEach(function (fila) {

        fila.classList.remove("d-none");
    });

    document.getElementById("filaSinResultados")
        .classList.toggle(
        "d-none",
        registrosVisibles.length > 0
    );

    document.getElementById("totalRegistros").textContent =
        resultados.length === 0
            ? "0 registros"
            : "Mostrando " + (inicio + 1) + " a " +
            Math.min(fin, resultados.length) + " de " +
            resultados.length + " registros";

    mostrarPaginacion(totalPaginas);
}

function mostrarPaginacion(totalPaginas) {

    const paginacion =
        document.getElementById("paginacion");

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

            mostrarRegistros();
        });

        paginacion.appendChild(boton);
    }
}

function filtrarRegistros() {

    paginaActual = 1;

    mostrarRegistros();
}

function limpiarFiltros() {

    document.getElementById("buscador").value = "";

    document.getElementById("filtroOperacion").value = "";

    document.getElementById("filtroRol").value = "";

    document.getElementById("fechaDesde").value = "";

    document.getElementById("fechaHasta").value = "";

    paginaActual = 1;

    mostrarRegistros();
}

document.addEventListener("DOMContentLoaded", function () {

    cargarDatos();

    document.getElementById("buscador")
        .addEventListener("input", filtrarRegistros);

    document.getElementById("filtroOperacion")
        .addEventListener("change", filtrarRegistros);

    document.getElementById("filtroRol")
        .addEventListener("change", filtrarRegistros);

    document.getElementById("fechaDesde")
        .addEventListener("change", filtrarRegistros);

    document.getElementById("fechaHasta")
        .addEventListener("change", filtrarRegistros);

    document.getElementById("btnLimpiarFiltros")
        .addEventListener("click", limpiarFiltros);

    mostrarRegistros();
});