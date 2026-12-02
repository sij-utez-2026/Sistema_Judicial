let camposEditables = [];

let datosOriginales = {};

let modoEdicion = false;

let esAbogado = false;

function cargarDatos() {

    const formulario =
        document.getElementById("formPerfil");

    esAbogado =
        formulario.dataset.esAbogado === "true";

    camposEditables = Array.from(
        document.querySelectorAll(".campo-editable")
    );

    camposEditables.forEach(function (campo) {

        datosOriginales[campo.id] = campo.value;
    });
}

function habilitarEdicion() {

    modoEdicion = true;

    camposEditables.forEach(function (campo) {

        campo.readOnly = false;
    });

    document.getElementById("btnEditarPerfil")
        .classList.add("d-none");

    const acciones =
        document.getElementById("accionesPerfil");

    acciones.classList.remove("d-none");
    acciones.classList.add("d-flex");

    ocultarError();

    if (esAbogado) {

        document.getElementById("telefono").focus();

    } else {

        document.getElementById("nombre").focus();
    }
}

function deshabilitarEdicion() {

    modoEdicion = false;

    camposEditables.forEach(function (campo) {

        campo.readOnly = true;
    });

    document.getElementById("btnEditarPerfil")
        .classList.remove("d-none");

    const acciones =
        document.getElementById("accionesPerfil");

    acciones.classList.remove("d-flex");
    acciones.classList.add("d-none");

    ocultarError();
}

function cancelarEdicion() {

    camposEditables.forEach(function (campo) {

        campo.value = datosOriginales[campo.id];
    });

    deshabilitarEdicion();
}

function mostrarError(mensaje) {

    const mensajeError =
        document.getElementById("mensajeError");

    mensajeError.textContent = mensaje;

    mensajeError.classList.remove("d-none");
}

function ocultarError() {

    const mensajeError =
        document.getElementById("mensajeError");

    mensajeError.textContent = "";

    mensajeError.classList.add("d-none");
}

function validarFormulario(evento) {

    ocultarError();

    if (!modoEdicion) {

        evento.preventDefault();

        return;
    }

    if (!esAbogado) {

        const nombre =
            document.getElementById("nombre")
                .value.trim();

        const apellidoPaterno =
            document.getElementById("apellidoPaterno")
                .value.trim();

        const apellidoMaterno =
            document.getElementById("apellidoMaterno")
                .value.trim();

        if (nombre === "") {

            evento.preventDefault();

            mostrarError("El nombre es obligatorio.");

            return;
        }

        if (apellidoPaterno === "") {

            evento.preventDefault();

            mostrarError(
                "El apellido paterno es obligatorio."
            );

            return;
        }

        if (nombre.length > 50 ||
            apellidoPaterno.length > 50 ||
            apellidoMaterno.length > 50) {

            evento.preventDefault();

            mostrarError(
                "Los nombres y apellidos no pueden superar los 50 caracteres."
            );

            return;
        }
    }

    const telefono =
        document.getElementById("telefono")
            .value.trim();

    if (!/^[0-9]{10}$/.test(telefono)) {

        evento.preventDefault();

        mostrarError(
            "El teléfono debe contener 10 dígitos."
        );

        return;
    }

    const existenCambios = camposEditables.some(
        function (campo) {

            return campo.value.trim() !==
                datosOriginales[campo.id].trim();
        }
    );

    if (!existenCambios) {

        evento.preventDefault();

        mostrarError(
            "No has realizado ningún cambio."
        );

        return;
    }

    camposEditables.forEach(function (campo) {

        campo.value = campo.value.trim();
    });

    const boton =
        document.getElementById("btnGuardarPerfil");

    boton.disabled = true;

    boton.textContent = "Guardando...";
}

document.addEventListener("DOMContentLoaded", function () {

    cargarDatos();

    document.getElementById("btnEditarPerfil")
        .addEventListener("click", habilitarEdicion);

    document.getElementById("btnCancelarPerfil")
        .addEventListener("click", cancelarEdicion);

    document.getElementById("formPerfil")
        .addEventListener("submit", validarFormulario);

    document.getElementById("telefono")
        .addEventListener("input", function () {

            this.value = this.value
                .replace(/[^0-9]/g, "")
                .slice(0, 10);
        });

    camposEditables.forEach(function (campo) {

        campo.addEventListener("input", ocultarError);
    });

    deshabilitarEdicion();
});