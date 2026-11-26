/**
 * JavaScript para Oficialía de Partes - Poder Judicial del Estado de Morelos
 */

document.addEventListener("DOMContentLoaded", function () {
    initModals();
    initLiveSearch();
    initActionButtons();
    initLogoPreview();
    initRegistroDemanda();
});

/* =========================================================
   GESTIÓN DE MODALES
   ========================================================= */
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.add("active");
        document.body.style.overflow = "hidden";
        const firstInput = modal.querySelector("input:not([type=hidden]):not([readonly]), textarea, select");
        if (firstInput) {
            setTimeout(() => firstInput.focus(), 80);
        }
    }
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.remove("active");
        document.body.style.overflow = "";
    }
}

function initModals() {
    document.querySelectorAll("[data-open-modal]").forEach(btn => {
        btn.addEventListener("click", function () {
            openModal(this.dataset.openModal);
        });
    });

    document.querySelectorAll("[data-close-modal], .ofi-modal-close").forEach(btn => {
        btn.addEventListener("click", function () {
            const backdrop = this.closest(".ofi-modal-backdrop");
            if (backdrop) {
                closeModal(backdrop.id);
            }
        });
    });

    document.querySelectorAll(".ofi-modal-backdrop").forEach(backdrop => {
        backdrop.addEventListener("click", function (e) {
            if (e.target === this) {
                closeModal(this.id);
            }
        });
    });

    document.addEventListener("keydown", function (e) {
        if (e.key === "Escape") {
            document.querySelectorAll(".ofi-modal-backdrop.active").forEach(modal => {
                closeModal(modal.id);
            });
        }
    });
}

/* =========================================================
   BÚSQUEDA EN TIEMPO REAL EN TABLAS
   ========================================================= */
function initLiveSearch() {
    const searchInputs = document.querySelectorAll(".search-input");
    searchInputs.forEach(input => {
        input.addEventListener("input", function () {
            const query = this.value.toLowerCase().trim();
            const container = this.closest(".sij-tarjeta");
            if (!container) return;
            const table = container.querySelector(".sij-tabla");
            if (!table) return;

            const rows = table.querySelectorAll("tbody tr[data-fila]");
            let visibleCount = 0;

            rows.forEach(row => {
                const text = row.textContent.toLowerCase();
                if (text.includes(query)) {
                    row.style.display = "";
                    visibleCount++;
                } else {
                    row.style.display = "none";
                }
            });

            const counterBadge = container.querySelector(".table-records-badge");
            if (counterBadge) {
                counterBadge.textContent = `${visibleCount} registro${visibleCount === 1 ? "" : "s"}`;
            }

            const footerBadge = container.querySelector(".table-footer");
            if (footerBadge) {
                footerBadge.textContent = `Mostrando ${visibleCount} de ${rows.length} registros`;
            }
        });
    });
}

/* =========================================================
   BOTONES DE EDICIÓN, ELIMINACIÓN Y ASIGNACIÓN DE ADMIN
   ========================================================= */
