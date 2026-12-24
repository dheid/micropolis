// The public buildings and power plants of 3x3, 4x4 and 6x6 tiles. Each has one giant mark that says what it is for.
include("solid.px.js")
include("works.px.js")

function bolt(c, cx, cy, r, k = "K", bg = "x") { if (bg) { c.circ(cx, cy, r, bg); c.ring(cx, cy, r, k) } const s = r / 8; c.poly([cx + 2 * s, cy - 7 * s, cx - 5 * s, cy + 1.5 * s, cx - 0.5 * s, cy + 1.5 * s, cx - 2 * s, cy + 7 * s, cx + 5 * s, cy - 1.5 * s, cx + 0.5 * s, cy - 1.5 * s], k) }
function columns(c, x, yb, w, h, n) { for (let i = 0; i < n; i++) { const p = Math.round(x + (i * (w - 4)) / (n - 1)); c.rect(p, yb - h, 4, h, "w"); c.vline(p + 3, yb - h, h, "u"); c.hline(p - 1, yb - h, 6, "w"); c.hline(p - 1, yb - 1, 6, "v") } }
function steps(c, x, yb, w, n) { for (let i = 0; i < n; i++) { c.hline(x - i, yb + i * 2, w + 2 * i, "w"); c.hline(x - i, yb + i * 2 + 1, w + 2 * i, "u") } }
function clock(c, cx, cy, r) { c.circ(cx, cy, r, "J"); c.circ(cx, cy, r - 1.5, "W"); c.vline(cx, cy - Math.round(r * 0.6), Math.round(r * 0.6) + 1, "B"); c.hline(cx, cy, Math.round(r * 0.45) + 1, "B") }
function star(c, cx, cy, r, k, points = 5) { const p = []; for (let i = 0; i < points * 2; i++) { const a = -Math.PI / 2 + (i * Math.PI) / points, d = i % 2 ? r * 0.45 : r; p.push(cx + Math.cos(a) * d, cy + Math.sin(a) * d) } c.poly(p, k) }

