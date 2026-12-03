
let abogados = [];
let paginaActual = 1;
const registrosPorPagina = 5;

function cargarAbogados() {
    abogados = Array.from(
        document.querySelectorAll("#tablaAbogados .aud-fila-abogado")
    );
}

function mostrarAbogados() {
    const buscador = document.getElementById("buscador").value.toLowerCase().trim();
    const filtroEstado = document.getElementById("filtroEstado").value;

    const resultados = abogados.filter(function (fila) {
        const nombre = fila.cells[0].textContent.toLowerCase().trim();
        const correo = fila.dataset.correo.toLowerCase();
        const telefono = fila.dataset.telefono;

        return (nombre.includes(buscador) ||
                correo.includes(buscador) ||
                telefono.includes(buscador))
            && (filtroEstado === "" ||
                fila.dataset.estado === filtroEstado);
    });

    const totalPaginas = Math.ceil(resultados.length / registrosPorPagina);

    paginaActual = Math.max(1, Math.min(paginaActual, totalPaginas));

    const inicio = (paginaActual - 1) * registrosPorPagina;
    const fin = inicio + registrosPorPagina;
    const registros = resultados.slice(inicio, fin);

    abogados.forEach(fila => fila.classList.add("d-none"));

    registros.forEach(fila => fila.classList.remove("d-none"));

    document.getElementById("filaSinResultados")
        .classList.toggle("d-none", registros.length > 0);

    document.getElementById("totalRegistros").textContent =
        resultados.length === 0
            ? "0 registros"
            : "Mostrando " + (inicio + 1) + " a " +
            Math.min(fin, resultados.length) + " de " +
            resultados.length + " abogados";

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
            mostrarAbogados();
        });

        paginacion.appendChild(boton);
    }
}

function filtrarAbogados() {
    paginaActual = 1;
    mostrarAbogados();
}

function nuevoAbogado() {
    document.getElementById("formAbogado").reset();

    document.getElementById("accionAbogado").value = "registrar";

    document.getElementById("idAbogado").value = "";

    document.getElementById("tituloModal").textContent =
        "Registrar abogado";

    document.getElementById("mensajeError")
        .classList.add("d-none");

    bootstrap.Modal.getOrCreateInstance(
        document.getElementById("modalAbogado")
    ).show();
}

function editarAbogado(fila) {
    document.getElementById("formAbogado").reset();

    document.getElementById("tituloModal").textContent =
        "Editar abogado";

    document.getElementById("accionAbogado").value = "editar";

    document.getElementById("idAbogado").value =
        fila.dataset.id;

    document.getElementById("nombre").value =
        fila.dataset.nombre;

    document.getElementById("apellidoPaterno").value =
        fila.dataset.apellidoPaterno;

    document.getElementById("apellidoMaterno").value =
        fila.dataset.apellidoMaterno;

    document.getElementById("correo").value =
        fila.dataset.correo;

    document.getElementById("telefono").value =
        fila.dataset.telefono;

    document.getElementById("cedulaProfesional").value =
        fila.dataset.cedula;

    document.getElementById("fechaNombramiento").value =
        fila.dataset.fecha;

    document.getElementById("materia").value =
        fila.dataset.materia;

    document.getElementById("mensajeError")
        .classList.add("d-none");

    bootstrap.Modal.getOrCreateInstance(
        document.getElementById("modalAbogado")
    ).show();
}

function cambiarEstado(fila) {
    const nuevoEstado = fila.dataset.estado !== "Activo";

    const accion = nuevoEstado ? "activar" : "desactivar";

    if (!confirm(
        "¿Deseas " + accion + " a " +
        fila.cells[0].textContent.trim() + "?"
    )) {
        return;
    }

    document.getElementById("idEstadoAbogado").value =
        fila.dataset.id;

    document.getElementById("nuevoEstado").value =
        String(nuevoEstado);

    document.getElementById("formEstadoAbogado").requestSubmit();
}

document.addEventListener("DOMContentLoaded", function () {

    cargarAbogados();

    // El botón no está cuando el administrador general solo consulta
    document.getElementById("btnNuevoAbogado")
        ?.addEventListener("click", nuevoAbogado);

    document.getElementById("buscador")
        .addEventListener("input", filtrarAbogados);

    document.getElementById("filtroEstado")
        .addEventListener("change", filtrarAbogados);

    abogados.forEach(function (fila) {

        fila.querySelector(".btnEditarAbogado")
            ?.addEventListener("click", () => editarAbogado(fila));

        fila.querySelector(".btnCambiarEstado")
            ?.addEventListener("click", () => cambiarEstado(fila));
    });

    document.getElementById("formAbogado")
        .addEventListener("submit", function () {

            document.getElementById("btnGuardarAbogado")
                .disabled = true;
        });

    mostrarAbogados();

    const modalCredenciales =
        document.getElementById("modalCredenciales");

    if (modalCredenciales) {

        modalCredenciales.addEventListener(
            "hidden.bs.modal",
            () => modalCredenciales.remove()
        );

        bootstrap.Modal.getOrCreateInstance(
            modalCredenciales
        ).show();
    }
});