function initActionButtons() {
    // Distritos
    document.querySelectorAll("[data-editar-distrito]").forEach(btn => {
        btn.addEventListener("click", function () {
            const { clave, nombre, cabecera } = this.dataset;
            document.getElementById("edit-distrito-clave-hidden").value = clave || "";
            document.getElementById("edit-distrito-clave-display").value = clave || "";
            document.getElementById("edit-distrito-nombre").value = nombre || "";
            const cab = document.getElementById("edit-distrito-cabecera");
            if (cab) cab.value = cabecera || "";
            openModal("modalEditarDistrito");
        });
    });

    document.querySelectorAll("[data-eliminar-distrito]").forEach(btn => {
        btn.addEventListener("click", function () {
            const { clave, nombre } = this.dataset;
            document.getElementById("delete-distrito-clave").value = clave || "";
            document.getElementById("delete-distrito-nombre").textContent = `${clave} - ${nombre}`;
            openModal("modalEliminarDistrito");
        });
    });

    // Juzgados
    document.querySelectorAll("[data-editar-juzgado]").forEach(btn => {
        btn.addEventListener("click", function () {
            const { clave, nombre, clavedistrito } = this.dataset;
            document.getElementById("edit-juzgado-clave-hidden").value = clave || "";
            document.getElementById("edit-juzgado-clave-display").value = clave || "";
            document.getElementById("edit-juzgado-nombre").value = nombre || "";
            document.getElementById("edit-juzgado-distrito").value = clavedistrito || "";
            openModal("modalEditarJuzgado");
        });
    });

    document.querySelectorAll("[data-eliminar-juzgado]").forEach(btn => {
        btn.addEventListener("click", function () {
            const { clave, nombre } = this.dataset;
            document.getElementById("delete-juzgado-clave").value = clave || "";
            document.getElementById("delete-juzgado-nombre").textContent = `${clave} - ${nombre}`;
            openModal("modalEliminarJuzgado");
        });
    });

    // Oficialías
    document.querySelectorAll("[data-editar-oficialia]").forEach(btn => {
        btn.addEventListener("click", function () {
            const { clave, nombre, clavejuzgado } = this.dataset;
            document.getElementById("edit-oficialia-clave-hidden").value = clave || "";
            document.getElementById("edit-oficialia-clave-display").value = clave || "";
            document.getElementById("edit-oficialia-nombre").value = nombre || "";
            document.getElementById("edit-oficialia-juzgado").value = clavejuzgado || "";
            openModal("modalEditarOficialia");
        });
    });

    document.querySelectorAll("[data-asignar-admin]").forEach(btn => {
        btn.addEventListener("click", function () {
            const { clave, nombre, admin } = this.dataset;
            document.getElementById("assign-oficialia-clave").value = clave || "";
            document.getElementById("assign-oficialia-nombre").textContent = `${clave} - ${nombre}`;
            const actualEl = document.getElementById("assign-admin-actual");
            if (actualEl) {
                actualEl.textContent = admin ? `Administrador actual: ${admin}` : "Sin administrador asignado";
            }
            openModal("modalAsignarAdmin");
        });
    });

    document.querySelectorAll("[data-eliminar-oficialia]").forEach(btn => {
        btn.addEventListener("click", function () {
            const { clave, nombre } = this.dataset;
            document.getElementById("delete-oficialia-clave").value = clave || "";
            document.getElementById("delete-oficialia-nombre").textContent = `${clave} - ${nombre}`;
            openModal("modalEliminarOficialia");
        });
    });

    // Materias
    document.querySelectorAll("[data-editar-materia]").forEach(btn => {
        btn.addEventListener("click", function () {
            const { clave, nombre, descripcion } = this.dataset;
            document.getElementById("edit-materia-clave-hidden").value = clave || "";
            document.getElementById("edit-materia-clave-display").value = clave || "";
            document.getElementById("edit-materia-nombre").value = nombre || "";
            document.getElementById("edit-materia-desc").value = descripcion || "";
            openModal("modalEditarMateria");
        });
    });

    document.querySelectorAll("[data-eliminar-materia]").forEach(btn => {
        btn.addEventListener("click", function () {
            const { clave, nombre } = this.dataset;
            document.getElementById("delete-materia-clave").value = clave || "";
            document.getElementById("delete-materia-nombre").textContent = `${clave} - ${nombre}`;
            openModal("modalEliminarMateria");
        });
    });
}

/* =========================================================
   VISTA PREVIA DE LOGOTIPO EN PERSONALIZACIÓN
   ========================================================= */
function initLogoPreview() {
    const fileInput = document.getElementById("input-logo-file");
    const nombreEl = document.getElementById("nombre-archivo-logo");
    if (!fileInput || !nombreEl) return;
    fileInput.addEventListener("change", function () {
        if (this.files && this.files.length > 0) {
            nombreEl.textContent = "Archivo seleccionado: " + this.files[0].name;
        }
    });
}

/* =========================================================
   REGISTRO DE DEMANDA (PDFS Y VALIDACIÓN DE DUPLICIDAD)
   ========================================================= */