function police(c) {
  lot(c, 3, "green", 2, 1); c.rect(6, 72, 84, 19, "z"); c.box(6, 72, 84, 19, "u")
  block(c, 10, 70, 76, 34, 26, WHITE, "RST"); c.rect(10, 58, 76, 5, "S"); c.hline(10, 57, 76, "R")
  windows(c, 14, 47, 4, 1, { w: 5, h: 6, dx: 7, seed: 3, lit: 0.6 }); windows(c, 58, 47, 4, 1, { w: 5, h: 6, dx: 7, seed: 5, lit: 0.6 })
  // the badge
  c.shade([48, 30, 17], 1); c.poly([31, 12, 48, 7, 65, 12, 65, 27, 58, 38, 48, 45, 38, 38, 31, 27], "J"); c.poly([33, 14, 48, 9, 63, 14, 63, 26, 57, 36, 48, 42, 39, 36, 33, 26], "K"); star(c, 48, 25, 12, "W"); c.circ(48, 25, 3, "S")
  door(c, 43, 70, 10, 11, "R"); c.rect(41, 57, 14, 3, "L"); for (const x of [15, 78]) { c.rect(x, 28, 4, 5, "D"); c.px(x, 28, "E"); c.rect(x - 1, 33, 6, 2, "u") } c.circ(76, 20, 0.1, "w")
  donutSign(c, 75, 86); for (const x of [16, 27, 38, 49]) { c.vline(x, 76, 13, "w") } dish(c, 18, 18)
}
function donutSign(c, cx, yb) { c.rect(cx - 1, yb - 8, 2, 8, "x"); c.circ(cx, yb - 11, 5, "3"); c.circ(cx, yb - 11, 4, "Z"); c.circ(cx, yb - 11, 1.4, "2"); c.px(cx - 2, yb - 13, "w"); c.px(cx + 2, yb - 10, "K"); c.px(cx + 1, yb - 14, "Q") }
function firestation(c) {
  lot(c, 3, "green", 2, 2); c.rect(8, 76, 58, 16, "z"); for (const x of [12, 30, 48]) for (let i = 0; i < 14; i += 4) c.hline(x + 1, 77 + i, 13, "K")
  block(c, 8, 76, 58, 34, 24, RED, DARK); for (const x of [11, 29, 47]) { gate(c, x, 76, 16, 15, "w"); windows(c, x + 2, 64, 3, 1, { w: 3, h: 3, dx: 5, seed: x, lit: 1 }) } c.hline(8, 57, 58, "w"); c.hline(8, 58, 58, "w")
  // the hose tower and the flame
  block(c, 69, 76, 19, 18, 50, RED, "FGH"); for (let y = 30; y < 62; y += 9) c.rect(76, y, 5, 6, y % 2 ? "L" : "N"); c.hline(69, 27, 19, "w"); door(c, 75, 76, 6, 9, "w"); c.circ(78, 16, 4, "K"); c.circ(78, 16, 2.5, "J")
  c.shade([40, 38, 14], 1); standing(c, 38, 45, 4, () => { c.poly([23, 34, 27, 18, 33, 23, 37, 4, 46, 17, 49, 12, 53, 34, 47, 45, 30, 45], "8"); c.poly([28, 35, 32, 26, 35, 29, 39, 14, 45, 26, 48, 34, 44, 44, 33, 44], "9"); c.poly([33, 38, 39, 26, 43, 37, 41, 44, 35, 44], "$") })
  c.rect(82, 86, 4, 6, "D"); c.rect(81, 84, 6, 2, "E"); c.rect(80, 87, 8, 2, "C"); tree(c, 75, 92, "bush")
}
function cityhall(c) {
  lot(c, 3, "green", 2, 3); path(c, 40, 78, 16, 14, "w"); block(c, 8, 72, 80, 30, 24, "vww", ROOF); windows(c, 12, 53, 4, 2, { w: 4, h: 6, dx: 6, dy: 9, seed: 6, lit: 0.5, sill: "v" }); windows(c, 62, 53, 4, 2, { w: 4, h: 6, dx: 6, dy: 9, seed: 8, lit: 0.5, sill: "v" })
  c.rect(34, 50, 28, 22, "v"); c.poly([31, 50, 48, 40, 65, 50], "w"); c.poly([37, 49, 48, 43, 59, 49], "K"); columns(c, 34, 72, 28, 20, 5); door(c, 44, 72, 7, 11, "O"); steps(c, 33, 72, 30, 3)
  c.shade([51, 32, 15], 1); cylinder(c, 48, 38, 13, 8, WHITE, WHITE, { bare: true, squash: 0.6 }); dome(c, 48, 21, 13, "NOPQ"); for (let i = -9; i <= 9; i += 6) c.vline(48 + i, 13 + Math.abs(i) / 2, 14, "O"); c.rect(46, 4, 4, 6, "K"); c.vline(47, 1, 4, "J")
  flag(c, 14, 30, 15, "D", "K"); flag(c, 78, 30, 15, "O", "w"); flowers(c, 10, 80, 26, 10, "DKZ", 4, 0.35); flowers(c, 60, 80, 26, 10, "DKZ", 5, 0.35); tree(c, 14, 92, "bush"); tree(c, 82, 92, "bush")
}
function dino(c, x, yb) {
  c.shade([x + 14, yb - 2, 13], 1); c.poly([x - 6, yb - 12, x + 10, yb - 18, x + 20, yb - 12, x + 20, yb - 5, x + 4, yb - 5], "k"); c.poly([x - 16, yb - 6, x + 4, yb - 15, x + 6, yb - 6], "j")
  c.poly([x + 14, yb - 14, x + 21, yb - 33, x + 27, yb - 33, x + 21, yb - 10], "k"); c.line(x + 15, yb - 14, x + 21, yb - 32, "l"); c.rect(x + 20, yb - 38, 13, 7, "k"); c.hline(x + 20, yb - 38, 13, "l"); c.rect(x + 25, yb - 36, 2, 2, "W"); c.px(x + 26, yb - 36, "B"); c.hline(x + 28, yb - 33, 5, "D")
  for (const [a, k] of [[2, "j"], [7, "k"], [13, "j"], [17, "k"]]) c.rect(x + a, yb - 7, 4, 7, k); for (let i = 0; i < 6; i++) c.poly([x - 6 + i * 4, yb - 13 - Math.min(i, 3) * 1.6, x - 4 + i * 4, yb - 17 - Math.min(i, 3) * 1.6, x - 2 + i * 4, yb - 13 - Math.min(i, 3) * 1.6], "G")
}
dino = upright(dino, 8)
function museum(c) {
  lot(c, 3, "green", 2, 4); block(c, 8, 58, 80, 28, 22, "vww", ROOF); c.rect(12, 40, 30, 12, "V"); c.box(12, 40, 30, 12, "K"); c.circ(20, 46, 3.5, "K"); c.poly([26, 50, 32, 42, 38, 50], "Q"); glassWall(c, 48, 38, 37, 20, { step: 7, mull: 6, lit: 0.55, seed: 9, frame: "w" })
  // the roof is a great skylight folded like paper
  for (let i = 0; i < 4; i++) { const x = 13 + i * 18; c.poly([x, 32, x + 9, 12, x + 9, 32], "Q"); c.poly([x + 9, 12, x + 18, 32, x + 9, 32], "O"); c.line(x + 9, 12, x + 9, 31, "w") }
  door(c, 20, 58, 12, 7, "O"); path(c, 20, 59, 12, 33, "w"); dino(c, 56, 88); tree(c, 13, 90, "round", 6); flowers(c, 36, 84, 12, 8, "DKZ", 3, 0.4)
}
function station(c) {
  lot(c, 3, "green", 2, 5); c.rect(5, 6, 86, 78, "7"); for (let y = 12; y < 84; y += 8) c.hline(5, y, 86, "6"); hedge(c, 5, 85, 34, 5); hedge(c, 57, 85, 34, 5)
  // the hall with its vault of glass behind the red front
  shadow(c, 10, 74, 76, 40, 28); raised(c, "block", [10, 74, 76, 26, 38], [48, 73], () => { for (let i = 0; i < 26; i++) c.hline(10, 10 + i, 76, i < 5 ? "Q" : i < 13 ? "P" : i < 21 ? "O" : "N"); for (let x = 10; x < 87; x += 9) c.vline(x, 10, 26, "w"); c.hline(10, 9, 76, "w"); c.hline(10, 22, 76, "w")
  c.rect(10, 36, 76, 38, "D"); c.vline(85, 36, 38, "C") }); c.hline(10, 36, 76, "w"); c.hline(10, 37, 76, "w"); for (const x of [14, 26, 62, 74]) { c.rect(x, 48, 8, 26, "w"); c.circ(x + 3.5, 48, 4, "w"); c.rect(x + 1, 48, 6, 25, "L"); c.circ(x + 3.5, 48, 3, "L"); c.vline(x + 4, 45, 28, "2"); c.hline(x + 1, 58, 6, "2") }
  raised(c, "upright", [74, 8], [48, 74], () => { c.rect(37, 28, 22, 46, "E"); c.vline(58, 28, 46, "C"); c.poly([35, 28, 48, 18, 61, 28], "w") }); clock(c, 48, 40, 9); c.rect(41, 56, 14, 18, "O"); c.vline(48, 56, 18, "w"); c.hline(41, 56, 14, "w"); c.rect(39, 51, 18, 4, "K"); planter(c, 14, 81); planter(c, 80, 81); bench(c, 28, 78); bench(c, 62, 78)
}
function planter(c, x, y, kind = "bush") { c.rect(x - 3, y - 1, 7, 4, "2"); c.hline(x - 3, y - 1, 7, "3"); tree(c, x, y, kind, 4) }
function stage(c) {
  lot(c, 3, "green", 2, 6)
  // seats in half rings around the stage, bright so that it reads as a theatre from afar
  for (let ring = 4; ring >= 0; ring--) for (let a = 6; a <= 174; a += 1) { const w = (a * Math.PI) / 180, d = 21 + ring * 5, x = 48 + Math.cos(w) * d * 1.05, y = 46 + Math.sin(w) * d * 0.92, aisle = Math.abs(a - 90) < 9 - ring || Math.abs(a - 45) < 2.5 || Math.abs(a - 135) < 2.5; if (y < 91) { c.rect(Math.round(x), Math.round(y), 2, 3, aisle ? "o" : "DGKPV"[ring]); if (!aisle && a % 6 < 2) c.px(Math.round(x), Math.round(y), "EH7QX"[ring]) } }
  // the shell: arches that grow to the front
  c.shade([54, 40, 30], 1); raised(c, "upright", [44, 20], [48, 43], () => { for (const [r, k] of [[31, "w"], [29, "O"], [26, "w"], [24, "P"], [20, "w"], [18, "Q"], [13, "x"]]) c.clip((x, y) => y < 44, () => c.ellipse(48, 42, r, r * 1.08, k)) })
  c.ellipse(48, 48, 21, 9, "2"); c.ellipse(48, 46, 21, 9, "4"); for (let i = -16; i <= 16; i += 4) c.vline(48 + i, 40, 12, "3"); c.rect(33, 36, 5, 8, "B"); c.circ(35, 40, 1.5, "u"); c.rect(58, 36, 5, 8, "B"); c.circ(60, 40, 1.5, "u"); star(c, 48, 21, 5, "K"); tree(c, 9, 26, "blossom", 5); tree(c, 87, 26, "blossom", 5)
}
function largePark(c) {
  lot(c, 3, "green", 2, 7); c.rect(3, 3, 90, 90, "b"); for (const [x, y] of [[20, 70], [70, 74], [76, 40], [14, 30]]) c.ellipse(x, y, 12, 7, "c")
  c.poly([42, 92, 52, 92, 58, 70, 78, 58, 92, 58, 92, 50, 76, 50, 54, 62, 42, 78], "o"); c.poly([2, 74, 2, 82, 26, 84, 44, 78, 44, 70, 26, 76], "o")
  c.ellipse(40, 38, 31, 23, "w"); c.ellipse(40, 38, 29, 21, "!"); c.ellipse(40, 39, 27, 18, "@"); c.ellipse(36, 34, 14, 6, "Q"); c.circ(40, 37, 5, "w"); c.circ(40, 37, 3, "Q"); c.vline(40, 25, 12, "w"); for (const s of [-1, 1]) { c.line(40, 25, 40 + s * 5, 28, "w"); c.line(40 + s * 5, 28, 40 + s * 7, 35, "w") }
  for (const [x, y] of [[20, 40], [56, 32], [53, 48]]) duck(c, x, y); bigDuckBoat(c, 26, 50); for (const [x, y] of [[14, 18], [24, 13], [70, 16], [82, 22], [84, 36]]) tree(c, x, y, "round", 6)
  tree(c, 74, 34, "blossom", 7); tree(c, 14, 70, "blossom", 7); tree(c, 84, 88, "round", 8); tree(c, 70, 90, "autumn", 6); tree(c, 14, 92, "round", 5); bench(c, 60, 74); bed(c, 24, 86, 14, 6, "DKZ", 2); parasol(c, 82, 68, "D"); parasol(c, 70, 72, "K")
}
function bigDuckBoat(c, x, y) { c.ellipse(x, y, 6, 3, "w"); c.rect(x + 4, y - 7, 2, 6, "w"); c.rect(x + 4, y - 8, 4, 2, "w"); c.px(x + 8, y - 7, "G"); c.rect(x - 2, y - 2, 4, 2, "D") }
function solarPlant(c) {
  c.rect(0, 0, 96, 96, "c"); c.box(0, 0, 96, 96, "K"); c.box(1, 1, 94, 94, "J"); flowers(c, 4, 4, 88, 88, "wKZ", 8, 0.05)
  for (let row = 0; row < 4; row++) for (let i = 0; i < (row === 3 ? 2 : 4); i++) { const x = 7 + i * 21, y = 7 + row * 21; c.shade([x + 2, y + 15, 19, 4], 1); c.rect(x + 3, y + 14, 2, 4, "t"); c.rect(x + 14, y + 14, 2, 4, "t"); c.rect(x, y, 19, 14, "S"); c.rect(x, y, 19, 7, "R"); for (let k = 0; k < 19; k += 6) c.vline(x + k, y, 14, "T"); c.hline(x, y, 19, "T"); c.hline(x, y + 7, 19, "T"); c.hline(x, y + 14, 19, "v") }
  block(c, 51, 90, 38, 14, 10, WHITE, "IJK"); bolt(c, 70, 72, 5, "x", null); c.circ(70, 73, 0.1, "x"); door(c, 55, 90, 5, 8, "O"); windows(c, 64, 82, 3, 1, { w: 5, h: 4, dx: 8, seed: 2, lit: 0.7 })
}
function wind(c, blades) {
  land(c); c.shade([17, 27, 30, 30, 31, 31, 17, 30], 1); standing(c, 16, 30, 3, () => { c.poly([14.6, 29, 15.4, 15, 17, 15, 17.8, 29], "w"); c.vline(17, 16, 13, "u"); c.ellipse(16, 29, 4, 2, "v"); c.rect(14, 12, 5, 4, "w"); c.hline(14, 15, 5, "u") }); flowers(c, 3, 20, 9, 9, "Kw", 2, 0.12)
  if (blades) for (const a of [-90, 30, 150]) { const w = (a * Math.PI) / 180, x = 16 + Math.cos(w) * 13, y = 14 + Math.sin(w) * 13, nx = -Math.sin(w), ny = Math.cos(w); c.poly([16 - nx, 14 - ny, 16 + nx * 2.4 + Math.cos(w) * 3, 14 + ny * 2.4 + Math.sin(w) * 3, x, y], "W"); c.line(16, 14, x, y, "v"); c.line(16 + Math.cos(w) * 10, 14 + Math.sin(w) * 10, x, y, "D") }
  if (blades) { c.rect(14, 12, 4, 4, "u"); c.rect(15, 13, 2, 2, "K") }
}
// The five landmarks that a city earns with its classes, one tile each, on the lawn of a small park.
function landmarkLot(c, seed) { c.rect(0, 0, T, T, "b"); for (const [x, y] of [[4, 5], [24, 3], [26, 13], [3, 16]]) c.hline(x, y, 3, "c"); c.rect(1, 25, 30, 6, "o"); c.hline(1, 30, 30, "n"); flowers(c, 1, 22, 6, 3, "DKZ", seed, 0.4); flowers(c, 26, 22, 5, 3, "DKZ", seed + 1, 0.4) }
function foundersStatue(c) {
  landmarkLot(c, 11); block(c, 9, 29, 14, 6, 8, WHITE, ROOF, { flat: true }); c.rect(12, 23, 8, 3, "K"); c.hline(12, 25, 8, "J")
  // both hands hold the plan of the city before the chest; no arm is raised, which would look like a salute
  standing(c, 16, 18, 4, () => { c.poly([11, 7, 21, 7, 21, 18, 11, 18], "G"); c.poly([11, 7, 14, 7, 13, 18, 11, 18], "H"); c.vline(20, 8, 10, "F"); c.hline(11, 14, 10, "F"); c.vline(16, 15, 3, "F"); c.rect(14, 6, 5, 1, "F"); c.rect(14, 1, 5, 5, "G"); c.rect(14, 1, 2, 4, "H"); c.vline(18, 2, 4, "F"); c.rect(13, 9, 6, 5, "w"); c.vline(18, 9, 5, "u"); c.hline(14, 10, 3, "u"); c.hline(14, 12, 3, "u"); c.rect(12, 11, 1, 2, "H"); c.rect(19, 11, 1, 2, "G") })
}
function grandFountain(c) {
  landmarkLot(c, 13); c.shade([18, 20, 13], 1); c.circ(15.5, 17, 13.5, "u"); c.circ(15.5, 16.5, 13.5, "w"); c.circ(15.5, 17, 11.5, "!"); c.circ(15.5, 17.6, 10.6, "@"); c.ring(15.5, 17, 8.5, "Q")
  cylinder(c, 16, 21, 5, 4, WHITE, "!@", { bare: true }); standing(c, 16, 14, 2, () => { c.rect(15, 3, 2, 11, "W"); c.rect(14, 2, 4, 2, "W") })
  for (const s of [-1, 1]) for (const [reach, top] of [[9, 4], [5, 2]]) for (let k = 0; k < 9; k++) { const t = k / 8; if (k % 3 !== 2) c.px(Math.round(15.5 + s * (1 + t * reach)), Math.round(top + 3 - Math.sin(t * 2.5) * 4 + t * 12), "W") }
}
function clockTower(c) {
  landmarkLot(c, 15); block(c, 10, 29, 12, 5, 18, BRICK, ROOF, { flat: true }); c.rect(9, 9, 14, 2, "w"); c.rect(9, 27, 14, 2, "v"); door(c, 14, 29, 4, 5, "1"); for (const x of [12, 18]) c.rect(x, 21, 2, 3, "L")
  standing(c, 16, 10, 5, () => { c.poly([8, 10, 16, 0, 24, 10], "O"); c.poly([8, 10, 16, 0, 15, 10], "Q"); c.hline(8, 9, 16, "N"); c.vline(16, 0, 2, "K") }); clock(c, 16, 15, 5)
}
function triumphalArch(c) {
  landmarkLot(c, 17); path(c, 12, 0, 8, T, "o"); block(c, 4, 29, 24, 6, 18, WHITE, ROOF, { flat: true }); c.rect(3, 12, 26, 2, "w"); c.hline(3, 14, 26, "u"); c.rect(6, 15, 20, 1, "J")
  c.rect(12, 20, 8, 9, "t"); c.ellipse(15.5, 20, 4, 4, "t"); c.rect(13, 21, 6, 8, "x"); c.ellipse(15.5, 21, 3, 3, "x"); c.rect(13, 26, 6, 3, "n"); for (const x of [5, 9, 21, 25]) { c.vline(x, 16, 13, "w"); c.vline(x + 1, 16, 13, "u") }
  standing(c, 16, 9, 4, () => { c.rect(8, 4, 16, 4, "J"); for (const x of [8, 12, 16, 20]) { c.rect(x, 2, 3, 5, "K"); c.px(x, 1, "K"); c.vline(x, 7, 2, "I"); c.vline(x + 2, 7, 2, "I") } c.hline(8, 7, 16, "I") })
}
function goldenObelisk(c) {
  landmarkLot(c, 19); c.shade([18, 25, 29, 27, 30, 30, 18, 29], 1); block(c, 7, 30, 18, 7, 3, WHITE, ROOF, { flat: true }); block(c, 10, 26, 12, 5, 3, WHITE, ROOF, { flat: true, bare: true })
  standing(c, 16, 23, 6, () => { c.poly([12, 23, 13.5, 5, 16, 0, 18.5, 5, 20, 23], "J"); c.poly([12, 23, 13.5, 5, 16, 0, 16, 23], "K"); c.vline(18, 6, 8, "I"); c.vline(19, 14, 9, "I"); c.hline(13, 5, 6, "I"); c.hline(12, 21, 8, "I") })
}
const LANDMARKS = [foundersStatue, grandFountain, clockTower, triumphalArch, goldenObelisk]
function yard(c, n, seed) { const s = n * T, r = rnd(seed); c.rect(0, 0, s, s, "z"); for (let i = 0; i < n * 5; i++) c.hline(6 + Math.floor(r() * (s - 18)), 6 + Math.floor(r() * (s - 12)), 4, "A"); c.box(0, 0, s, s, "K"); c.box(1, 1, s - 2, s - 2, "J") }
function transformer(c, x, yb) { block(c, x, yb, 14, 7, 8, "tuv", STONE); for (let i = 2; i < 12; i += 4) { c.vline(x + i, yb - 21, 6, "4"); c.px(x + i, yb - 22, "w"); c.hline(x + i - 1, yb - 19, 3, "2") } for (let i = 2; i < 13; i += 2) c.vline(x + i, yb - 6, 5, "t") }
function coal(c) {
  yard(c, 4, 21); block(c, 8, 74, 54, 34, 34, BRICK, DARK); windows(c, 13, 45, 6, 3, { w: 5, h: 6, dx: 8, dy: 9, seed: 7, lit: 0.6 }); bolt(c, 35, 23, 12); ac(c, 13, 12); ac(c, 13, 28)
  chimney(c, 80, 12, 74, 10, "234", "D"); chimney(c, 112, 12, 74, 10, "234", "D"); sawHall(c, 66, 92, 54, 18, 18, "FGH", "tuv", 2); gate(c, 72, 92, 16, 12); gate(c, 96, 92, 16, 12)
  heap(c, 28, 116, 22); heap(c, 50, 120, 13); c.line(36, 100, 64, 76, "J", 5); c.line(36, 100, 64, 76, "x", 2); c.rect(36, 98, 2, 12, "I"); transformer(c, 74, 118); transformer(c, 98, 118); rust(c, [[14, 66, 7], [56, 62, 9]])
}
function coolingTower(c, cx, yb, h, r) {
  const ry = 0.42; c.shade([cx + r, yb - r, cx + r + 10, yb - r + 8, cx + r + 4, yb + 5, cx, yb + 5], 1)
  for (let y = 0; y <= h; y++) { const t = y / h, half = r * (0.74 + 0.9 * (t - 0.68) ** 2 * (t < 0.68 ? 0.62 : 1.2)); for (let i = -Math.round(half); i < half; i++) { const u = i / half, e = Math.round(half * ry * Math.sqrt(Math.max(0, 1 - u * u))), k = u < -0.72 ? "v" : u < -0.12 ? "w" : u < 0.42 ? "v" : u < 0.78 ? "u" : "t"; c.vline(Math.round(cx + i), yb - r * ry - y + e, 2, t > 0.8 && t < 0.86 ? (u > 0.4 ? "C" : "D") : k) } }
  const top = yb - r * ry - h, half = r * (0.74 + 0.9 * 0.32 ** 2 * 1.2); c.ellipse(cx, top, half, half * ry * 1.35, "w"); c.ellipse(cx, top, half - 2, half * ry * 1.35 - 2, "t"); c.ellipse(cx, top + 2, half - 4, half * ry - 1, "B")
}
coolingTower = body(coolingTower, (cx, yb, h, r) => ["cylinder", [cx, Math.round(yb), r, h, Math.round(r * 0.42)], [cx, yb - 1]])
/** The sign of the atom; `phase` moves the electrons, which the map plays in four pictures. */
function atom(c, cx, cy, r, phase = 0) { for (const a of [0, Math.PI / 3, (2 * Math.PI) / 3]) { for (let i = 0; i < 60; i++) { const w = (i / 60) * 6.283, x = Math.cos(w) * r, y = Math.sin(w) * r * 0.36; c.px(Math.round(cx + x * Math.cos(a) - y * Math.sin(a)), Math.round(cy + x * Math.sin(a) + y * Math.cos(a)), "Q") } const w = (phase / 4) * 6.283 + a * 2, x = Math.cos(w) * r, y = Math.sin(w) * r * 0.36; c.rect(Math.round(cx + x * Math.cos(a) - y * Math.sin(a)) - 1, Math.round(cy + x * Math.sin(a) + y * Math.cos(a)) - 1, 3, 3, "L") } c.circ(cx, cy, 3, "K"); c.px(cx - 1, cy - 1, "W") }
function nuclear(c, phase = 0) {
  yard(c, 4, 31); c.rect(4, 4, 120, 46, "b"); coolingTower(c, 33, 60, 34, 25); coolingTower(c, 94, 60, 34, 25)
  block(c, 12, 120, 104, 32, 18, WHITE, ROOF); glassWall(c, 68, 104, 44, 13, { step: 6, mull: 5, lit: 0.5, seed: 12, frame: "w" }); c.hline(12, 101, 104, "O"); c.hline(12, 102, 104, "O"); gate(c, 18, 120, 14, 12, "P")
  // the reactor under its dome, with the atom on it
  cylinder(c, 48, 106, 21, 12, WHITE, WHITE, { squash: 0.7 }); dome(c, 48, 78, 20, "tuvw"); c.circ(48, 80, 13.5, "x"); atom(c, 48, 80, 12, phase); solar(c, 74, 74, 5, 6, 10); bolt(c, 106, 111, 0.1, "K", null); drums(c, 40, 126, 3)
}
function stadium(c, match, phase = 0) {
  lot(c, 4, "green", 2, 8); c.rect(4, 4, 120, 120, "b")
  const cx = 80, inside = (x, y, m, cy) => { const w = 44 - m, h = 52 - m, k = Math.max(6, 34 - m), dx = Math.max(0, Math.abs(x + 0.5 - cx) - (w - k)), dy = Math.max(0, Math.abs(y + 0.5 - cy) - (h - k)); return dx * dx + dy * dy < k * k }
  c.shade((x, y) => inside(x - 8, y - 16, 0, 62) && x > 90, 1)
  // the outer wall below the front of the stand, then the rows of seats down to the field
  const turn = (x, y) => ((Math.atan2((y - 60) * 0.85, x - cx) / 6.2832) * 24 + 24.5) % 24
  const aisle = (x, y) => turn(x, y) % 1 < 0.09
  // on the day of a match every block holds up its colors
  const banner = (x, y, m) => { const block = Math.floor(turn(x, y)), k = "KwDOKwDV"[block % 8]; return Math.floor(m / 4) % 2 ? k : { K: "M", w: "W", D: "E", O: "P", V: "X" }[k] }
  raised(c, "bowl", [cx, 60, 44, 52, 34, 10, 22], [cx, 0], () => { for (let y = 4; y < 127; y++) for (let x = 34; x < 126; x++) {
    if (inside(x, y, 0, 60)) { let m = 0; while (m < 24 && inside(x, y, m + 1, 60)) m++; c.px(x, y, m < 2 ? "w" : m < 21 ? (aisle(x, y) && m > 2 ? "u" : m % 4 === 2 ? "C" : match ? banner(x, y, m) : m < 11 ? "D" : "E") : m < 22 ? "w" : "c") } else for (let d = 1; d <= 10; d++) if (inside(x, y - d, 0, 60)) { c.px(x, y, d < 2 ? "t" : Math.floor((x + 1) / 4) % 2 ? "v" : d < 8 ? "O" : "u"); break }
  } })
  c.rect(60, 34, 40, 52, "G"); field(c); if (match) players(c, phase)
  for (const [x, y] of [[39, 24], [121, 24], [39, 123], [121, 123]]) { c.vline(x, y - 14, 16, "t"); c.rect(x - 4, y - 20, 9, 6, "u"); for (let i = 0; i < 6; i++) c.rect(x - 3 + (i % 3) * 3, y - 19 + Math.floor(i / 3) * 3, 2, 2, match ? "W" : "v") }
  path(c, 6, 60, 27, 8, "o"); block(c, 8, 46, 20, 12, 12, RED, WHITE); shopWindow(c, 10, 46, 16, 6); awning(c, 9, 36, 18, "K"); ball(c, 17, 88, 9); for (const [y, k] of [[22, "D"], [58, "K"], [112, "P"]]) flag(c, 7, y, 12, k, "w"); tree(c, 22, 116, "round", 7); tree(c, 12, 106, "bush"); tree(c, 26, 22, "round", 6); flowers(c, 6, 72, 20, 6, "DKZ", 2, 0.3)
}
function ball(c, cx, cy, r) { c.shade([cx + 4, cy + 4, r], 1); c.circ(cx, cy, r, "v"); c.circ(cx - 1, cy - 1, r - 1.5, "w"); c.circ(cx, cy, 2.6, "x"); for (let i = 0; i < 5; i++) { const a = -1.57 + (i * 6.283) / 5; c.line(cx + Math.cos(a) * 3, cy + Math.sin(a) * 3, cx + Math.cos(a) * 6, cy + Math.sin(a) * 6, "u"); c.circ(cx + Math.cos(a) * (r - 1.5), cy + Math.sin(a) * (r - 1.5), 1.4, "x") } }
ball = body(ball, (cx, cy, r) => ["ball", [cx, cy, r, r], [cx, cy + r - 1]])
function field(c) { for (let i = 0; i < 6; i++) c.rect(64, 36 + i * 8, 32, 8, i % 2 ? "k" : "l"); c.box(65, 37, 30, 46, "w"); c.hline(65, 59, 30, "w"); c.ring(80, 59, 5, "w"); c.box(73, 37, 14, 7, "w"); c.box(73, 76, 14, 7, "w") }
/** The match: only the ball and its shadow fly from goal to goal, eight pictures for the way there and back. */
function players(c, phase) { const t = phase / 8, y = 59 - Math.cos(t * 6.283) * 18, up = Math.abs(Math.sin(t * 12.566)) * 6, x = 80 + Math.sin(t * 6.283) * 7; c.rect(Math.round(x) - 1, Math.round(y) + 1, 4, 2, "j"); c.circ(Math.round(x), Math.round(y - up), 2, "W"); c.px(Math.round(x), Math.round(y - up), "B") }
// only the legs throw a shadow: the beams and the ropes are thinner than a step of the light, so theirs would be dots
function crane(c, x, yb, k) { c.shade([x + 4, yb - 4, 20, 6], 1); for (const dx of [0, 14]) { c.rect(x + dx, yb - 30, 3, 30, k); c.vline(x + dx + 2, yb - 30, 30, "C") } flat(c, () => { c.line(x + 2, yb - 14, x + 14, yb - 28, k) }); flat(c, () => { c.rect(x - 4, yb - 34, 25, 4, k); c.hline(x - 4, yb - 34, 25, "E"); c.rect(x + 20, yb - 38, 14, 3, k); c.line(x + 8, yb - 44, x + 32, yb - 37, "C"); c.line(x + 8, yb - 44, x - 3, yb - 34, "C"); c.vline(x + 28, yb - 35, 10, "B") }); c.rect(x + 4, yb - 30, 7, 5, "L") }
crane = upright(crane, 4)
function seaport(c) {
  const s = 128, r = rnd(12); c.rect(0, 0, s, s, "6"); for (let y = 8; y < s; y += 8) c.hline(0, y, s, "5"); for (let y = 0; y < s; y += 8) for (let x = (y / 8) % 2 ? 4 : 12; x < s; x += 16) c.vline(x, y, 8, "5")
  c.box(0, 0, s, s, "p"); c.box(1, 1, s - 2, s - 2, "q"); c.box(2, 2, s - 4, s - 4, "w"); c.box(3, 3, s - 6, s - 6, "t"); for (let i = 14; i < s; i += 20) for (const [x, y] of [[i, 5], [i, s - 8], [5, i], [s - 8, i]]) { c.rect(x, y, 3, 3, "x"); c.px(x, y, "u") }
  block(c, 10, 70, 58, 34, 20, "NOP", ROOF); gate(c, 15, 70, 14, 13, "v"); gate(c, 33, 70, 14, 13, "v"); windows(c, 52, 54, 2, 1, { w: 5, h: 5, dx: 7, seed: 5, lit: 1 }); door(c, 55, 70, 6, 8, "K")
  // the anchor
  c.shade([42, 34, 12], 1); c.ring(39, 20, 3, "R"); c.ring(39, 20, 2, "R"); c.rect(38, 22, 3, 24, "R"); c.rect(32, 26, 15, 3, "R"); for (let a = 20; a <= 160; a += 2) { const w = (a * Math.PI) / 180; c.rect(Math.round(39 + Math.cos(w) * 12), Math.round(35 + Math.sin(w) * 10), 3, 3, "R") } c.poly([24, 38, 27, 31, 32, 39], "R"); c.poly([55, 38, 52, 31, 47, 39], "R")
  const ks = ["CDE", "NOP", "IJK", "UVX", "FGH", "jkl"]; for (let row = 0; row < 3; row++) for (let i = 0; i < 3; i++) { const n = 1 + Math.floor(r() * 2.6); for (let l = 0; l < n; l++) container(c, 10 + i * 20, 94 + row * 13 - l * 6, 18, ks[Math.floor(r() * 6)], 6, 7) }
  crane(c, 80, 58, "D"); crane(c, 80, 112, "J"); container(c, 84, 72, 18, "UVX"); container(c, 100, 122, 18, "NOP"); cylinder(c, 114, 86, 7, 26, WHITE, "CDE", { squash: 0.7 }); c.hline(107, 70, 14, "D"); c.hline(107, 71, 14, "D"); c.hline(107, 80, 14, "D"); c.hline(107, 81, 14, "D"); standing(c, 114, 56, 6, () => { c.rect(110, 49, 9, 7, "L"); c.vline(114, 49, 7, "x"); c.poly([108, 49, 114.5, 43, 121, 49], "D") })
}
function parked(c, x, y, angle, tail) { c.shade([x - 14, y + 4, 32, 10], 1); raised(c, "slab", [6], [x, y], () => solid(c, x, y, angle, 24, (f, r, z) => { const k = airliner(f, r, z); return k === "CDE" ? tail : k }, { scale: 0.48, reach: 24 })) }
/**
 * The control tower with the radar on its roof; eight pictures turn the dish once. It stands inside the third tile of the
 * top row, from which `TileHeights` throws the long shadow, and that tile is the one that moves. The asphalt of the apron
 * fills the tile, because the shade at the foot of a building follows the border of its tile.
 */
