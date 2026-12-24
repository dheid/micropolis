// tiles/ind_zones.png: the industrial zones. Asphalt with a striped edge and chimneys say "industry". The mouths of the
// chimneys lie where the smoke of the map rises (16 | 12 of a tile whose picture loops, see docs/ART_DIRECTION.md).
if (typeof T === "undefined") include("kit.px.js")

/** A hall with a saw-tooth roof: panes that look north, then the slope behind them. */
function sawHall(c, x, yb, w, d, h, wall, roof, bays) {
  shadow(c, x, yb, w, d, h); const top = yb - h - d, b = d / bays
  c.rect(x, yb - h, w, h, mid(wall)); c.vline(x, yb - h, h, up(wall)); c.vline(x + w - 1, yb - h, h, lo(wall))
  for (let i = 0; i < bays; i++) { const y = Math.round(top + i * b), e = Math.round(top + (i + 1) * b); c.rect(x, y, w, e - y, mid(roof)); c.hline(x, y, w, hi(roof)); c.rect(x + 1, e - 4, w - 2, 3, "P"); c.hline(x + 1, e - 4, w - 2, "Q"); for (let k = 6; k < w - 1; k += 6) c.vline(x + k, e - 4, 3, "N"); c.hline(x, e - 1, w, lo(roof)) }
  c.hline(x, yb - h, w, lo(wall))
}
function gate(c, x, yb, w, h, k = "u") { c.rect(x, yb - h, w, h, k); for (let y = yb - h + 1; y < yb; y += 2) c.hline(x, y, w, "t"); c.box(x - 1, yb - h - 1, w + 2, h + 1, "J") }
function tank(c, cx, yb, r, h, wall, band) { cylinder(c, cx, yb, r, h, wall, wall, { squash: 0.6 }); if (band) for (let i = -r; i < r; i++) { const e = Math.round(r * 0.6 * Math.sqrt(1 - ((i + 0.5) / r) ** 2)); c.vline(cx + i, yb - Math.round(r * 0.6) - (h >> 1) + e - 1, 3, band) } }
function sludge(c, cx, cy, rx, ry) { c.ellipse(cx, cy, rx + 1.5, ry + 1.5, "1"); c.ellipse(cx, cy, rx, ry, "+"); c.ellipse(cx - 1, cy - 1, rx * 0.7, ry * 0.6, "*"); c.circ(cx + rx * 0.4, cy + ry * 0.3, 1.5, "*"); c.px(cx - rx * 0.4, cy - 1, "7") }
function heap(c, cx, yb, r, k = "Bxy") { c.poly([cx - r, yb, cx - r * 0.4, yb - r * 0.8, cx + r * 0.3, yb - r * 0.9, cx + r, yb], k[0]); c.poly([cx - r, yb, cx - r * 0.4, yb - r * 0.8, cx + r * 0.1, yb - r * 0.8, cx - r * 0.2, yb], k[1]); for (const [a, b] of [[-0.4, 0.5], [0.1, 0.3], [-0.6, 0.2], [0.4, 0.4]]) c.rect(cx + a * r, yb - b * r, 2, 1, k[2]) }
function drums(c, x, yb, n) { for (let i = 0; i < n; i++) drum(c, x + i * 5, yb + (i % 2), i % 3 === 1 ? "+**" : i % 3 ? BLUE : YELLOW) }
function rust(c, list) { for (const [x, y, h] of list) { c.vline(x, y, h, "F"); c.vline(x + 1, y, h >> 1, "G") } }
function gear(c, cx, cy, r, k, hole = "x") { for (let i = 0; i < 8; i++) { const a = (i * Math.PI) / 4; c.rect(Math.round(cx + Math.cos(a) * r) - 2, Math.round(cy + Math.sin(a) * r) - 2, 4, 4, k) } c.circ(cx - 0.5, cy - 0.5, r, k); c.circ(cx - 0.5, cy - 0.5, r * 0.42, hole) }
function bigDuck(c, cx, yb) { c.shade([cx + 5, yb - 3, 10], 1); c.ellipse(cx - 2, yb - 7, 13, 7, "K"); c.ellipse(cx - 4, yb - 5, 9, 4, "J"); c.circ(cx + 5, yb - 17, 7, "K"); c.poly([cx - 15, yb - 12, cx - 17, yb - 17, cx - 9, yb - 12], "K"); c.rect(cx + 11, yb - 17, 6, 2, "G"); c.rect(cx + 11, yb - 15, 5, 2, "F"); c.rect(cx + 6, yb - 20, 2, 3, "B"); c.px(cx + 6, yb - 20, "W"); c.hline(cx - 8, yb - 9, 7, "M") }
function rocket(c, cx, yb) { c.poly([cx - 5, yb - 26, cx, yb - 38, cx + 5, yb - 26], "D"); c.rect(cx - 5, yb - 26, 10, 22, "w"); c.vline(cx + 3, yb - 26, 22, "u"); c.vline(cx + 4, yb - 26, 22, "t"); c.circ(cx - 0.5, yb - 20, 2.4, "O"); c.px(cx - 1, yb - 21, "Q"); c.poly([cx - 5, yb - 12, cx - 10, yb - 2, cx - 5, yb - 4], "D"); c.poly([cx + 5, yb - 12, cx + 10, yb - 2, cx + 5, yb - 4], "C"); c.rect(cx - 5, yb - 9, 10, 2, "D"); c.rect(cx - 3, yb - 4, 6, 3, "x") }
function lamp(c, x, y, on) { c.rect(x, y, 2, 2, on ? "E" : "C") }

