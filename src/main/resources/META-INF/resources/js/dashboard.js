const DASHBOARD_WIP_API = "/work-in-progress";
const DASHBOARD_STATUSES_API = "/work-in-progress-statuses";
const DASHBOARD_VEHICLES_API = "/vehicles";

document.addEventListener("DOMContentLoaded", async () => {
    await loadDashboardCounts();
});

async function loadDashboardCounts() {
    const values = document.querySelectorAll(".kpi-card__value");

    try {
        const [wipsRes, statusesRes, vehiclesRes] = await Promise.all([
            fetch(DASHBOARD_WIP_API, { headers: { Accept: "application/json" } }),
            fetch(DASHBOARD_STATUSES_API, { headers: { Accept: "application/json" } }),
            fetch(DASHBOARD_VEHICLES_API, { headers: { Accept: "application/json" } })
        ]);

        const wips = extractList(await parseDashboardResponse(wipsRes));
        const statuses = extractList(await parseDashboardResponse(statusesRes));
        const vehicles = extractList(await parseDashboardResponse(vehiclesRes));

        const statusNameById = new Map();
        const readyStatusIds = new Set();

        statuses.forEach((st) => {
            const id = Number(st.id);
            const name = String(st.name ?? "").trim();
            if (!Number.isNaN(id)) {
                statusNameById.set(id, name);
                if (name.toLowerCase() === "ready") {
                    readyStatusIds.add(id);
                }
            }
        });

        const plateByVehicleId = new Map();
        vehicles.forEach((v) => {
            const id = Number(v.id);
            const plate = String(v.licensePlate ?? v.license_plate ?? "").trim().toUpperCase();
            if (!Number.isNaN(id) && plate) {
                plateByVehicleId.set(id, plate);
            }
        });

        const uniqueVehiclesInWorkshop = new Set();

        wips.forEach((wip) => {
            const statusId = Number(wip.statusId ?? wip.status_id);
            const vehicleId = Number(wip.vehicleId ?? wip.vehicle_id);
            const collectedDate = wip.vehicleCollectedDate ?? wip.vehicle_collected_date ?? null;
            const statusName = String(statusNameById.get(statusId) ?? "").trim().toLowerCase();

            if (collectedDate == null && statusName !== "collected") {
                const key = plateByVehicleId.get(vehicleId) || `id:${vehicleId}`;
                uniqueVehiclesInWorkshop.add(key);
            }
        });

        const readyCount = wips.filter((wip) => {
            const statusId = Number(wip.statusId ?? wip.status_id);
            const collectedDate = wip.vehicleCollectedDate ?? wip.vehicle_collected_date ?? null;
            const statusName = String(statusNameById.get(statusId) ?? "").trim().toLowerCase();
            const isReady = readyStatusIds.has(statusId) || statusName === "ready";
            return isReady && collectedDate == null;
        }).length;

        if (values[0]) values[0].textContent = String(uniqueVehiclesInWorkshop.size);
        if (values[1]) values[1].textContent = String(readyCount);
    } catch (err) {
        if (values[0]) values[0].textContent = "0";
        if (values[1]) values[1].textContent = "0";
        console.error(err.message);
    }
}

// async function loadDashboardCounts() {
//     const values = document.querySelectorAll(".kpi-card__value");
//
//     try {
//         const [wipsRes, statusesRes] = await Promise.all([
//             fetch(DASHBOARD_WIP_API, { headers: { Accept: "application/json" } }),
//             fetch(DASHBOARD_STATUSES_API, { headers: { Accept: "application/json" } })
//         ]);
//
//         const wips = extractList(await parseDashboardResponse(wipsRes));
//         const statuses = extractList(await parseDashboardResponse(statusesRes));
//
//         const statusNameById = new Map();
//         const readyStatusIds = new Set();
//
//         statuses.forEach((st) => {
//             const id = Number(st.id);
//             const name = String(st.name ?? "").trim();
//             if (!Number.isNaN(id)) {
//                 statusNameById.set(id, name);
//                 if (name.toLowerCase() === "ready") {
//                     readyStatusIds.add(id);
//                 }
//             }
//         });
//
//         const normalizedWips = wips.map((wip) => ({
//             statusId: Number(wip.statusId ?? wip.status_id),
//             collectedDate: wip.vehicleCollectedDate ?? wip.vehicle_collected_date ?? null
//         }));
//
//         const inWorkshopCount = normalizedWips.filter((wip) => {
//             const statusName = String(statusNameById.get(wip.statusId) ?? "").trim().toLowerCase();
//             return wip.collectedDate == null && statusName !== "collected";
//         }).length;
//
//         const readyCount = normalizedWips.filter((wip) => {
//             const statusName = String(statusNameById.get(wip.statusId) ?? "").trim().toLowerCase();
//             const isReady = readyStatusIds.has(wip.statusId) || statusName === "ready";
//             return isReady && wip.collectedDate == null;
//         }).length;
//
//         if (values[0]) values[0].textContent = String(inWorkshopCount);
//         if (values[1]) values[1].textContent = String(readyCount);
//     } catch (err) {
//         if (values[0]) values[0].textContent = "0";
//         if (values[1]) values[1].textContent = "0";
//         console.error(err.message);
//     }
// }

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

async function parseDashboardResponse(response) {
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

function ensureArray(data) {
    return Array.isArray(data) ? data : [];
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