function tower(c, phase) {
  const a = (phase / 8) * 6.283, w = Math.abs(Math.cos(a)) * 7, front = Math.sin(a) >= 0
  c.rect(64, 2, 32, 30, "z"); c.box(64, 2, 32, 30, "A")
  cylinder(c, 80, 31, 5, 14, WHITE, WHITE, { squash: 0.5 }); c.rect(75, 25, 10, 2, "D"); c.rect(83, 25, 2, 2, "C")
  cylinder(c, 80, 20, 10, 6, GLASS, ROOF, { bare: true, squash: 0.35 })
  for (const [x, y] of [[-9, 12], [-5, 13], [-1, 14], [3, 13], [7, 12]]) c.rect(80 + x, y, 2, 4, "L")
  standing(c, 80, 11, 2, () => { c.rect(79, 7, 2, 4, "D"); c.ellipse(79.5, 5, Math.max(1.5, w), 3.4, front ? "w" : "u") })
  if (front) { c.ellipse(79.5, 5, Math.max(0.5, w - 1.5), 2, "u"); c.rect(79, 4, 2, 2, "D") }
}
function airport(c, phase = 0) {
  const s = 192; lot(c, 6, "green", 2, 9); c.box(0, 0, s, s, "K"); c.box(1, 1, s - 2, s - 2, "J")
  c.rect(4, 32, 184, 32, "y"); c.box(4, 32, 184, 32, "A"); for (let x = 32; x < 164; x += 14) c.rect(x, 47, 8, 2, "W"); for (const x of [9, 173]) for (let y = 36; y < 61; y += 5) c.rect(x, y, 10, 3, "W"); for (let x = 8; x < 188; x += 12) { c.px(x, 33, "L"); c.px(x, 62, "L") }
  c.rect(8, 76, 176, 46, "z"); c.rect(18, 62, 22, 16, "z"); c.rect(150, 62, 22, 16, "z"); c.hline(12, 80, 168, "K"); for (const x of [29, 161]) c.vline(x, 62, 18, "K"); for (const x of [36, 76, 116]) c.vline(x, 80, 38, "K"); tower(c, phase)
  parked(c, 36, 98, 180, "CDE"); parked(c, 76, 98, 180, "IJK"); parked(c, 116, 98, 180, "UVX")
  // the terminal with its wavy roof and the bridges to the airplanes
  shadow(c, 10, 168, 124, 36, 22); raised(c, "block", [10, 168, 124, 26, 18], [72, 167], () => { for (let i = 0; i < 124; i++) { const k = i % 31; const y = 124 + Math.round(Math.sin((k / 31) * 3.14) * -4); c.vline(10 + i, y, 150 - y, k < 7 ? "w" : k < 18 ? "v" : k < 27 ? "u" : "t") } }); for (const x of [36, 76, 116]) { c.rect(x + 6, 108, 5, 16, "O"); c.vline(x + 6, 108, 16, "Q") }
  raised(c, "block", [10, 168, 124, 26, 18], [72, 168], () => c.rect(10, 150, 124, 18, "O")); glassWall(c, 10, 150, 124, 18, { step: 9, mull: 6, lit: 0.45, seed: 8, frame: "w" }); c.rect(60, 157, 24, 11, "L"); c.vline(72, 157, 11, "O"); c.hline(10, 149, 124, "w"); planeSign(c, 72, 137)
  tree(c, 152, 142, "round", 6); tree(c, 178, 146, "blossom", 6); bed(c, 148, 156, 36, 6, "DKZ", 6)
  gable(c, 168, 118, 18, 18, 12, "vww", "NOP"); gate(c, 171, 118, 12, 10); path(c, 8, 172, 176, 8, "w"); for (const x of [16, 40, 104, 128, 176]) tree(c, x, 189, x % 3 ? "round" : "blossom", 6); bed(c, 56, 183, 32, 6, "DKZ", 6)
  c.vline(178, 8, 18, "t"); c.poly([179, 8, 190, 10, 190, 13, 179, 16], "G"); c.rect(183, 9, 2, 7, "w"); tree(c, 14, 26, "round", 6); tree(c, 32, 24, "round", 6); tree(c, 120, 26, "round", 6); tree(c, 140, 24, "blossom", 6)
}
function planeSign(c, x, y) { c.circ(x, y, 9, "D"); c.ring(x, y, 9, "w"); c.poly([x - 1, y - 7, x + 1, y - 7, x + 1, y - 2, x + 7, y + 2, x + 7, y + 3, x + 1, y + 2, x + 1, y + 5, x + 3, y + 7, x - 3, y + 7, x - 1, y + 5, x - 1, y + 2, x - 7, y + 3, x - 7, y + 2, x - 1, y - 2], "W") }
