const FORM_ENDPOINTS = {
    vehicle: "/vehicles",
    "work-in-progress": "/work-in-progress",
    "problem-type": "/vehicle-problem-types"
};

const FORM_REDIRECTS = {
    vehicle: "vehicles.html",
    "work-in-progress": "work-in-progress.html",
    "problem-type": "vehicle-problem-types.html"
};

document.addEventListener("DOMContentLoaded", async () => {
    const params = new URLSearchParams(window.location.search);
    const entity = params.get("entity") || "vehicle";
    const recordId = params.get("id");

    const form = document.querySelector(".form-card form");
    if (!form) return;

    configureForm(entity, Boolean(recordId));

    if (entity === "work-in-progress" && !recordId) {
        await Promise.all([loadVehiclePlatesSelect(), loadProblemSelect()]);
    } else if (entity === "work-in-progress" && recordId) {
        await loadStatusSelect(recordId);
    }

    if (recordId) {
        await loadExisting(entity, recordId);
    }

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        await submitRecord(entity, recordId);
    });
});

function configureForm(entity, isEdit) {
    const heading = document.querySelector(".page-heading");
    const cancel = document.querySelector(".form-actions a.btn--secondary");
    if (cancel) cancel.setAttribute("href", FORM_REDIRECTS[entity] || "dashboard.html");

    const allIds = [
        "licensePlate",
        "ownerFirstName",
        "ownerLastName",
        "wipVehiclePlate",
        "vehicleProblemId",
        "problemName",
        "problemDescription",
        "wipStatusId"
    ];

    allIds.forEach((id) => {
        const el = document.getElementById(id);
        if (!el) return;
        el.required = false;
        const grp = el.closest(".form-group");
        if (grp) grp.style.display = "none";
    });

    if (entity === "vehicle") {
        if (heading) heading.textContent = isEdit ? "Modifica Vehicle" : "Aggiungi Vehicle";
        showFormFields(["licensePlate", "ownerFirstName", "ownerLastName"], true);
    } else if (entity === "work-in-progress") {
        if (heading) heading.textContent = isEdit ? "Aggiorna Stato Work In Progress" : "Aggiungi Work In Progress";
        if (isEdit) {
            showFormFields(["wipStatusId"], true);
        } else {
            showFormFields(["wipVehiclePlate", "vehicleProblemId"], true);
        }
    } else if (entity === "problem-type") {
        if (heading) heading.textContent = isEdit ? "Modifica Problem Type" : "Aggiungi Problem Type";
        showFormFields(["problemName"], true);
        showFormFields(["problemDescription"], false);
    }
}

function showFormFields(ids, required) {
    ids.forEach((id) => {
        const el = document.getElementById(id);
        if (!el) return;
        el.required = required;
        const grp = el.closest(".form-group");
        if (grp) grp.style.display = "flex";
    });
}

async function loadVehiclePlatesSelect() {
    const sel = document.getElementById("wipVehiclePlate");
    if (!sel) return;
    const res = await fetch("/vehicles", { headers: { Accept: "application/json" } });
    const vehicles = await parseRecordResponse(res);
    sel.innerHTML = `<option value="">Seleziona targa veicolo...</option>`;
    (Array.isArray(vehicles) ? vehicles : []).forEach((v) => {
        const opt = document.createElement("option");
        opt.value = String(v.id);
        opt.textContent = String(v.licensePlate);
        sel.appendChild(opt);
    });
}

async function loadProblemSelect() {
    const sel = document.getElementById("vehicleProblemId");
    if (!sel) return;
    const res = await fetch("/vehicle-problem-types", { headers: { Accept: "application/json" } });
    const problems = await parseRecordResponse(res);
    sel.innerHTML = `<option value="">Seleziona problema...</option>`;
    (Array.isArray(problems) ? problems : []).forEach((p) => {
        const opt = document.createElement("option");
        opt.value = String(p.id);
        opt.textContent = String(p.name);
        sel.appendChild(opt);
    });
}

