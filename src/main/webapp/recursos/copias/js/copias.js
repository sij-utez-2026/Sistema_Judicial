/*
 * JavaScript propio de Copias Certificadas (EQUIPO 5).
 *   <button data-imprimir>  abre la ventana de impresión del navegador (comprobante)
 */
(function () {
    'use strict';

    document.querySelectorAll('[data-imprimir]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            window.print();
        });
    });
})();
