// Единица масштаба пиксельной графики: отношение буфера к базовым 480, общая для всех функций модуля.
function bufferUnit(canvas) {
  return canvas.width / 480;
}

// Переводит клик по канвасу в координаты точки.
// scale -- масштаб в пикселях буфера, как его возвращает renderGraph.
export function eventToPoint(event, canvas, scale, radius) {
  const rect = canvas.getBoundingClientRect();
  const pixelX = (event.clientX - rect.left - canvas.clientLeft) * canvas.width / canvas.clientWidth;
  const pixelY = (event.clientY - rect.top - canvas.clientTop) * canvas.height / canvas.clientHeight;
  return {
    x: (pixelX - canvas.width / 2) * radius / scale,
    y: (canvas.height / 2 - pixelY) * radius / scale,
  };
}

// Маркер отправленной, но ещё не подтверждённой сервером точки: рисуется сразу после клика.
// scale -- масштаб в пикселях буфера, как его возвращает renderGraph.
export function drawPendingPoint(canvas, scale, point, radius) {
  const ctx = canvas.getContext("2d");
  const unit = bufferUnit(canvas);
  const x = canvas.width / 2 + (point.x / radius) * scale;
  const y = canvas.height / 2 - (point.y / radius) * scale;
  const accent = getStyleColor("--accent") || "#b0524a";

  ctx.beginPath();
  ctx.arc(x, y, 11 * unit, 0, 2 * Math.PI);
  ctx.strokeStyle = accent;
  ctx.globalAlpha = 0.35;
  ctx.lineWidth = 2 * unit;
  ctx.stroke();
  ctx.globalAlpha = 1;

  ctx.beginPath();
  ctx.arc(x, y, 6 * unit, 0, 2 * Math.PI);
  ctx.fillStyle = accent;
  ctx.fill();
  ctx.strokeStyle = "#ffffff";
  ctx.lineWidth = 2 * unit;
  ctx.stroke();
}

// Собирает точки из таблицы истории: строки с data-x/y/r/hit.
export function readPointHistory(tbody, newestFirst = false) {
  const rows = Array.from(tbody.rows, (row) => ({
    x: Number(row.dataset.x),
    y: Number(row.dataset.y),
    r: Number(row.dataset.r),
    hit: row.dataset.hit === "true",
  }));
  // График и префилл ждут хронологический порядок, даже если в таблице новые строки сверху.
  return newestFirst ? rows.reverse() : rows;
}

// Отрисовка графика области: оси, подписи и точки общие,
// а фигуру варианта рисует сама лаба через drawShape.
const CONFIG = {
  padding: 24, // Отступ осей от края холста
  arrowSize: 8, // Длина наконечника стрелки
  arrowHalfWidth: 4, // Полуширина наконечника стрелки
  tickSize: 4, // Полудлина засечки на оси
  scale: 175, // Масштаб радиуса R в пикселях от центра -- и дефолт параметра scale
  labelOffset: 16, // Отступ подписей координат от засечек
  pointRadius: 3.5,
  lastPointRadius: 5.5,
  pointLineWidth: 0.5,
  lastPointLineWidth: 1.5,
  fontWeight: 700,
  fontSize: 12,
  fontFamily: '"Nunito", "Segoe UI", sans-serif',
};

const numberFormatter = new Intl.NumberFormat("ru-RU", { maximumFractionDigits: 2 });

let colorProbe = null;

// getComputedStyle возвращает custom property как есть (вместе с var(...)),
// поэтому цвет разрешается через временный элемент и реальное свойство color.
function getStyleColor(variableName) {
  if (!colorProbe) {
    colorProbe = document.createElement("span");
    colorProbe.style.display = "none";
    document.body.append(colorProbe);
  }

  colorProbe.style.color = `var(${variableName})`;
  return getComputedStyle(colorProbe).color;
}