// what of these stands up, for the height pictures
sawHall = body(sawHall, (x, yb, w, d, h, wall, roof, bays) => ["saw_hall", [x, yb, w, d, h, bays], [x + (w >> 1), yb - 1]])
heap = body(heap, (cx, yb, r) => ["heap", [cx, yb, r], [cx, yb - 1]])
bigDuck = upright(bigDuck, 10); rocket = upright(rocket, 10)

const OLD = [
  (c, phase = 0) => {
    sawHall(c, 28, 60, 56, 30, 16, BRICK, "FGH", 3); windows(c, 32, 48, 5, 1, { w: 5, h: 5, dx: 8, seed: 3, lit: 0.6 }); gate(c, 72, 60, 9, 10)
    block(c, 7, 62, 19, 16, 14, BRICK, "123"); windows(c, 10, 51, 2, 1, { w: 4, h: 5, dx: 8, seed: 5, lit: 1 }); chimney(c, 16, 12, 44, 5, "234", "D"); lamp(c, 22, 18, phase % 4 < 2)
    heap(c, 24, 88, 13, "FGH"); c.rect(18, 80, 6, 2, "u"); c.rect(27, 82, 3, 4, "P"); sludge(c, 60, 78, 15, 7); drums(c, 78, 90, 2); rust(c, [[34, 54, 5], [60, 52, 7]])
  },
  (c) => {
    sawHall(c, 9, 52, 56, 34, 13, "FGH", "tuv", 4); gate(c, 16, 52, 11, 9); gate(c, 34, 52, 11, 9); windows(c, 50, 43, 2, 1, { w: 5, h: 4, dx: 7, seed: 2, lit: 1 }); chimney(c, 80, 12, 54, 6, "234", "D")
    tank(c, 20, 86, 9, 12, "FGH", "F"); tank(c, 42, 86, 9, 12, "FGH", "F"); pipe(c, 26, 70, 40, "FGH"); sludge(c, 72, 78, 14, 9); drums(c, 54, 92, 2)
  },
  (c) => {
    chimney(c, 80, 12, 58, 7, "234", "D"); tank(c, 19, 46, 11, 22, "tuv", "F"); tank(c, 45, 46, 11, 22, "FGH", "3"); for (let i = 0; i < 9; i++) c.px(32 + i, 22 + (i % 2), "K")
    block(c, 9, 84, 50, 16, 18, BRICK, DARK); windows(c, 13, 69, 6, 1, { w: 4, h: 4, dx: 6, seed: 6, lit: 0.6 }); gate(c, 15, 84, 12, 9); gate(c, 36, 84, 12, 9); pipeDown(c, 29, 34, 20, "FGH"); pipe(c, 29, 52, 48, "FGH"); pipe(c, 56, 60, 30, "+*7"); pipeDown(c, 72, 60, 14, "+*7"); sludge(c, 75, 80, 12, 7); rust(c, [[14, 30, 8], [26, 28, 6]])
  },
  (c) => {
    block(c, 9, 62, 28, 26, 28, BRICK, "123"); windows(c, 13, 38, 3, 3, { w: 5, h: 5, dx: 8, seed: 9, lit: 0.6 }); ac(c, 14, 14); ac(c, 24, 20)
    chimney(c, 48, 12, 58, 7, "234", "D"); chimney(c, 80, 12, 58, 7, "234", "D"); sawHall(c, 40, 82, 48, 22, 16, "FGH", "tuv", 2); gate(c, 46, 82, 13, 10); gate(c, 66, 82, 13, 10); heap(c, 22, 88, 14); c.line(26, 76, 40, 62, "J", 3); c.line(27, 77, 41, 63, "x", 1); drums(c, 41, 92, 3)
  },
]
const NEW = [
  (c) => {
    block(c, 10, 60, 60, 28, 18, WHITE, ROOF); glassWall(c, 13, 45, 30, 13, { step: 6, mull: 5, lit: 0.5, seed: 4, frame: "w" }); gate(c, 50, 60, 14, 12, "P"); solar(c, 14, 18, 5, 5, 9); c.rect(10, 41, 60, 2, "O"); gear(c, 57, 26, 7, "J", "u"); chimney(c, 80, 12, 54, 5, WHITE, "O")
    container(c, 14, 84, 20, "NOP"); container(c, 38, 84, 20, "FGH"); container(c, 16, 74, 20, "UVX"); tree(c, 78, 86, "round", 6); drums(c, 64, 88, 2)
  },
  (c) => {
    // the rubber duck works
    block(c, 10, 72, 56, 34, 22, "NOP", ROOF); bigDuck(c, 38, 45); windows(c, 14, 54, 7, 1, { w: 5, h: 5, dx: 7, seed: 12, lit: 0.6 }); gate(c, 20, 72, 12, 9, "v"); gate(c, 42, 72, 12, 9, "v"); chimney(c, 80, 12, 60, 6, WHITE, "K"); tank(c, 80, 84, 7, 12, "IJK")
    for (let i = 0; i < 5; i++) { c.rect(10 + i * 11, 82, 11, 5, "x"); c.hline(10 + i * 11, 82, 11, "z"); duck(c, 13 + i * 11, 80) }
  },
  (c) => {
    // chips: a gold and green board on a white hall
    block(c, 8, 80, 34, 34, 26, WHITE, ROOF); c.rect(13, 25, 24, 24, "j"); c.box(13, 25, 24, 24, "l"); c.rect(19, 31, 12, 12, "x"); c.rect(23, 35, 4, 4, "K"); for (let i = 0; i < 5; i++) { c.vline(17 + i * 4, 21, 4, "K"); c.vline(17 + i * 4, 49, 3, "K"); c.hline(9, 28 + i * 4, 4, "K"); c.hline(37, 28 + i * 4, 4, "K") } glassWall(c, 11, 58, 28, 14, { lit: 0.5, seed: 14, frame: "w" }); gate(c, 18, 80, 12, 7, "P")
    chimney(c, 48, 12, 54, 5, WHITE, "O"); chimney(c, 80, 12, 54, 5, WHITE, "O"); tank(c, 64, 46, 8, 16, WHITE, "O"); block(c, 47, 86, 40, 20, 18, WHITE, ROOF); glassWall(c, 50, 70, 34, 14, { lit: 0.5, seed: 17, frame: "w" }); solar(c, 51, 52, 5, 5, 11); tree(c, 16, 91, "bush")
  },
  (c) => {
    // the rocket works
    block(c, 9, 82, 34, 26, 44, WHITE, ROOF); glassWall(c, 12, 42, 28, 24, { lit: 0.45, seed: 19, frame: "w" }); c.rect(9, 68, 34, 3, "O"); gate(c, 17, 82, 17, 10, "P"); helipad(c, 26, 25, 9)
    c.shade([62, 40, 8], 1); c.circ(58, 78, 12, "y"); c.ring(58, 78, 11, "K"); rocket(c, 58, 80); c.rect(66, 44, 3, 38, "D"); for (let y = 46; y < 80; y += 5) c.hline(63, y, 5, "E"); chimney(c, 80, 12, 58, 6, WHITE, "O"); dome(c, 58, 24, 9, WHITE); c.hline(50, 26, 17, "O"); tank(c, 82, 84, 6, 12, "NOP")
  },
]
function emptyWorks(c) { lot(c, 3, "works", 1, 8); board(c, 31, 66, "IJK", (k, x, y) => gear(k, x, y, 8, "B", "J")); for (const [x, y] of [[12, 20], [72, 20], [12, 84], [72, 84]]) { c.rect(x, y - 5, 13, 4, "w"); for (let i = 0; i < 13; i += 4) c.rect(x + i, y - 5, 2, 4, "D"); c.vline(x + 1, y - 1, 3, "t"); c.vline(x + 11, y - 1, 3, "t") } heap(c, 76, 60, 9, "mno") }
sprite("i_empty", { w: 96, h: 96 }, (c) => emptyWorks(c))
const KINDS_OF_WORKS = [OLD, NEW]
KINDS_OF_WORKS.forEach((list, v) => list.forEach((draw, d) => sprite(`i_${v}${d}`, { w: 96, h: 96 }, (c) => { lot(c, 3, "works", v, 60 + v * 4 + d); draw(c) })))
sheet("ind_zones", ["i_empty", ...KINDS_OF_WORKS.flatMap((l, v) => l.map((_, d) => `i_${v}${d}`))], { cols: 1, pad: 0 })