function initRegistroDemanda() {
    const form = document.getElementById("form-registrar-demanda");
    if (!form) return;

    const inputArchivos = document.getElementById("input-archivos-demanda");
    const dropzone = document.getElementById("dropzone-demanda");
    const listaArchivos = document.getElementById("lista-archivos-pdf");

    if (dropzone && inputArchivos) {
        dropzone.addEventListener("click", function () {
            inputArchivos.click();
        });
        inputArchivos.addEventListener("change", function () {
            renderizarArchivosSeleccionados(this.files, listaArchivos);
        });
    }

    const btnValidar = document.getElementById("btn-validar-duplicidad");
    const boxResultado = document.getElementById("resultado-duplicidad-ajax");
    if (btnValidar && boxResultado) {
        btnValidar.addEventListener("click", async function () {
            const materia = form.querySelector("[name='claveMateria']")?.value || "";
            if (!materia) {
                mostrarMensajeAjax(boxResultado, "warning", "Selecciona primero la materia para validar posible duplicidad.");
                return;
            }

            const params = new URLSearchParams();
            ["claveMateria",
             "demandanteTipoPersona", "demandanteNombre", "demandantePaterno", "demandanteMaterno", "demandanteCurpORfc",
             "demandadoTipoPersona", "demandadoNombre", "demandadoPaterno", "demandadoMaterno", "demandadoCurpORfc"]
                .forEach(campo => {
                    const el = form.querySelector(`[name='${campo}']`);
                    if (el) params.append(campo, el.value || "");
                });

            btnValidar.disabled = true;
            try {
                const headers = typeof SIJ !== "undefined" && SIJ.encabezadosCsrf
                    ? SIJ.encabezadosCsrf({ "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" })
                    : { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" };

                const resp = await fetch(btnValidar.dataset.url, {
                    method: "POST",
                    headers,
                    body: params.toString()
                });
                if (!resp.ok) {
                    mostrarMensajeAjax(boxResultado, "warning", "No se pudo completar la validación en este momento.");
                    return;
                }
                const data = await resp.json();
                renderizarResultadoDuplicidad(boxResultado, data.duplicados || []);
            } catch (e) {
                mostrarMensajeAjax(boxResultado, "warning", "Ocurrió un problema de conexión al validar duplicidad.");
            } finally {
                btnValidar.disabled = false;
            }
        });
    }
}

function renderizarArchivosSeleccionados(files, contenedor) {
    if (!contenedor) return;
    contenedor.innerHTML = "";
    if (!files || files.length === 0) return;

    Array.from(files).forEach(file => {
        const chip = document.createElement("div");
        chip.className = "ofi-file-chip";
        const kb = Math.max(1, Math.round(file.size / 1024));
        const exceso = file.size > 65535;
        const left = document.createElement("span");
        left.textContent = `${file.name} (${kb} KB)`;
        const right = document.createElement("span");
        right.className = exceso ? "text-danger fw-semibold" : "text-success fw-semibold";
        right.textContent = exceso ? "Excede 64 KB (BLOB)" : "Listo";
        chip.appendChild(left);
        chip.appendChild(right);
        contenedor.appendChild(chip);
    });
}

function mostrarMensajeAjax(contenedor, tipo, texto) {
    contenedor.classList.remove("d-none");
    contenedor.innerHTML = "";
    const box = document.createElement("div");
    box.className = tipo === "ok"
        ? "alert alert-success py-2 px-3 mb-0 small"
        : "alert alert-warning py-2 px-3 mb-0 small";
    box.textContent = texto;
    contenedor.appendChild(box);
}

function renderizarResultadoDuplicidad(contenedor, duplicados) {
    contenedor.classList.remove("d-none");
    contenedor.innerHTML = "";
    if (!duplicados.length) {
        mostrarMensajeAjax(contenedor, "ok",
            "No se encontraron demandas previas en la misma materia con los datos capturados.");
        return;
    }

    const wrap = document.createElement("div");
    wrap.className = "ofi-duplicity-alert";
    const title = document.createElement("div");
    title.className = "fw-bold mb-1";
    title.textContent = `Alerta de posible duplicidad (${duplicados.length} coincidencia${duplicados.length === 1 ? "" : "s"} en la misma materia)`;
    wrap.appendChild(title);

    const sub = document.createElement("div");
    sub.className = "small text-muted mb-2";
    sub.textContent = "Revisa las demandas coincidentes antes de continuar con el registro:";
    wrap.appendChild(sub);

    const list = document.createElement("div");
    list.className = "d-flex flex-column gap-2";
    duplicados.forEach(item => {
        const card = document.createElement("div");
        card.className = "ofi-dup-card";

        const head = document.createElement("div");
        head.className = "d-flex justify-content-between align-items-center gap-2 mb-1";
        const folio = document.createElement("strong");
        folio.textContent = `${item.folio} · ${item.materia} (${item.tipo})`;
        const est = document.createElement("span");
        est.className = "badge bg-secondary-subtle text-dark";
        est.textContent = `${item.estado} · ${item.fecha}`;
        head.appendChild(folio);
        head.appendChild(est);

        const partes = document.createElement("div");
        partes.textContent = `Demandante: ${item.demandante}${item.rfcCurpDemandante ? " [" + item.rfcCurpDemandante + "]" : ""} | Demandado: ${item.demandado}${item.rfcCurpDemandado ? " [" + item.rfcCurpDemandado + "]" : ""}`;

        const desc = document.createElement("div");
        desc.className = "text-muted small mt-1";
        desc.textContent = item.descripcion || "";

        card.appendChild(head);
        card.appendChild(partes);
        card.appendChild(desc);
        list.appendChild(card);
    });
    wrap.appendChild(list);
    contenedor.appendChild(wrap);
}
