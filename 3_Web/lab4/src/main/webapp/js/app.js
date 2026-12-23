import { renderGraph, eventToPoint, drawPendingPoint, readPointHistory } from "../common/js/graph.js";
import { validateNumber } from "../common/js/validate.js";
import { showResultToast, showValidationToast, showRequestToast } from "../common/js/toasts.js";
import { drawShape } from "./shape.js";

const GRAPH_SCALE = 175; // масштаб в CSS-пикселях; фактический буферный масштаб возвращает renderGraph
const X_MIN = -5;
const X_MAX = 5;
const Y_MIN = -5;
const Y_MAX = 3;

const form = document.getElementById("point-form");
const xInput = document.getElementById("x-val");
const historyBody = document.getElementById("history-body");
const canvas = document.getElementById("graph");
const submitButton = form.querySelector(".submit-btn");

let busy = false;
let pendingPoint = null;
let drawScale = GRAPH_SCALE;

function readHistory() {
  return readPointHistory(historyBody, true);
}

function currentRadius() {
  const value = Number(form.elements.r.value);
  return Number.isFinite(value) && value >= 1 && value <= 5 ? value : NaN;
}

function draw() {
  const radius = currentRadius();
  drawScale = renderGraph({ canvasId: "graph", scale: GRAPH_SCALE, radius, points: readHistory(), drawShape }) ?? drawScale;
  if (pendingPoint !== null && Number.isFinite(radius)) {
    drawPendingPoint(canvas, drawScale, pendingPoint, radius);
  }
}

function addResultRow(result) {
  const row = document.createElement("tr");
  row.dataset.x = String(result.x);
  row.dataset.y = String(result.y);
  row.dataset.r = String(result.r);
  row.dataset.hit = String(result.hit);

  for (const text of [String(result.x), String(result.y), String(result.r)]) {
    const cell = document.createElement("td");
    cell.textContent = text;
    row.append(cell);
  }

  const hitCell = document.createElement("td");
  hitCell.className = result.hit ? "hit-yes" : "hit-no";
  hitCell.textContent = result.hit ? "Да" : "Нет";
  row.append(hitCell);

  const timeCell = document.createElement("td");
  timeCell.className = "time-cell";
  timeCell.textContent = result.checkedAtText;
  row.append(timeCell);

  const durationCell = document.createElement("td");
  durationCell.textContent = result.executionTimeMsText;
  row.append(durationCell);

  // Новые строки сверху, чтобы свежий результат был виден без прокрутки
  historyBody.prepend(row);
}

async function postAndRender(x, y, r) {
  const response = await fetch(form.action, {
    method: "POST",
    body: new URLSearchParams({ x: String(x), y: String(y), r: String(r) }),
  });
  if (!response.ok) {
    const payload = await response.json().catch(() => null);
    showValidationToast(payload && typeof payload.error === "string" ? payload.error : "Сервер отклонил запрос.");
    return;
  }
  const payload = await response.json().catch(() => null);
  const payloadValid = payload !== null && typeof payload.hit === "boolean"
    && typeof payload.checkedAtText === "string" && typeof payload.executionTimeMsText === "string";
  if (!payloadValid) {
    showRequestToast("Сервер вернул некорректный ответ.", false);
    return;
  }
  addResultRow(payload);
  showResultToast(payload);
}

function withBusy(job) {
  if (busy) {
    return Promise.resolve();
  }
  busy = true;
  submitButton.disabled = true;
  return job().finally(() => {
    busy = false;
    submitButton.disabled = false;
  });
}

form.addEventListener("submit", (event) => {
  event.preventDefault();
  if (busy) {
    return;
  }

  const xCheck = validateNumber(xInput.value, { name: "X", min: X_MIN, max: X_MAX });
  if (!xCheck.valid) {
    xInput.setAttribute("aria-invalid", "true");
    showValidationToast(xCheck.message);
    return;
  }
  const rCheck = validateNumber(form.elements.r.value, { name: "R", noun: "радиуса", min: 1, max: 5, maxPrecision: 0 });
  if (!rCheck.valid) {
    showValidationToast(rCheck.message);
    return;
  }
  const checkedY = [...form.querySelectorAll('input[name="y"]:checked')].map((input) => input.value);
  if (checkedY.length === 0) {
    showValidationToast("Выберите хотя бы одно значение Y.");
    return;
  }

  withBusy(async () => {
    try {
      for (const y of checkedY) {
        await postAndRender(xCheck.value, y, rCheck.value);
      }
    } catch (error) {
      showRequestToast(error instanceof TypeError ? "Не удалось соединиться с сервером." : String(error), true);
    } finally {
      draw();
    }
  });
});

canvas.addEventListener("click", (event) => {
  if (busy) {
    return;
  }
  const radius = currentRadius();
  if (!Number.isFinite(radius)) {
    showValidationToast("Радиус R не задан, поэтому координаты точки определить нельзя.");
    return;
  }

  draw();
  const { x, y } = eventToPoint(event, canvas, drawScale, radius);

  // край канваса соответствует ~1.37R, поэтому клик может выйти за допустимые диапазоны координат
  if (x < X_MIN || x > X_MAX || y < Y_MIN || y > Y_MAX) {
    showValidationToast(`Точка вне диапазона: X в [${X_MIN}; ${X_MAX}], Y в [${Y_MIN}; ${Y_MAX}].`);
    return;
  }

  pendingPoint = { x, y };
  draw();
  withBusy(async () => {
    try {
      await postAndRender(x, y, radius);
    } catch (error) {
      showRequestToast(error instanceof TypeError ? "Не удалось соединиться с сервером." : String(error), true);
    } finally {
      // маркер промежуточной точки снимается и при ошибке: не должен висеть навсегда
      pendingPoint = null;
      draw();
    }
  });
});

form.addEventListener("input", (event) => {
  if (event.target === xInput) {
    xInput.removeAttribute("aria-invalid");
  }
});

form.addEventListener("change", (event) => {
  if (event.target.name === "r") {
    draw();
  }
});

// канвас сжимается вместе с окном: буфер и координатная сетка должны пересчитываться
window.addEventListener("resize", draw);

function prefillFromHistory() {
  const rows = readHistory();
  if (rows.length === 0) {
    return;
  }
  const last = rows[rows.length - 1];
  xInput.value = String(last.x);

  const radio = form.querySelector(`input[name="r"][value="${last.r}"]`);
  if (radio) {
    radio.checked = true;
  }
  const y = Number(last.y);
  if (Number.isInteger(y) && y >= Y_MIN && y <= Y_MAX) {
    const checkbox = form.querySelector(`input[name="y"][value="${last.y}"]`);
    if (checkbox) {
      checkbox.checked = true;
    }
  }
}

prefillFromHistory();
draw();
document.fonts?.ready.then(draw);
