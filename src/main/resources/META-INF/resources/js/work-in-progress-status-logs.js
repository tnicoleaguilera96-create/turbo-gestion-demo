const LOGS_API = "/work-in-progress-status-logs";
const LOG_STATUSES_API = "/work-in-progress-statuses";

let logStatusNames = new Map();
let allLogs = [];

document.addEventListener("DOMContentLoaded", async () => {
    const searchInput = document.querySelector(".search-input");
    await loadLogStatusNames();
    await loadLogs();

    if (searchInput) {
        searchInput.addEventListener("input", () => filterLogs(searchInput.value));
    }
});

async function loadLogStatusNames() {
    logStatusNames = new Map();
    const res = await fetch(LOG_STATUSES_API, { headers: { Accept: "application/json" } });
    if (!res.ok) return;
    const text = await res.text();
    try {
        const parsed = parseFlexiblePayload(text, res.status, res.statusText);
        const arr = extractList(parsed);
        arr.forEach((s) => {
            if (s && s.id !== undefined) {
                logStatusNames.set(Number(s.id), s.name);
            }
        });
    } catch {
        logStatusNames = new Map();
    }
}

async function loadLogs() {
    try {
        const res = await fetch(LOGS_API, { headers: { Accept: "application/json" } });
        const data = await parseLogsResponse(res);
        // allLogs = Array.isArray(data) ? data : [];
        allLogs = extractList(data);
        const searchInput = document.querySelector(".search-input");
        filterLogs(searchInput ? searchInput.value : "");
    } catch (err) {
        showLogsMsg(err.message);
    }
}

function filterLogs(rawQuery) {
    const q = (rawQuery || "").trim().toLowerCase();
    if (!q) {
        renderLogs(allLogs);
        return;
    }

    const filtered = allLogs.filter((log) => {
        const fromName = String(logStatusNames.get(Number(log.fromWorkInProgressStatusId)) ?? "").toLowerCase();
        const toName = String(logStatusNames.get(Number(log.toWorkInProgressStatusId)) ?? "").toLowerCase();

        return (
            fromName.includes(q) ||
            toName.includes(q) ||
            String(log.workInProgressId ?? "").toLowerCase().includes(q) ||
            String(log.statusChangeDate ?? "").toLowerCase().includes(q)
        );
    });

    renderLogs(filtered);
}

function renderLogs(list) {
    const tbody = document.querySelector(".data-table tbody");
    if (!tbody) return;
    tbody.innerHTML = "";

    if (!list.length) {
        showLogsMsg("Nessun log di stato trovato.");
        return;
    }

    list.forEach((log) => {
        const fromLabel = logStatusNames.get(Number(log.fromWorkInProgressStatusId)) || `#${log.fromWorkInProgressStatusId}`;
        const toLabel = logStatusNames.get(Number(log.toWorkInProgressStatusId)) || `#${log.toWorkInProgressStatusId}`;

        const tr = document.createElement("tr");
        tr.innerHTML = `
      <td>#${escLog(log.workInProgressId)}</td>
      <td>${escLog(fromLabel)}</td>
      <td>${escLog(toLabel)}</td>
      <td>${escLog(log.statusChangeDate || "—")}</td>
    `;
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

async function parseLogsResponse(response) {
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

function showLogsMsg(msg) {
    const tbody = document.querySelector(".data-table tbody");
    if (tbody) {
        tbody.innerHTML = `<tr><td colspan="4">${escLog(msg)}</td></tr>`;
    }
}

function escLog(val) {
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