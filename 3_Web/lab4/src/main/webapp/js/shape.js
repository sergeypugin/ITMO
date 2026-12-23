export function drawShape(ctx, { centerX, centerY, scale, getStyleColor }) {
  ctx.fillStyle = getStyleColor("--graph-figure");

  ctx.beginPath();
  ctx.arc(centerX, centerY, scale / 2, Math.PI, 2 * Math.PI);
  ctx.closePath();
  ctx.fill();

  ctx.fillRect(centerX, centerY, scale / 2, scale);
}
