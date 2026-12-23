const VEHICLES_API = "/vehicles";
let allVehicles = [];

const EDIT_ICON = `<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 20h9"/><path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4Z"/></svg>`;
const DELETE_ICON = `<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 6h18"/><path d="M8 6V4h8v2"/><path d="M19 6l-1 14H6L5 6"/><path d="M10 11v6"/><path d="M14 11v6"/></svg>`;

document.addEventListener("DOMContentLoaded", () => {
    const searchInput = document.querySelector(".search-input");
    loadVehicles();

    if (searchInput) {
        searchInput.addEventListener("input", () => filterVehicles(searchInput.value));
    }
});

async function loadVehicles() {
    try {
        const res = await fetch(VEHICLES_API, { headers: { Accept: "application/json" } });
        const data = await parseVehiclesResponse(res);
        // allVehicles = Array.isArray(data) ? data : [];
        allVehicles = extractList(data);
        const searchInput = document.querySelector(".search-input");
        filterVehicles(searchInput ? searchInput.value : "");
    } catch (err) {
        showVehiclesMsg(err.message);
    }
}

function filterVehicles(rawQuery) {
    const q = (rawQuery || "").trim().toLowerCase();
    if (!q) {
        renderVehicles(allVehicles);
        return;
    }

    const filtered = allVehicles.filter((v) =>
        String(v.licensePlate ?? "").toLowerCase().includes(q) ||
        String(v.ownerFirstName ?? "").toLowerCase().includes(q) ||
        String(v.ownerLastName ?? "").toLowerCase().includes(q)
    );
    renderVehicles(filtered);
}

function renderVehicles(list) {
    const tbody = document.querySelector(".data-table tbody");
    if (!tbody) return;
    tbody.innerHTML = "";

    if (!list.length) {
        showVehiclesMsg("Nessun veicolo trovato.");
        return;
    }

    list.forEach((v) => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
      <td>${esc(v.licensePlate)}</td>
      <td>${esc(v.ownerFirstName)}</td>
      <td>${esc(v.ownerLastName)}</td>
      <td>
        <div class="action-icons">
          <a class="icon-btn" href="record-form.html?entity=vehicle&amp;id=${encodeURIComponent(v.id)}" title="Modifica" aria-label="Modifica">${EDIT_ICON}</a>
          <button type="button" class="icon-btn icon-btn--danger" data-id="${esc(v.id)}" title="Elimina" aria-label="Elimina">${DELETE_ICON}</button>
        </div>
      </td>
    `;

        tr.querySelector("[data-id]")?.addEventListener("click", async () => {
            try {
                const delRes = await fetch(`${VEHICLES_API}/${encodeURIComponent(v.id)}`, { method: "DELETE" });
                await parseVehiclesResponse(delRes);
                await loadVehicles();
            } catch (err) {
                showVehiclesMsg(err.message);
            }
        });

        tbody.appendChild(tr);
    });
}

function parseFlexiblePayload(input, status = 200, statusText = "") {
    if (input === null || input === undefined) return null;
    if (typeof input === "object") return input;

    const trimmed = String(input).trim();
    if (!trimmed) return null;

    try {
        return JSON.parse(trimmed);
    } catch {
        // Estrae uno o più record nel formato TypeName[k=v, k2=v2] anche su più righe
        const matches = [...trimmed.matchAll(/[A-Za-z0-9_]+\[([\s\S]*?)\](?=\s*,|\s*\]|\s*$)/g)];
        if (matches.length > 0) {
            const records = matches.map((m) => {
                const obj = {};
                const body = m[1].trim();
                if (!body) return obj;

                body.split(",").forEach((part) => {
                    const eqIdx = part.indexOf("=");
                    if (eqIdx === -1) return;
                    const key = part.slice(0, eqIdx).trim();
                    const val = part.slice(eqIdx + 1).trim();

                    if (!key) return;
                    if (val === "null") {
                        obj[key] = null;
                    } else if (val === "true" || val === "false") {
                        obj[key] = val === "true";
                    } else if (/^-?\d+$/.test(val)) {
                        obj[key] = Number(val);
                    } else {
                        obj[key] = val;
                    }
                });
                return obj;
            });

            return records;
        }

        throw new Error(`Risposta non JSON (${status}): ${trimmed.slice(0, 140)} ${statusText || ""}`.trim());
    }
}

async function parseVehiclesResponse(response) {
    if (!response || response.status === 204) return null;
    const text = await response.text();
    const parsed = parseFlexiblePayload(text, response.status, response.statusText);

    if (!response.ok) {
        const msg = parsed && typeof parsed === "object" && parsed.message
            ? parsed.message
            : `Errore HTTP ${response.status}`;
        throw new Error(msg);
    }

    return parsed;
}

function showVehiclesMsg(msg) {
    const tbody = document.querySelector(".data-table tbody");
    if (tbody) {
        tbody.innerHTML = `<tr><td colspan="4">${esc(msg)}</td></tr>`;
    }
}

function esc(val) {
    return String(val ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;")
        .replaceAll("'", "&#39;");
}

function extractList(payload) {
    if (!payload) return [];
    if (Array.isArray(payload)) return payload;
    if (typeof payload === "object") {
        for (const key of ["data", "items", "content", "results", "vehicles", "records"]) {
            if (Array.isArray(payload[key])) {
                return payload[key];
            }
        }
    }
    return [];
}