// Рисует область варианта, оси и точки истории.
export function renderGraph({
  canvasId = "graph",
  scale = CONFIG.scale,
  radius = Number.NaN,
  points = [],
  drawShape = () => {},
}) {
  const canvas = document.getElementById(canvasId);

  if (!canvas) {
    return null;
  }

  // буфер держим в физических пикселях: на HiDPI-экранах браузер растягивает маленький буфер
  // и график мылится; проверка при каждой отрисовке заодно подстраивается под смену зума/монитора
  const dpr = Math.min(window.devicePixelRatio || 1, 3);
  const cssSize = canvas.clientWidth || 480;
  const buffer = Math.round(cssSize * dpr);
  if (canvas.width !== buffer || canvas.height !== buffer) {
    canvas.width = buffer;
    canvas.height = buffer;
  }

  const ctx = canvas.getContext("2d");
  const WIDTH = canvas.width;
  const HEIGHT = canvas.height;
  const CENTER_X = WIDTH / 2;
  const CENTER_Y = HEIGHT / 2;
  // unit -- отношение буфера канваса к базовым 480 CSS-пикселям: пиксельные константы растут вместе с ним
  const unit = bufferUnit(canvas);
  // переданный scale считается в CSS-пикселях, рисуем же в пикселях буфера
  const drawScale = scale * dpr;

  const hasR = Number.isFinite(radius);

  ctx.clearRect(0, 0, WIDTH, HEIGHT);
  drawShape(ctx, { centerX: CENTER_X, centerY: CENTER_Y, scale: drawScale, getStyleColor });
  drawAxes();
  drawPoints();

  function drawAxes() {
    const axesColor = getStyleColor("--text-main");

    ctx.strokeStyle = axesColor;
    ctx.fillStyle = axesColor;
    ctx.lineWidth = 1.5 * unit;
    ctx.font = `${CONFIG.fontWeight} ${Math.round(CONFIG.fontSize * unit)}px ${CONFIG.fontFamily}`;
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";

    ctx.beginPath();
    ctx.moveTo(CONFIG.padding * unit, CENTER_Y);
    ctx.lineTo(WIDTH - CONFIG.padding * unit, CENTER_Y);
    ctx.lineTo(WIDTH - CONFIG.padding * unit - CONFIG.arrowSize * unit, CENTER_Y - CONFIG.arrowHalfWidth * unit);
    ctx.moveTo(WIDTH - CONFIG.padding * unit, CENTER_Y);
    ctx.lineTo(WIDTH - CONFIG.padding * unit - CONFIG.arrowSize * unit, CENTER_Y + CONFIG.arrowHalfWidth * unit);

    ctx.moveTo(CENTER_X, HEIGHT - CONFIG.padding * unit);
    ctx.lineTo(CENTER_X, CONFIG.padding * unit);
    ctx.lineTo(CENTER_X - CONFIG.arrowHalfWidth * unit, CONFIG.padding * unit + CONFIG.arrowSize * unit);
    ctx.moveTo(CENTER_X, CONFIG.padding * unit);
    ctx.lineTo(CENTER_X + CONFIG.arrowHalfWidth * unit, CONFIG.padding * unit + CONFIG.arrowSize * unit);
    ctx.stroke();

    ctx.fillText("x", WIDTH - (CONFIG.padding * unit) / 2, CENTER_Y - 12 * unit);
    ctx.fillText("y", CENTER_X + 12 * unit, (CONFIG.padding * unit) / 2);

    const marks = [
      { dx: -drawScale, dy: 0, factor: -1 },
      { dx: -drawScale / 2, dy: 0, factor: -0.5 },
      { dx: drawScale / 2, dy: 0, factor: 0.5 },
      { dx: drawScale, dy: 0, factor: 1 },
      { dx: 0, dy: -drawScale, factor: 1 },
      { dx: 0, dy: -drawScale / 2, factor: 0.5 },
      { dx: 0, dy: drawScale / 2, factor: -0.5 },
      { dx: 0, dy: drawScale, factor: -1 },
    ];

    ctx.beginPath();
    marks.forEach((mark) => {
      const x = CENTER_X + mark.dx;
      const y = CENTER_Y + mark.dy;
      const text = markLabel(mark.factor);

      if (mark.dy === 0) {
        ctx.moveTo(x, CENTER_Y - CONFIG.tickSize * unit);
        ctx.lineTo(x, CENTER_Y + CONFIG.tickSize * unit);
        ctx.fillText(text, x, CENTER_Y + CONFIG.labelOffset * unit);
      } else {
        ctx.moveTo(CENTER_X - CONFIG.tickSize * unit, y);
        ctx.lineTo(CENTER_X + CONFIG.tickSize * unit, y);
        ctx.fillText(text, CENTER_X - (CONFIG.labelOffset + 4) * unit, y);
      }
    });
    ctx.stroke();
  }

  function markLabel(factor) {
    if (!hasR) {
      if (factor === 1) return "R";
      if (factor === 0.5) return "R/2";
      if (factor === -1) return "-R";
      return "-R/2";
    }
    return numberFormatter.format(radius * factor);
  }

  function drawPoints() {
    if (points.length === 0 || !hasR) {
      return;
    }

    const green = getStyleColor("--color-green");
    const red = getStyleColor("--color-red");
    const textColor = getStyleColor("--text-main");

    points.forEach((point, index) => {
      const canvasX = CENTER_X + (point.x / radius) * drawScale;
      const canvasY = CENTER_Y - (point.y / radius) * drawScale;
      const isLast = index === points.length - 1;

      ctx.beginPath();
      ctx.arc(
        canvasX,
        canvasY,
        (isLast ? CONFIG.lastPointRadius : CONFIG.pointRadius) * unit,
        0,
        2 * Math.PI,
      );
      ctx.fillStyle = point.hit ? green : red;
      ctx.fill();
      ctx.strokeStyle = textColor;
      ctx.lineWidth = (isLast ? CONFIG.lastPointLineWidth : CONFIG.pointLineWidth) * unit;
      ctx.stroke();
    });
  }

  // возвращаем масштаб рисования в пикселях буфера: из него считаются клики и дотрисовка точки
  return drawScale;
}
