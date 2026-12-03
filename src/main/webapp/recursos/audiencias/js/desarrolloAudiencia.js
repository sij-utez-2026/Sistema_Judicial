document.addEventListener("DOMContentLoaded", function () {

    const formParticipante = document.getElementById("formParticipante");
    const modalParticipante = document.getElementById("modalParticipante");
    const nombre = document.getElementById("nombre");
    const apellidoPaterno = document.getElementById("apellidoPaterno");
    const apellidoMaterno = document.getElementById("apellidoMaterno");
    const rolParticipante = document.getElementById("rolParticipante");
    const obligatorio = document.getElementById("obligatorio");
    const errorParticipante = document.getElementById("errorParticipante");
    const btnGuardarParticipante = document.getElementById("btnGuardarParticipante");

    const formAsistencia = document.getElementById("formAsistencia");
    const idParticipanteAsistencia = document.getElementById("idParticipanteAsistencia");
    const nombreParticipanteAsistencia = document.getElementById("nombreParticipanteAsistencia");
    const asistencia = document.getElementById("asistencia");
    const motivoAusencia = document.getElementById("motivoAusencia");
    const contenedorMotivoAusencia = document.getElementById("contenedorMotivoAusencia");
    const errorAsistencia = document.getElementById("errorAsistencia");
    const btnGuardarAsistencia = document.getElementById("btnGuardarAsistencia");

    const formGuardarActa = document.getElementById("formGuardarActa");
    const declaracionDemandante = document.getElementById("declaracionDemandante");
    const declaracionDemandado = document.getElementById("declaracionDemandado");
    const declaracionRepresentantes = document.getElementById("declaracionRepresentantes");
    const actaAudiencia = document.getElementById("actaAudiencia");
    const contadorActa = document.getElementById("contadorActa");
    const errorActa = document.getElementById("errorActa");
    const btnGuardarActa = document.getElementById("btnGuardarActa");

    const modalSolicitarPerito = document.getElementById("modalSolicitarPerito");
    const formSolicitarPerito = document.getElementById("formSolicitarPerito");
    const btnSolicitarPerito = document.getElementById("btnSolicitarPerito");
    const btnConfirmarSolicitudPerito = document.getElementById("btnConfirmarSolicitudPerito");
    const errorSolicitudPerito = document.getElementById("errorSolicitudPerito");

    const modalSuspender = document.getElementById("modalSuspenderAudiencia");
    const formSuspender = document.getElementById("formSuspenderAudiencia");
    const btnSuspender = document.getElementById("btnSuspenderAudiencia");
    const motivoSuspension = document.getElementById("motivoSuspension");
    const errorSuspension = document.getElementById("errorSuspension");
    const btnConfirmarSuspension = document.getElementById("btnConfirmarSuspension");

    const modalFinalizar = document.getElementById("modalFinalizarAudiencia");
    const formFinalizar = document.getElementById("formFinalizarAudiencia");
    const btnFinalizar = document.getElementById("btnFinalizarAudiencia");
    const btnConfirmarFinalizacion = document.getElementById("btnConfirmarFinalizacion");
    const errorFinalizacion = document.getElementById("errorFinalizacion");
    const accionFinalizacion = document.getElementById("accionFinalizacion");
    const soloAudiencia = document.getElementById("soloAudiencia");
    const concluirDemanda = document.getElementById("concluirDemanda");
    const contenedorResolucion = document.getElementById("contenedorResolucion");
    const sentido = document.getElementById("sentido");
    const resolucion = document.getElementById("resolucion");
    const contadorResolucion = document.getElementById("contadorResolucion");

    const btnVistaPreviaPdf = document.getElementById("btnVistaPreviaPdf");
    const modalVistaPreviaPdf = document.getElementById("modalVistaPreviaPdf");
    const visorVistaPreviaPdf = document.getElementById("visorVistaPreviaPdf");
    const estadoVistaPrevia = document.getElementById("estadoVistaPrevia");
    const cargandoVistaPrevia = document.getElementById("cargandoVistaPrevia");
    const errorVistaPrevia = document.getElementById("errorVistaPrevia");
    const btnCerrarVistaPrevia = document.getElementById("btnCerrarVistaPrevia");
    const btnEditarActaVistaPrevia = document.getElementById("btnEditarActaVistaPrevia");
    const btnEditarResolucionVistaPrevia = document.getElementById("btnEditarResolucionVistaPrevia");
    const btnConfirmarConclusionPdf = document.getElementById("btnConfirmarConclusionPdf");
    const avisoRevisionPdf = document.getElementById("avisoRevisionPdf");

    let urlVistaPrevia = null;
    let contenidoRevisado = null;
    let tokenRevision = null;
    let generandoVistaPrevia = false;
    let regresoVistaPrevia = "resolucion";

    if (!formParticipante ||
        !formAsistencia ||
        !formGuardarActa ||
        !formSolicitarPerito ||
        !formSuspender ||
        !formFinalizar) {

        return;
    }

    let actaModificada = false;
    let enviandoFormulario = false;

    function mostrarError(contenedor, mensaje) {

        contenedor.textContent = mensaje;
        contenedor.classList.remove("d-none");
    }

    function limpiarError(contenedor) {

        contenedor.textContent = "";
        contenedor.classList.add("d-none");
    }

    function formatearFecha(fecha) {

        if (!fecha || !fecha.includes("T")) {
            return fecha;
        }

        const partes = fecha.split("T");
        const fechaPartes = partes[0].split("-");

        if (fechaPartes.length !== 3) {
            return fecha;
        }

        const anio = fechaPartes[0];
        const mes = fechaPartes[1];
        const dia = fechaPartes[2];
        const hora = partes[1].substring(0, 5);

        return dia + "/" + mes + "/" + anio + " " + hora;
    }

    function formatearFechasAudiencia() {

        document.querySelectorAll(".fechaAudiencia")
            .forEach(function (elemento) {

                elemento.textContent = formatearFecha(
                    elemento.textContent.trim()
                );
            });
    }

    function limpiarFormularioParticipante() {

        formParticipante.reset();
        obligatorio.checked = true;
        btnGuardarParticipante.disabled = false;

        limpiarError(errorParticipante);
    }

    function validarParticipante() {

        limpiarError(errorParticipante);

        if (actaModificada) {

            mostrarError(
                errorParticipante,
                "Guarda primero los avances del acta."
            );

            return false;
        }

        if (!nombre.value.trim()) {

            mostrarError(
                errorParticipante,
                "El nombre es obligatorio."
            );

            return false;
        }

        if (!apellidoPaterno.value.trim()) {

            mostrarError(
                errorParticipante,
                "El apellido paterno es obligatorio."
            );

            return false;
        }

        if (nombre.value.length > 50 ||
            apellidoPaterno.value.length > 50 ||
            apellidoMaterno.value.length > 50) {

            mostrarError(
                errorParticipante,
                "Los nombres y apellidos no pueden superar los 50 caracteres."
            );

            return false;
        }

        const rolesPermitidos = [
            "REP_LEGAL",
            "PERITO",
            "TESTIGO",
            "OTRO"
        ];

        if (!rolesPermitidos.includes(rolParticipante.value)) {

            mostrarError(
                errorParticipante,
                "Selecciona un rol válido."
            );

            return false;
        }

        return true;
    }

    modalParticipante.addEventListener(
        "show.bs.modal",
        function () {

            limpiarFormularioParticipante();
        }
    );

    formParticipante.addEventListener(
        "submit",
        function (evento) {

            if (enviandoFormulario || !validarParticipante()) {

                evento.preventDefault();
                return;
            }

            enviandoFormulario = true;
            btnGuardarParticipante.disabled = true;
        }
    );

    function actualizarMotivoAusencia() {

        if (asistencia.value === "false") {

            contenedorMotivoAusencia.classList.remove("d-none");
            motivoAusencia.required = true;

        } else {

            contenedorMotivoAusencia.classList.add("d-none");
            motivoAusencia.required = false;
            motivoAusencia.value = "";
        }
    }

    function cargarDatosAsistencia(fila) {

        limpiarError(errorAsistencia);

        btnGuardarAsistencia.disabled = false;

        idParticipanteAsistencia.value =
            fila.dataset.idParticipante || "";

        nombreParticipanteAsistencia.textContent =
            fila.dataset.nombre || "";

        asistencia.value =
            fila.dataset.asistencia || "";

        motivoAusencia.value =
            fila.dataset.motivo || "";

        actualizarMotivoAusencia();
    }

    function validarAsistencia() {

        limpiarError(errorAsistencia);

        if (actaModificada) {

            mostrarError(
                errorAsistencia,
                "Guarda primero los avances del acta."
            );

            return false;
        }

        if (!idParticipanteAsistencia.value ||
            Number(idParticipanteAsistencia.value) <= 0) {

            mostrarError(
                errorAsistencia,
                "El participante no es válido."
            );

            return false;
        }

        if (asistencia.value !== "true" &&
            asistencia.value !== "false") {

            mostrarError(
                errorAsistencia,
                "Selecciona la asistencia del participante."
            );

            return false;
        }

        if (asistencia.value === "false" &&
            !motivoAusencia.value.trim()) {

            mostrarError(
                errorAsistencia,
                "El motivo de ausencia es obligatorio."
            );

            return false;
        }

        if (motivoAusencia.value.length > 500) {

            mostrarError(
                errorAsistencia,
                "El motivo de ausencia no puede superar los 500 caracteres."
            );

            return false;
        }

        return true;
    }

    document.querySelectorAll(".btnAsistencia")
        .forEach(function (boton) {

            boton.addEventListener("click", function () {

                const fila = boton.closest(".filaParticipante");

                if (fila) {
                    cargarDatosAsistencia(fila);
                }
            });
        });

    asistencia.addEventListener("change", function () {

        actualizarMotivoAusencia();
        limpiarError(errorAsistencia);
    });

    formAsistencia.addEventListener(
        "submit",
        function (evento) {

            if (enviandoFormulario || !validarAsistencia()) {

                evento.preventDefault();
                return;
            }

            enviandoFormulario = true;
            btnGuardarAsistencia.disabled = true;
        }
    );

    const editor = document.getElementById("editorActa");
    const barra = document.getElementById("barraHerramientasActa");
    const estadoGuardado = document.getElementById("estadoGuardadoActa");

    const marcaHTML = "<!--ACTA_HTML_V1-->";

    let seleccion = null;
    let guardando = null;

    function contenidoSeguro(html) {

        const documento = new DOMParser()
            .parseFromString(html, "text/html");

        const resultado = document.createDocumentFragment();

        const etiquetas = new Set([
            "P",
            "DIV",
            "BR",
            "SPAN",
            "B",
            "STRONG",
            "I",
            "EM",
            "U",
            "S",
            "STRIKE",
            "FONT",
            "UL",
            "OL",
            "LI"
        ]);

        const fuentes = [
            "Arial",
            "Georgia",
            "Times New Roman",
            "Verdana",
            "Calibri"
        ];

        function copiar(nodo, destino) {

            if (nodo.nodeType === Node.TEXT_NODE) {

                destino.append(
                    document.createTextNode(nodo.textContent)
                );

                return;
            }

            if (nodo.nodeType !== Node.ELEMENT_NODE) {
                return;
            }

            if ([
                "SCRIPT",
                "STYLE",
                "IFRAME",
                "OBJECT",
                "SVG",
                "MATH",
                "TEMPLATE"
            ].includes(nodo.tagName)) {

                return;
            }

            let elemento = destino;

            if (etiquetas.has(nodo.tagName)) {

                elemento = document.createElement(
                    nodo.tagName.toLowerCase()
                );

                for (const propiedad of [
                    "color",
                    "backgroundColor"
                ]) {

                    const valor = nodo.style[propiedad];

                    if (/^(#[0-9a-f]{3,8}|rgba?\([0-9., %]+\))$/i.test(valor)) {

                        elemento.style[propiedad] = valor;
                    }
                }

                const fuente = nodo.style.fontFamily
                    .replace(/["']/g, "");

                if (fuentes.includes(fuente)) {

                    elemento.style.fontFamily = fuente;
                }

                if (/^(\d{1,2}(px|pt)|xx-small|x-small|small|medium|large|x-large|xx-large|xxx-large)$/.test(nodo.style.fontSize)) {

                    elemento.style.fontSize =
                        nodo.style.fontSize;
                }

                if ([
                    "left",
                    "center",
                    "right",
                    "justify"
                ].includes(nodo.style.textAlign)) {

                    elemento.style.textAlign =
                        nodo.style.textAlign;
                }

                if ([
                    "bold",
                    "normal",
                    "700",
                    "400"
                ].includes(nodo.style.fontWeight)) {

                    elemento.style.fontWeight =
                        nodo.style.fontWeight;
                }

                if ([
                    "italic",
                    "normal"
                ].includes(nodo.style.fontStyle)) {

                    elemento.style.fontStyle =
                        nodo.style.fontStyle;
                }

                if (/^(underline|line-through)( (underline|line-through))?$/.test(nodo.style.textDecorationLine)) {

                    elemento.style.textDecorationLine =
                        nodo.style.textDecorationLine;
                }

                if (nodo.tagName === "FONT") {

                    const face = nodo.getAttribute("face");
                    const size = nodo.getAttribute("size");
                    const color = nodo.getAttribute("color") || "";

                    if (fuentes.includes(face)) {

                        elemento.setAttribute("face", face);
                    }

                    if (/^[1-7]$/.test(size || "")) {

                        elemento.setAttribute("size", size);
                    }

                    if (/^#[0-9a-f]{6}$/i.test(color)) {

                        elemento.setAttribute("color", color);
                    }
                }

                const align = nodo.getAttribute("align");

                if ([
                    "left",
                    "center",
                    "right",
                    "justify"
                ].includes(align)) {

                    elemento.setAttribute("align", align);
                }

                destino.append(elemento);
            }

            nodo.childNodes.forEach(
                hijo => copiar(hijo, elemento)
            );
        }

        documento.body.childNodes.forEach(
            nodo => copiar(nodo, resultado)
        );

        return resultado;
    }

    function agregarTexto(titulo, texto) {

        if (!texto.trim()) {
            return;
        }

        const parrafo = document.createElement("p");
        const encabezado = document.createElement("strong");

        encabezado.textContent = titulo;

        parrafo.append(
            encabezado,
            document.createElement("br"),
            document.createTextNode(texto)
        );

        editor.append(parrafo);
    }

    if (actaAudiencia.value.startsWith(marcaHTML)) {

        editor.append(
            contenidoSeguro(
                actaAudiencia.value.slice(marcaHTML.length)
            )
        );

    } else {

        agregarTexto(
            "Declaración del demandante",
            declaracionDemandante.value
        );

        agregarTexto(
            "Declaración del demandado",
            declaracionDemandado.value
        );

        agregarTexto(
            "Declaraciones de representantes",
            declaracionRepresentantes.value
        );

        agregarTexto(
            "Desarrollo de la audiencia",
            actaAudiencia.value
        );

        actaModificada = Boolean(
            editor.textContent.trim()
        );
    }

    function actualizarContadorActa() {

        contadorActa.textContent =
            actaAudiencia.value.length + " / 100000";
    }

    function sincronizarActa() {

        const temporal = document.createElement("div");

        temporal.append(
            contenidoSeguro(editor.innerHTML)
        );

        actaAudiencia.value = marcaHTML +
            (temporal.textContent.trim()
                ? temporal.innerHTML
                : "");

        actualizarContadorActa();
    }

    function cambioActa() {

        sincronizarActa();

        actaModificada = true;
        limpiarVistaPrevia();

        limpiarError(errorActa);

        estadoGuardado.textContent =
            "Cambios pendientes de guardar";
    }

    document.addEventListener(
        "selectionchange",
        function () {

            const actual = window.getSelection();

            if (actual.rangeCount &&
                editor.contains(actual.anchorNode) &&
                editor.contains(actual.focusNode)) {

                seleccion = actual
                    .getRangeAt(0)
                    .cloneRange();
            }
        }
    );

    function aplicarFormato(comando, valor = null) {

        editor.focus();

        if (seleccion &&
            editor.contains(seleccion.commonAncestorContainer)) {

            const actual = window.getSelection();

            actual.removeAllRanges();
            actual.addRange(seleccion);
        }

        document.execCommand(
            comando,
            false,
            valor
        );

        cambioActa();
    }

    barra.querySelectorAll("[data-comando]")
        .forEach(boton => {

            boton.addEventListener(
                "mousedown",
                evento => evento.preventDefault()
            );

            boton.addEventListener(
                "click",
                () => aplicarFormato(boton.dataset.comando)
            );
        });

    [
        ["fuenteActa", "fontName"],
        ["tamanoActa", "fontSize"],
        ["colorTextoActa", "foreColor"],
        ["colorFondoActa", "hiliteColor"]

    ].forEach(([id, comando]) => {

        document.getElementById(id)
            .addEventListener(
                "change",
                evento => aplicarFormato(
                    comando,
                    evento.target.value
                )
            );
    });

    editor.addEventListener(
        "input",
        cambioActa
    );

    editor.addEventListener(
        "paste",
        evento => {

            evento.preventDefault();

            document.execCommand(
                "insertText",
                false,
                evento.clipboardData.getData("text/plain")
            );

            cambioActa();
        }
    );

    editor.addEventListener(
        "drop",
        evento => evento.preventDefault()
    );

    sincronizarActa();

    estadoGuardado.textContent =
        actaModificada
            ? "Cambios pendientes de guardar"
            : "Sin cambios pendientes";

    function validarActa() {

        sincronizarActa();

        limpiarError(errorActa);

        if (actaAudiencia.value.length > 100000) {

            mostrarError(
                errorActa,
                "El acta supera el límite de caracteres con formato."
            );

            return false;
        }

        return true;
    }

    async function guardarActa() {

        if (guardando) {
            return guardando;
        }

        if (!actaModificada) {
            return true;
        }

        if (!validarActa()) {
            return false;
        }

        const enviado = actaAudiencia.value;

        const datos = new URLSearchParams(
            new FormData(formGuardarActa)
        );

        datos.set(
            "accion",
            "guardarActaAutomaticamente"
        );

        btnGuardarActa.disabled = true;

        estadoGuardado.textContent =
            "Guardando cambios...";

        guardando = (async function () {

            try {

                const respuesta = await fetch(
                    formGuardarActa.action,
                    {
                        method: "POST",
                        body: datos,
                        credentials: "same-origin",
                        redirect: "error",

                        headers: {
                            "Accept": "application/json"
                        }
                    }
                );

                if (!respuesta.ok ||
                    !(respuesta.headers.get("content-type") || "")
                        .includes("application/json")) {

                    throw new Error(
                        "Guardado no confirmado"
                    );
                }

                const resultado = await respuesta.json();

                if (resultado.guardado !== true) {

                    throw new Error(
                        "Guardado no confirmado"
                    );
                }

                actaModificada =
                    actaAudiencia.value !== enviado;

                estadoGuardado.textContent =
                    actaModificada
                        ? "Cambios pendientes de guardar"
                        : "Todos los cambios guardados · " +
                        new Date().toLocaleTimeString("es-MX");

                return !actaModificada;

            } catch (error) {

                estadoGuardado.textContent =
                    "No se pudieron guardar los cambios. Reintentando...";

                return false;

            } finally {

                btnGuardarActa.disabled = false;
                guardando = null;
            }

        })();

        return guardando;
    }

    formGuardarActa.addEventListener(
        "submit",
        function (evento) {

            evento.preventDefault();

            if (!enviandoFormulario) {
                guardarActa();
            }
        }
    );

    setInterval(function () {

        if (!enviandoFormulario && actaModificada) {

            guardarActa();
        }

    }, 30000);

    function validarSolicitudPerito() {

        limpiarError(errorSolicitudPerito);

        if (actaModificada) {

            mostrarError(
                errorSolicitudPerito,
                "Guarda primero los avances del acta."
            );

            return false;
        }

        if (btnSolicitarPerito.disabled) {

            mostrarError(
                errorSolicitudPerito,
                "Ya existe una solicitud de perito activa."
            );

            return false;
        }

        return true;
    }

    modalSolicitarPerito.addEventListener(
        "show.bs.modal",
        async function () {

            limpiarError(errorSolicitudPerito);

            btnConfirmarSolicitudPerito.disabled = true;

            if (actaModificada) {
                await guardarActa();
            }

            btnConfirmarSolicitudPerito.disabled =
                !validarSolicitudPerito();
        }
    );

    formSolicitarPerito.addEventListener(
        "submit",
        function (evento) {

            if (enviandoFormulario ||
                !validarSolicitudPerito()) {

                evento.preventDefault();
                return;
            }

            enviandoFormulario = true;

            btnConfirmarSolicitudPerito.disabled = true;
        }
    );

    function validarSuspension(validarMotivo = true) {

        limpiarError(errorSuspension);

        if (actaModificada) {

            mostrarError(
                errorSuspension,
                "Guarda primero los avances del acta."
            );

            return false;
        }

        if (btnSuspender.dataset.pendientes === "true") {

            mostrarError(
                errorSuspension,
                "Debes registrar todas las asistencias antes de suspender."
            );

            return false;
        }

        if (btnSuspender.dataset.ausencias !== "true") {

            mostrarError(
                errorSuspension,
                "No existen participantes obligatorios ausentes."
            );

            return false;
        }

        if (validarMotivo) {

            if (!motivoSuspension.value.trim()) {

                mostrarError(
                    errorSuspension,
                    "El motivo de suspensión es obligatorio."
                );

                return false;
            }

            if (motivoSuspension.value.length > 16000) {

                mostrarError(
                    errorSuspension,
                    "El motivo de suspensión supera el límite de caracteres."
                );

                return false;
            }
        }

        return true;
    }

    modalSuspender.addEventListener(
        "show.bs.modal",
        async function () {

            formSuspender.reset();

            limpiarError(errorSuspension);

            btnConfirmarSuspension.disabled = true;

            if (actaModificada) {
                await guardarActa();
            }

            btnConfirmarSuspension.disabled =
                !validarSuspension(false);
        }
    );

    motivoSuspension.addEventListener(
        "input",
        function () {

            btnConfirmarSuspension.disabled =
                !validarSuspension(false);
        }
    );

    formSuspender.addEventListener(
        "submit",
        function (evento) {

            if (enviandoFormulario ||
                !validarSuspension()) {

                evento.preventDefault();
                return;
            }

            enviandoFormulario = true;

            btnConfirmarSuspension.disabled = true;
        }
    );

    function actualizarContadorResolucion() {

        contadorResolucion.textContent =
            resolucion.value.length + " / 16000";
    }

    function actualizarTipoFinalizacion() {

        const concluir = concluirDemanda.checked;

        contenedorResolucion.classList.toggle(
            "d-none",
            !concluir
        );

        sentido.required = concluir;
        resolucion.required = concluir;

        sentido.disabled = !concluir;
        resolucion.disabled = !concluir;

        if (concluir) {

            accionFinalizacion.value =
                "concluirDemanda";

            btnConfirmarFinalizacion.textContent =
                "Concluir demanda";

        } else {

            accionFinalizacion.value =
                "finalizarAudiencia";

            btnConfirmarFinalizacion.textContent =
                "Finalizar audiencia";
        }

        limpiarError(errorFinalizacion);
    }

    function validarFinalizacion(validarResolucion = true) {

        limpiarError(errorFinalizacion);

        if (actaModificada) {

            mostrarError(
                errorFinalizacion,
                "Guarda primero los avances del acta."
            );

            return false;
        }

        if (btnFinalizar.dataset.pendientes === "true") {

            mostrarError(
                errorFinalizacion,
                "Debes registrar todas las asistencias antes de finalizar."
            );

            return false;
        }

        if (btnFinalizar.dataset.ausencias === "true") {

            mostrarError(
                errorFinalizacion,
                "Existen participantes obligatorios ausentes."
            );

            return false;
        }

        if (!editor.textContent.trim()) {

            mostrarError(
                errorFinalizacion,
                "Debes guardar el acta antes de finalizar."
            );

            return false;
        }

        if (concluirDemanda.checked && validarResolucion) {

            const sentidosPermitidos = [
                "FAVOR_DEMANDANTE",
                "FAVOR_DEMANDADO",
                "ACUERDO_PARTES"
            ];

            if (!sentidosPermitidos.includes(sentido.value)) {

                mostrarError(
                    errorFinalizacion,
                    "Selecciona el sentido de la resolución."
                );

                return false;
            }

            if (!resolucion.value.trim()) {

                mostrarError(
                    errorFinalizacion,
                    "Debes redactar la resolución definitiva."
                );

                return false;
            }

            if (resolucion.value.length > 16000) {

                mostrarError(
                    errorFinalizacion,
                    "La resolución supera el límite de caracteres."
                );

                return false;
            }
        }

        return true;
    }

    function obtenerContenidoRevision() {
        sincronizarActa();
        return JSON.stringify({
            acta: actaAudiencia.value,
            sentido: sentido.value,
            resolucion: resolucion.value.trim()
        });
    }

    function vistaPreviaVigente() {
        return contenidoRevisado !== null && tokenRevision !== null &&
            !actaModificada && contenidoRevisado === obtenerContenidoRevision();
    }

    function limpiarVistaPrevia() {
        visorVistaPreviaPdf.removeAttribute("src");
        visorVistaPreviaPdf.classList.add("d-none");
        if (urlVistaPrevia) URL.revokeObjectURL(urlVistaPrevia);
        urlVistaPrevia = null;
        contenidoRevisado = null;
        tokenRevision = null;
        btnConfirmarConclusionPdf.disabled = true;
        limpiarError(errorVistaPrevia);
    }

    function actualizarBotonesFinalizacion() {
        const valido = validarFinalizacion(false);
        const concluir = concluirDemanda.checked;
        const completa = ["FAVOR_DEMANDANTE", "FAVOR_DEMANDADO", "ACUERDO_PARTES"].includes(sentido.value) &&
            Boolean(resolucion.value.trim()) && resolucion.value.length <= 16000;
        const vigente = vistaPreviaVigente();
        btnVistaPreviaPdf.disabled = !valido || !concluir || !completa || generandoVistaPrevia;
        btnConfirmarFinalizacion.disabled = !valido || generandoVistaPrevia || enviandoFormulario || Boolean(guardando) || (concluir && !completa);
        avisoRevisionPdf.classList.add("d-none");
        estadoVistaPrevia.textContent = vigente ? "Vista previa generada correctamente." :
            completa ? "Puedes consultar la vista previa de manera opcional." : "Completa la resolución para generar la vista previa.";
    }

    function cambiarModal(origen, destino) {
        return new Promise(resolve => {
            origen.addEventListener("hidden.bs.modal", function () {
                bootstrap.Modal.getOrCreateInstance(destino).show();
                resolve();
            }, { once: true });
            bootstrap.Modal.getOrCreateInstance(origen).hide();
        });
    }

    async function generarVistaPreviaPdf() {
        if (generandoVistaPrevia || enviandoFormulario || !concluirDemanda.checked) return;
        generandoVistaPrevia = true;
        btnVistaPreviaPdf.disabled = true;
        btnConfirmarFinalizacion.disabled = true;
        limpiarVistaPrevia();
        try {
            if ((actaModificada || guardando) && !await guardarActa()) {
                mostrarError(errorFinalizacion, "No fue posible guardar el acta.");
                return;
            }
            if (!validarFinalizacion()) return;
            const contenidoSolicitado = obtenerContenidoRevision();
            const datos = new URLSearchParams(new FormData(formFinalizar));
            datos.set("accion", "vistaPreviaPdf");
            datos.delete("tokenRevisionPdf");
            regresoVistaPrevia = "resolucion";
            cargandoVistaPrevia.classList.remove("d-none");
            await cambiarModal(modalFinalizar, modalVistaPreviaPdf);
            const respuesta = await fetch(formFinalizar.action, {
                method: "POST", body: datos, credentials: "same-origin", redirect: "error",
                headers: { "Accept": "application/pdf" }
            });
            if (!respuesta.ok || !(respuesta.headers.get("content-type") || "").includes("application/pdf")) {
                throw new Error("No fue posible generar la vista previa.");
            }
            const token = respuesta.headers.get("X-Revision-Pdf");
            const archivo = await respuesta.blob();
            if (!token || !archivo.size || contenidoSolicitado !== obtenerContenidoRevision() || actaModificada) {
                throw new Error("La revisión no es válida.");
            }
            urlVistaPrevia = URL.createObjectURL(archivo);
            visorVistaPreviaPdf.src = urlVistaPrevia;
            visorVistaPreviaPdf.classList.remove("d-none");
            contenidoRevisado = contenidoSolicitado;
            tokenRevision = token;
            btnConfirmarConclusionPdf.disabled = false;
        } catch (error) {
            limpiarVistaPrevia();
            mostrarError(errorVistaPrevia, "No fue posible generar el documento. Intenta nuevamente.");
        } finally {
            generandoVistaPrevia = false;
            cargandoVistaPrevia.classList.add("d-none");
            actualizarBotonesFinalizacion();
        }
    }

    function invalidarRevision() {
        limpiarVistaPrevia();
        actualizarBotonesFinalizacion();
    }

    [soloAudiencia, concluirDemanda].forEach(campo => campo.addEventListener("change", function () {
        actualizarTipoFinalizacion();
        invalidarRevision();
    }));
    resolucion.addEventListener("input", function () {
        actualizarContadorResolucion();
        invalidarRevision();
    });
    sentido.addEventListener("change", invalidarRevision);
    btnVistaPreviaPdf.addEventListener("click", generarVistaPreviaPdf);

    function cerrarVistaPrevia(destino, invalidar) {
        if (generandoVistaPrevia) return;
        if (invalidar) limpiarVistaPrevia();
        regresoVistaPrevia = destino;
        bootstrap.Modal.getOrCreateInstance(modalVistaPreviaPdf).hide();
    }

    btnCerrarVistaPrevia.addEventListener("click", () => cerrarVistaPrevia("resolucion", false));
    btnEditarResolucionVistaPrevia.addEventListener("click", () => cerrarVistaPrevia("resolucion", true));
    btnEditarActaVistaPrevia.addEventListener("click", () => cerrarVistaPrevia("acta", true));
    modalVistaPreviaPdf.addEventListener("hide.bs.modal", function (evento) {
        if (generandoVistaPrevia) evento.preventDefault();
    });
    modalVistaPreviaPdf.addEventListener("hidden.bs.modal", function () {
        if (regresoVistaPrevia === "acta") {
            editor.scrollIntoView({ behavior: "smooth", block: "center" });
            editor.focus();
        } else {
            bootstrap.Modal.getOrCreateInstance(modalFinalizar).show();
        }
    });
    btnConfirmarConclusionPdf.addEventListener("click", function () {
        if (enviandoFormulario || generandoVistaPrevia) return;
        if (!validarFinalizacion()) {
            mostrarError(errorVistaPrevia, "Revisa los datos de finalización.");
            btnConfirmarConclusionPdf.disabled = true;
            return;
        }
        if (window.confirm("¿Confirmas la conclusión definitiva de la demanda?")) formFinalizar.requestSubmit();
    });
    modalFinalizar.addEventListener("show.bs.modal", async function () {
        actualizarTipoFinalizacion();
        actualizarContadorResolucion();
        btnConfirmarFinalizacion.disabled = true;
        btnVistaPreviaPdf.disabled = true;
        if (actaModificada || guardando) await guardarActa();
        if (!vistaPreviaVigente()) limpiarVistaPrevia();
        actualizarBotonesFinalizacion();
    });
    formFinalizar.addEventListener("submit", async function (evento) {
        if (enviandoFormulario || generandoVistaPrevia || !validarFinalizacion()) {
            evento.preventDefault();
            return;
        }
        if (concluirDemanda.checked) evento.preventDefault();
        enviandoFormulario = true;
        btnConfirmarFinalizacion.disabled = true;
        btnConfirmarConclusionPdf.disabled = true;
        btnVistaPreviaPdf.disabled = true;
        if (!concluirDemanda.checked) return;

        let concluida = false;
        const destino = new URL(formFinalizar.action);
        destino.pathname = destino.pathname.replace(/\/desarrollo\/?$/, "/mis-audiencias");
        destino.search = "";
        try {
            const datos = new URLSearchParams(new FormData(formFinalizar));
            datos.set("accion", "concluirDemanda");
            const respuesta = await fetch(formFinalizar.action, {
                method: "POST", body: datos, credentials: "same-origin", redirect: "error",
                headers: { "Accept": "application/pdf" }
            });
            if (respuesta.status === 400 && (respuesta.headers.get("content-type") || "").includes("text/plain")) {
                throw new Error(await respuesta.text());
            }
            if (!respuesta.ok || !(respuesta.headers.get("content-type") || "").includes("application/pdf")) {
                throw new Error("No se pudo confirmar la conclusión. Consulta Mis audiencias o Historial antes de reintentar.");
            }
            concluida = true;
            const pdf = await respuesta.blob();
            if (!pdf.size) throw new Error("El PDF está vacío.");
            const url = URL.createObjectURL(pdf);
            const enlace = document.createElement("a");
            enlace.href = url;
            enlace.download = "Expediente-" + datos.get("idAudiencia") + ".pdf";
            document.body.appendChild(enlace);
            enlace.click();
            enlace.remove();
            setTimeout(() => URL.revokeObjectURL(url), 30000);
            window.location.replace(destino.href);
        } catch (error) {
            if (concluida) {
                window.alert("La demanda se concluyó. Puedes descargar el PDF desde Historial.");
                window.location.replace(destino.href);
                return;
            }
            enviandoFormulario = false;
            mostrarError(errorFinalizacion, error.message);
            if (modalVistaPreviaPdf.classList.contains("show")) mostrarError(errorVistaPrevia, error.message);
            actualizarBotonesFinalizacion();
        }
    });

    window.addEventListener("pagehide", function () {
        limpiarVistaPrevia();
    });

    window.addEventListener(
        "beforeunload",
        function (evento) {

            if (actaModificada && !enviandoFormulario) {

                evento.preventDefault();
                evento.returnValue = "";
            }
        }
    );

    formatearFechasAudiencia();

    actualizarContadorActa();

    actualizarMotivoAusencia();

    actualizarTipoFinalizacion();

    actualizarContadorResolucion();
    actualizarBotonesFinalizacion();

});
