/*
 * JavaScript común a todas las pantallas (INTEGRADORES). Lo carga layout.tag después de Bootstrap.
 * Todo es una mejora: las pantallas funcionan igual sin JavaScript y el servidor siempre vuelve a validar.
 *
 * Lo que ofrece a los módulos:
 *   SIJ.confirmar(mensaje)      → Promise<boolean> con la ventana de confirmación del sistema
 *   SIJ.encabezadosCsrf()        → { 'X-CSRF-TOKEN': '...' } para usar en fetch con POST
 *   <form data-confirmar="¿...?">  pide confirmación antes de enviar (lo usa <n:confirmar>)
 *   <select data-autoenvio>        envía su formulario al cambiar (filtros)
 *   <input type="file" data-max-mb="5">  avisa si el archivo pasa del tamaño (lo usa <n:archivo>)
 *   <button data-ver-contrasena="id">    muestra u oculta la contraseña (lo usa <n:contrasena>)
 *   <a data-regresar href="...">          regresa conservando los filtros si se viene de esa pantalla (<n:regresar>)
 */
window.SIJ = (function () {

    // ---------- Ventana de confirmación (modal #sijConfirmar del layout) ----------
    function confirmar(mensaje) {
        var ventana = document.getElementById('sijConfirmar');
        if (!ventana || !window.bootstrap) {
            return Promise.resolve(window.confirm(mensaje));
        }
        return new Promise(function (resolver) {
            var aceptado = false;
            var modal = bootstrap.Modal.getOrCreateInstance(ventana);
            ventana.querySelector('[data-mensaje]').textContent = mensaje;
            var botonAceptar = ventana.querySelector('[data-aceptar]');

            var alAceptar = function () {
                aceptado = true;
                modal.hide();
            };
            var alCerrar = function () {
                botonAceptar.removeEventListener('click', alAceptar);
                ventana.removeEventListener('hidden.bs.modal', alCerrar);
                resolver(aceptado);
            };
            botonAceptar.addEventListener('click', alAceptar);
            ventana.addEventListener('hidden.bs.modal', alCerrar);
            modal.show();
        });
    }

    // ---------- Token CSRF para fetch (lo pone el layout en <meta name="_csrf">) ----------
    function encabezadosCsrf() {
        var token = document.querySelector('meta[name="_csrf"]');
        var encabezado = document.querySelector('meta[name="_csrf_header"]');
        var resultado = {};
        if (token && encabezado) {
            resultado[encabezado.content] = token.content;
        }
        return resultado;
    }

    return {confirmar: confirmar, encabezadosCsrf: encabezadosCsrf};
})();

document.addEventListener('DOMContentLoaded', function () {

    // ---------- Avisos de éxito (<n:mensajes>): se ocultan solos a los 6 segundos ----------
    if (window.bootstrap) {
        document.querySelectorAll('.toast[data-sij-aviso]').forEach(function (aviso) {
            new bootstrap.Toast(aviso, {delay: 6000}).show();
        });
    }

    // ---------- Filtros: enviar el formulario al cambiar una lista ----------
    document.querySelectorAll('[data-autoenvio]').forEach(function (lista) {
        lista.addEventListener('change', function () {
            lista.form.submit();
        });
    });

    // ---------- Botón Regresar (<n:regresar>) ----------
    // Si la página anterior del navegador es la misma pantalla del botón (por ejemplo la lista con filtros
    // o en la página 3), se regresa con el historial para conservarlos. Si no, se abre la url del botón.
    document.querySelectorAll('a[data-regresar]').forEach(function (enlace) {
        enlace.addEventListener('click', function (evento) {
            if (!document.referrer || window.history.length < 2) {
                return;
            }
            var anterior = new URL(document.referrer);
            var destino = new URL(enlace.href);
            if (anterior.origin === destino.origin && anterior.pathname === destino.pathname) {
                evento.preventDefault();
                window.history.back();
            }
        });
    });

    // ---------- Al corregir un campo con error, se quita la marca roja ----------
    document.addEventListener('input', function (evento) {
        if (evento.target.classList) {
            evento.target.classList.remove('is-invalid');
        }
    });

    // ---------- Contraseñas: el ojo muestra u oculta lo escrito (<n:contrasena>) ----------
    document.querySelectorAll('[data-ver-contrasena]').forEach(function (boton) {
        var campo = document.getElementById(boton.dataset.verContrasena);
        if (!campo) {
            return;
        }
        boton.addEventListener('click', function () {
            var mostrar = campo.type === 'password';
            campo.type = mostrar ? 'text' : 'password';
            boton.setAttribute('aria-pressed', mostrar ? 'true' : 'false');
            boton.setAttribute('aria-label', mostrar ? 'Ocultar contraseña' : 'Mostrar contraseña');
            boton.querySelector('[data-icono-mostrar]').hidden = mostrar;
            boton.querySelector('[data-icono-ocultar]').hidden = !mostrar;
            campo.focus();
        });
        // Al enviar se vuelve a ocultar, para que el navegador no la guarde como texto en el historial del formulario
        if (campo.form) {
            campo.form.addEventListener('submit', function () {
                campo.type = 'password';
            });
        }
    });

    // ---------- Archivos: tamaño máximo (<n:archivo maxMb="5">) ----------
    document.querySelectorAll('input[type="file"][data-max-mb]').forEach(function (campo) {
        campo.addEventListener('change', function () {
            var maximo = parseFloat(campo.dataset.maxMb) * 1024 * 1024;
            var muyGrande = Array.from(campo.files).some(function (archivo) { return archivo.size > maximo; });
            var aviso = campo.parentElement.querySelector('[data-aviso-archivo]');
            campo.classList.toggle('is-invalid', muyGrande);
            if (aviso) {
                aviso.textContent = muyGrande ? 'El archivo supera el tamaño máximo de ' + campo.dataset.maxMb + ' MB' : '';
            }
            if (muyGrande) {
                campo.value = '';
            }
        });
    });

    // ---------- Envío de formularios POST ----------
    document.addEventListener('submit', function (evento) {
        var formulario = evento.target;
        if (evento.defaultPrevented || (formulario.method || '').toLowerCase() !== 'post') {
            return;
        }

        // 1. Confirmación (<n:confirmar> o data-confirmar="...")
        if (formulario.dataset.confirmar && !formulario.dataset.confirmado) {
            evento.preventDefault();
            var boton = evento.submitter;
            SIJ.confirmar(formulario.dataset.confirmar).then(function (aceptado) {
                if (aceptado) {
                    formulario.dataset.confirmado = 'si';
                    formulario.requestSubmit(boton || undefined);
                }
            });
            return;
        }

        // 2. Evitar enviar dos veces: se desactivan los botones después de enviar
        var botones = Array.from(formulario.querySelectorAll('[type="submit"]'));
        if (formulario.id) {
            // Botones fuera del formulario que lo envían con el atributo form="..."
            botones = botones.concat(Array.from(document.querySelectorAll('[form="' + formulario.id + '"]')));
        }
        setTimeout(function () {
            botones.forEach(function (b) { b.disabled = true; });
        }, 0);
    });
});
