let mesas = [];
let abogados = [];

let paginaActual = 1;
let abogadoActual = "";

const registrosPorPagina = 5;

function cargarDatos() {

    mesas = Array.from(
        document.querySelectorAll("#tablaMesas .aud-fila-mesa")
    );

    abogados = Array.from(
        document.querySelectorAll("#abogado option[data-materia]")
    );
}

function mostrarMesas() {

    const buscador = document.getElementById("buscador")
        .value.toLowerCase().trim();

    const materia = document.getElementById("filtroMateria").value;

    const estado = document.getElementById("filtroEstado").value;

    const resultados = mesas.filter(function (fila) {

        const texto = fila.textContent.toLowerCase();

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

    mesas.forEach(function (fila) {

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
            resultados.length + " mesas";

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

            mostrarMesas();
        });

        paginacion.appendChild(boton);
    }
}

function filtrarMesas() {

    paginaActual = 1;

    mostrarMesas();
}

function cargarAbogados(abogadoSeleccionado = "") {

    const materia = document.getElementById("materia").value;

    const selector = document.getElementById("abogado");

    selector.replaceChildren(
        new Option("Selecciona un abogado", "")
    );

    abogados.forEach(function (abogado) {

        const mismaMateria =
            abogado.dataset.materia === materia;

        const disponible =
            abogado.dataset.ocupado === "false";

        const asignadoActualmente =
            abogado.value === abogadoActual;

        if (mismaMateria &&
            (disponible || asignadoActualmente)) {

            selector.appendChild(abogado.cloneNode(true));
        }
    });

    selector.disabled = materia === "";

    selector.value = abogadoSeleccionado;

    if (selector.selectedIndex === -1) {

        selector.value = "";
    }

    if (materia !== "" && selector.options.length === 1) {

        selector.options[0].textContent =
            "No hay abogados disponibles";
    }
}

function nuevaMesa() {

    document.getElementById("formMesa").reset();

    abogadoActual = "";

    document.getElementById("accionMesa").value = "registrar";

    document.getElementById("idMesa").value = "";

    document.getElementById("tituloModal").textContent =
        "Registrar mesa";

    document.getElementById("mensajeError")
        .classList.add("d-none");

    document.getElementById("btnGuardarMesa").disabled = false;

    cargarAbogados();

    bootstrap.Modal.getOrCreateInstance(
        document.getElementById("modalMesa")
    ).show();
}

function editarMesa(fila) {

    document.getElementById("formMesa").reset();

    abogadoActual = fila.dataset.abogado;

    document.getElementById("accionMesa").value = "editar";

    document.getElementById("tituloModal").textContent =
        "Editar mesa";

    document.getElementById("idMesa").value =
        fila.dataset.id;

    document.getElementById("nombreMesa").value =
        fila.dataset.nombre;

    document.getElementById("materia").value =
        fila.dataset.materia;

    cargarAbogados(fila.dataset.abogado);

    document.getElementById("mensajeError")
        .classList.add("d-none");

    document.getElementById("btnGuardarMesa").disabled = false;

    bootstrap.Modal.getOrCreateInstance(
        document.getElementById("modalMesa")
    ).show();
}

function cambiarEstado(fila) {

    const nuevoEstado = fila.dataset.estado === "ACTIVO"
        ? "INACTIVO"
        : "ACTIVO";

    const accion = nuevoEstado === "ACTIVO"
        ? "activar"
        : "desactivar";

    if (!confirm(
        "¿Deseas " + accion + " la mesa " +
        fila.dataset.nombre + "?"
    )) {

        return;
    }

    document.getElementById("idEstadoMesa").value =
        fila.dataset.id;

    document.getElementById("nuevoEstado").value =
        nuevoEstado;

    document.getElementById("formEstadoMesa").requestSubmit();
}

function validarFormulario(evento) {

    const nombre = document.getElementById("nombreMesa")
        .value.trim();

    const materia = document.getElementById("materia").value;

    const distrito = document.getElementById("distrito").value;

    const juzgado = document.getElementById("juzgado").value;

    const abogado = document.getElementById("abogado").value;

    const mensaje = document.getElementById("mensajeError");

    mensaje.classList.add("d-none");

    if (distrito === "" || juzgado === "") {

        evento.preventDefault();

        mensaje.textContent =
            "El administrador no tiene un distrito o juzgado asignado.";

        mensaje.classList.remove("d-none");

        return;
    }

    if (nombre === "" ||
        materia === "" ||
        abogado === "") {

        evento.preventDefault();

        mensaje.textContent =
            "Completa todos los campos obligatorios.";

        mensaje.classList.remove("d-none");

        return;
    }

    document.getElementById("nombreMesa").value = nombre;

    document.getElementById("btnGuardarMesa").disabled = true;
}

document.addEventListener("DOMContentLoaded", function () {

    cargarDatos();

    // El botón no está cuando el administrador general solo consulta
    document.getElementById("btnNuevaMesa")
        ?.addEventListener("click", nuevaMesa);

    document.getElementById("buscador")
        .addEventListener("input", filtrarMesas);

    document.getElementById("filtroMateria")
        .addEventListener("change", filtrarMesas);

    document.getElementById("filtroEstado")
        .addEventListener("change", filtrarMesas);

    document.getElementById("materia")
        .addEventListener("change", function () {

            cargarAbogados();
        });

    mesas.forEach(function (fila) {

        fila.querySelector(".btnEditarMesa")
            ?.addEventListener("click", function () {

                editarMesa(fila);
            });

        fila.querySelector(".btnCambiarEstado")
            ?.addEventListener("click", function () {

                cambiarEstado(fila);
            });
    });

    document.getElementById("formMesa")
        .addEventListener("submit", validarFormulario);

    mostrarMesas();
});