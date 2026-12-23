const WIP_API = "/work-in-progress";
const WIP_VEHICLES_API = "/vehicles";
const WIP_PROBLEMS_API = "/vehicle-problem-types";
const WIP_STATUSES_API = "/work-in-progress-statuses";

const WIP_EDIT_ICON = `<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 20h9"/><path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4Z"/></svg>`;
const WIP_DELETE_ICON = `<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 6h18"/><path d="M8 6V4h8v2"/><path d="M19 6l-1 14H6L5 6"/><path d="M10 11v6"/><path d="M14 11v6"/></svg>`;

let plateByVehicleId = new Map();
let problemNameById = new Map();
let statusNameById = new Map();
let allWips = [];

document.addEventListener("DOMContentLoaded", async () => {
    const searchInput = document.querySelector(".search-input");
    await loadLookups();
    await loadWips();

    if (searchInput) {
        searchInput.addEventListener("input", () => filterWips(searchInput.value));
    }
});

async function loadLookups() {
    const [vRes, pRes, sRes] = await Promise.all([
        fetch(WIP_VEHICLES_API, { headers: { Accept: "application/json" } }),
        fetch(WIP_PROBLEMS_API, { headers: { Accept: "application/json" } }),
        fetch(WIP_STATUSES_API, { headers: { Accept: "application/json" } })
    ]);

    plateByVehicleId = new Map();
    const vehicles = extractList(await parseWIPResponse(vRes));
    vehicles.forEach((v) => {
        if (v && v.id !== undefined) {
            plateByVehicleId.set(Number(v.id), v.licensePlate);
        }
    });

    problemNameById = new Map();
    const problems = extractList(await parseWIPResponse(pRes));
    problems.forEach((p) => {
        if (p && p.id !== undefined) {
            problemNameById.set(Number(p.id), p.name);
        }
    });

    statusNameById = new Map();
    const statuses = extractList(await parseWIPResponse(sRes));
    statuses.forEach((s) => {
        if (s && s.id !== undefined) {
            statusNameById.set(Number(s.id), s.name);
        }
    });
}

async function loadWips() {
    try {
        const res = await fetch(WIP_API, { headers: { Accept: "application/json" } });
        const data = await parseWIPResponse(res);
        // allWips = Array.isArray(data) ? data : [];
        allWips = extractList(data);
        const searchInput = document.querySelector(".search-input");
        filterWips(searchInput ? searchInput.value : "");
    } catch (err) {
        showWipMsg(err.message);
    }
}

function filterWips(rawQuery) {
    const q = (rawQuery || "").trim().toLowerCase();
    if (!q) {
        renderWips(allWips);
        return;
    }

    const filtered = allWips.filter((w) => {
        const plate = String(plateByVehicleId.get(Number(w.vehicleId)) ?? "").toLowerCase();
        const problemName = String(problemNameById.get(Number(w.vehicleProblemId)) ?? "").toLowerCase();
        const statusName = String(statusNameById.get(Number(w.statusId)) ?? "").toLowerCase();

        return (
            plate.includes(q) ||
            problemName.includes(q) ||
            statusName.includes(q) ||
            String(w.id ?? "").toLowerCase().includes(q)
        );
    });

    renderWips(filtered);
}

function renderWips(list) {
    const tbody = document.querySelector(".data-table tbody");
    if (!tbody) return;
    tbody.innerHTML = "";

    if (!list.length) {
        showWipMsg("Nessun ordine di lavoro trovato.");
        return;
    }

    list.forEach((w) => {
        const plate = plateByVehicleId.get(Number(w.vehicleId)) || `#${w.vehicleId}`;
        const problemName = problemNameById.get(Number(w.vehicleProblemId)) || `#${w.vehicleProblemId}`;
        const statusName = statusNameById.get(Number(w.statusId)) || `#${w.statusId}`;
        const badgeClass = getWipBadge(statusName);

        const tr = document.createElement("tr");
        tr.innerHTML = `
      <td>${escWip(w.id)}</td>
      <td>${escWip(plate)}</td>
      <td>${escWip(problemName)}</td>
      <td><span class="badge ${badgeClass}">${escWip(statusName)}</span></td>
      <td>${escWip(w.acceptanceWorkDate || "—")}</td>
      <td>${escWip(w.startWorkDate || "—")}</td>
      <td>${escWip(w.endWorkDate || "—")}</td>
      <td>${escWip(w.vehicleCollectedDate || "—")}</td>
      <td>
        <div class="action-icons">
          <a class="icon-btn" href="record-form.html?entity=work-in-progress&amp;id=${encodeURIComponent(w.id)}" title="Modifica stato" aria-label="Modifica stato">${WIP_EDIT_ICON}</a>
          <button type="button" class="icon-btn icon-btn--danger" data-id="${escWip(w.id)}" title="Elimina" aria-label="Elimina">${WIP_DELETE_ICON}</button>
        </div>
      </td>
    `;

        tr.querySelector("[data-id]")?.addEventListener("click", async () => {
            try {
                const delRes = await fetch(`${WIP_API}/${encodeURIComponent(w.id)}`, { method: "DELETE" });
                await parseWIPResponse(delRes);
                await loadWips();
            } catch (err) {
                showWipMsg(err.message);
            }
        });

        tbody.appendChild(tr);
    });
}

function getWipBadge(name) {
    const n = String(name || "").trim().toLowerCase();
    if (n === "ready") return "badge--ready";
    if (n === "in progress") return "badge--progress";
    if (n === "collected") return "badge--collected";
    return "badge--arrived";
}

async function safeJsonArray(response) {
    if (!response.ok) return [];
    const text = await response.text();
    try {
        const parsed = JSON.parse(text);
        return Array.isArray(parsed) ? parsed : [];
    } catch {
        return [];
    }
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

async function parseWIPResponse(response) {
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

function showWipMsg(msg) {
    const tbody = document.querySelector(".data-table tbody");
    if (tbody) {
        tbody.innerHTML = `<tr><td colspan="9">${escWip(msg)}</td></tr>`;
    }
}

function escWip(val) {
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