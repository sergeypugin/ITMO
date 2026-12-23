export function drawShape(ctx, { centerX, centerY, scale, getStyleColor }) {
  ctx.fillStyle = getStyleColor("--graph-figure");

  // Треугольник во II четверти: (-R/2, 0), (0, 0), (0, R/2)
  ctx.beginPath();
  ctx.moveTo(centerX, centerY);
  ctx.lineTo(centerX - scale / 2, centerY);
  ctx.lineTo(centerX, centerY - scale / 2);
  ctx.closePath();
  ctx.fill();

  // Четверть круга радиуса R/2 в I четверти
  ctx.beginPath();
  ctx.moveTo(centerX, centerY);
  ctx.arc(centerX, centerY, scale / 2, -Math.PI / 2, 0);
  ctx.closePath();
  ctx.fill();

  // Прямоугольник в IV четверти: от 0 до R/2 по X, от 0 до -R по Y
  ctx.fillRect(centerX, centerY, scale / 2, scale);
}