async function loadStatusSelect() {
    const grid = document.querySelector(".form-grid");
    if (!grid || document.getElementById("wipStatusId")) return;

    const div = document.createElement("div");
    div.className = "form-group";
    div.innerHTML = `
    <label class="form-label" for="wipStatusId">Status</label>
    <select class="form-select" id="wipStatusId" name="wipStatusId" required></select>
  `;
    grid.appendChild(div);

    const sel = document.getElementById("wipStatusId");
    const res = await fetch("/work-in-progress-statuses", { headers: { Accept: "application/json" } });
    const statuses = await parseRecordResponse(res);
    sel.innerHTML = "";
    (Array.isArray(statuses) ? statuses : []).forEach((s) => {
        const opt = document.createElement("option");
        opt.value = String(s.id);
        opt.textContent = String(s.name);
        sel.appendChild(opt);
    });
}

async function loadExisting(entity, id) {
    const base = FORM_ENDPOINTS[entity];
    if (!base) return;
    const res = await fetch(`${base}/${encodeURIComponent(id)}`, { headers: { Accept: "application/json" } });
    const data = await parseRecordResponse(res);
    if (!data) return;

    if (entity === "vehicle") {
        setFormVal("licensePlate", data.licensePlate);
        setFormVal("ownerFirstName", data.ownerFirstName);
        setFormVal("ownerLastName", data.ownerLastName);
    } else if (entity === "work-in-progress") {
        setFormVal("wipStatusId", data.statusId);
    } else if (entity === "problem-type") {
        setFormVal("problemName", data.name);
        setFormVal("problemDescription", data.description);
    }
}

async function submitRecord(entity, recordId) {
    clearErr();
    const base = FORM_ENDPOINTS[entity];
    if (!base) return;

    try {
        let url = base;
        let method = "POST";
        let payloadObj = null;

        if (entity === "vehicle") {
            payloadObj = {
                licensePlate: getFormVal("licensePlate"),
                ownerFirstName: getFormVal("ownerFirstName"),
                ownerLastName: getFormVal("ownerLastName")
            };
            if (recordId) {
                url = `${base}/${encodeURIComponent(recordId)}`;
                method = "PUT";
            }
        } else if (entity === "work-in-progress") {
            if (recordId) {
                const targetStatusId = Number(getFormVal("wipStatusId"));
                url = `${base}/${encodeURIComponent(recordId)}/status/${encodeURIComponent(targetStatusId)}`;
                method = "PUT";
                payloadObj = null;
            } else {
                const vehicleId = Number(getFormVal("wipVehiclePlate"));
                const vehicleProblemId = Number(getFormVal("vehicleProblemId"));
                const qs = new URLSearchParams({
                    vehicleId: String(vehicleId),
                    vehicleProblemId: String(vehicleProblemId)
                });
                url = `${base}?${qs.toString()}`;
                method = "POST";
                payloadObj = null;
            }
        } else if (entity === "problem-type") {
            payloadObj = {
                name: getFormVal("problemName"),
                description: getFormVal("problemDescription")
            };
            if (recordId) {
                url = `${base}/${encodeURIComponent(recordId)}`;
                method = "PUT";
            }
        }

        const headers = {
            Accept: "application/json",
            "Content-Type": "application/json"
        };

        const fetchOpts = {
            method,
            headers
        };

        if (payloadObj !== null) {
            fetchOpts.body = JSON.stringify(payloadObj);
        }

        console.log("Submitting record:", {
            entity,
            recordId,
            url,
            method,
            headers,
            payloadObj
        });
        const res = await fetch(url, fetchOpts);
        const rawResponseText = await res.clone().text();
        console.log("Response status:", res.status, "Body:", rawResponseText);
        await parseRecordResponse(res);
        window.location.href = FORM_REDIRECTS[entity] || "dashboard.html";
    } catch (err) {
        showErr(err.message);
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

async function parseRecordResponse(response) {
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

function getFormVal(id) {
    const el = document.getElementById(id);
    return el ? String(el.value ?? "").trim() : "";
}

function setFormVal(id, val) {
    const el = document.getElementById(id);
    if (el && val !== undefined && val !== null) el.value = String(val);
}

function showErr(msg) {
    let box = document.getElementById("formErr");
    if (!box) {
        box = document.createElement("div");
        box.id = "formErr";
        box.className = "badge badge--collected";
        box.style.display = "block";
        box.style.marginBottom = "16px";
        const card = document.querySelector(".form-card");
        const form = card ? card.querySelector("form") : null;
        if (card && form) card.insertBefore(box, form);
    }
    box.textContent = msg;
}

function clearErr() {
    document.getElementById("formErr")?.remove();
}