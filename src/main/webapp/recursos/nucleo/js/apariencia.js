/*
 * Apariencia del sistema (WEB-INF/jsp/nucleo/admin/apariencia.jsp). INTEGRADORES.
 * Solo es la vista previa: los colores y las imágenes se guardan en el servidor al pulsar "Guardar cambios".
 * Los cálculos de color son los mismos que hace Apariencia.java (hover, claro y texto según el contraste).
 */
document.addEventListener('DOMContentLoaded', function () {
    var formulario = document.querySelector('[data-apariencia]');
    if (!formulario) {
        return;
    }
    var vista = document.querySelector('[data-vista-previa]');
    var primario = formulario.querySelector('[data-color="primario"]');
    var secundario = formulario.querySelector('[data-color="secundario"]');

    function componentes(color) {
        return [1, 3, 5].map(function (i) { return parseInt(color.substr(i, 2), 16); });
    }

    function mezclar(color, otro, proporcion) {
        var a = componentes(color);
        var b = componentes(otro);
        return '#' + a.map(function (v, i) {
            return Math.round(v + (b[i] - v) * proporcion).toString(16).padStart(2, '0');
        }).join('');
    }

    // Luminancia relativa (WCAG): por debajo de 0.4 el texto encima debe ser claro
    function esOscuro(color) {
        var c = componentes(color).map(function (v) {
            v = v / 255;
            return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
        });
        return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2] < 0.4;
    }

    function actualizar() {
        var p = primario.value;
        var s = secundario.value;
        var oscuro = esOscuro(p);
        vista.style.setProperty('--sij-primario', p);
        vista.style.setProperty('--sij-primario-hover', oscuro ? mezclar(p, '#ffffff', 0.12) : mezclar(p, '#000000', 0.15));
        vista.style.setProperty('--sij-primario-rgb', componentes(p).join(', '));
        vista.style.setProperty('--sij-acento', s);
        vista.style.setProperty('--sij-sobre-primario', oscuro ? '#ffffff' : '#1d1d1b');
        vista.style.setProperty('--sij-texto-menu', oscuro ? '#e9eee9' : '#1d1d1b');
        vista.style.setProperty('--sij-primario-legible', oscuro ? p : mezclar(p, '#000000', 0.6));
        formulario.querySelector('[data-valor="primario"]').textContent = p;
        formulario.querySelector('[data-valor="secundario"]').textContent = s;
    }

    primario.addEventListener('input', actualizar);
    secundario.addEventListener('input', actualizar);

    // Al elegir una imagen, se muestra en lugar de la actual (todavía no se sube)
    [['imagenMenu', 'menu'], ['imagenLogin', 'login'], ['imagenFavicon', 'favicon']].forEach(function (par) {
        var campo = formulario.querySelector('input[name="' + par[0] + '"]');
        if (!campo) {
            return;
        }
        campo.addEventListener('change', function () {
            if (!campo.files.length) {
                return;
            }
            var url = URL.createObjectURL(campo.files[0]);
            document.querySelectorAll('[data-vista-imagen="' + par[1] + '"]').forEach(function (img) {
                img.src = url;
            });
        });
    });

    // "Restaurar" pide confirmación con la ventana del sistema
    var restaurar = formulario.querySelector('[data-restaurar]');
    restaurar.addEventListener('click', function (evento) {
        if (restaurar.dataset.confirmado) {
            return;
        }
        evento.preventDefault();
        SIJ.confirmar('¿Restaurar los colores y las imágenes originales para todo el sistema?').then(function (aceptado) {
            if (aceptado) {
                restaurar.dataset.confirmado = 'si';
                formulario.requestSubmit(restaurar);
            }
        });
    });
});
