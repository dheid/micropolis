// icons/ic*.png: the tools in three states. All show the thing itself in the projection of the map, no letters.
// Normal: a raised dark button. Selected (hi): bright ground inside a thick light frame. Flat: a light card without edge.
// The states differ in brightness and frame, so nobody has to tell them apart by color.
include("public.px.js")

function button(c, w, h, state, ramp, ground) {
  if (state === "") { c.rect(0, 0, w, h, "B"); c.rect(1, 1, w - 2, h - 2, mid(ramp)); c.hline(1, 1, w - 2, hi(ramp)); c.vline(1, 1, h - 2, hi(ramp)); c.hline(1, h - 2, w - 2, lo(ramp)); c.vline(w - 2, 1, h - 2, lo(ramp)); c.rect(3, 3, w - 6, h - 6, "y"); c.hline(3, 3, w - 6, "x"); c.vline(3, 3, h - 6, "x") }
  if (state === "hi") { c.rect(0, 0, w, h, mid(ramp)); c.rect(1, 1, w - 2, h - 2, "W"); c.rect(3, 3, w - 6, h - 6, ground) }
  if (state === "flat") { c.rect(0, 0, w, h, mid(ramp)); c.rect(2, 2, w - 4, h - 4, "7") }
}
/**
 * The line around the motif on the card and on the bright ground, so that it stands out from them by 3:1: dark,
 * light on a dark ground, none on the night sky of the flame, which needs none. The raised button keeps its motif bare.
 */
function inkOn(ground) { if (ground === "x") return null; return "jz".includes(ground) ? "W" : "B" }
/** Draws the motif with `draw` and then the line in `ink` on the ground around the pixels it changed. */
function outlined(c, w, h, ink, draw) {
  const inner = []
  for (let y = 3; y < h - 3; y++) for (let x = 3; x < w - 3; x++) inner.push([x, y])
  const bare = new Map(inner.map(([x, y]) => [x + "," + y, c.get(x, y)]))
  draw()
  const drawn = new Set(inner.filter(([x, y]) => c.get(x, y) !== bare.get(x + "," + y)).map(([x, y]) => x + "," + y))
  for (const [x, y] of inner) if (!drawn.has(x + "," + y) && [[1, 0], [-1, 0], [0, 1], [0, -1]].some(([u, v]) => drawn.has(x + u + "," + (y + v)))) c.px(x, y, ink)
}
function tool(name, w, h, ramp, ground, draw) {
  for (const state of ["", "hi", "flat"]) sprite(name + state, { w, h }, (c) => {
    button(c, w, h, state, ramp, ground)
    const ink = state === "" ? null : inkOn(state === "hi" ? ground : "7")
    c.clip([3, 3, w - 6, h - 6], () => (ink ? outlined(c, w, h, ink, () => draw(c, state)) : draw(c, state)))
  })
}
const CARE = "NOP", ZONE_HOME = "jkl", ZONE_SHOP = "OPQ", ZONE_WORK = "IJK", POWER = "FGH", WAY = "tuv"

function cottageIcon(c, x, yb, w) { gable(c, x, yb, w, 13, 9, CREAM, RED); door(c, x + 8, yb, 4, 7, "1"); c.rect(x + 2, yb - 6, 4, 4, "L"); c.rect(x + w - 5, yb - 6, 4, 4, "L"); c.rect(x + w - 6, yb - 25, 3, 5, "2") }
function heartIcon(c, x, y) { c.rect(x - 3, y - 1, 3, 3, "D"); c.rect(x + 1, y - 1, 3, 3, "D"); c.rect(x - 2, y + 1, 5, 2, "D"); c.rect(x - 1, y + 3, 3, 1, "D"); c.px(x, y, "D") }
function bagIcon(c, cx, yb) { c.rect(cx - 8, yb - 13, 16, 13, "K"); c.vline(cx + 7, yb - 13, 13, "J"); c.hline(cx - 8, yb - 1, 16, "J"); c.ring(cx - 0.5, yb - 13, 4, "w"); c.rect(cx - 5, yb - 13, 10, 5, "K"); heartIcon(c, cx - 1, yb - 7) }

tool("icres", 34, 50, ZONE_HOME, "c", (c) => { block(c, 5, 27, 13, 6, 14, CREAM, DARK, { flat: true }); windows(c, 7, 15, 2, 2, { w: 3, h: 4, dx: 5, dy: 6, lit: 0.6, seed: 2 }); cottageIcon(c, 8, 45, 19); tree(c, 26, 26, "round", 5) })
tool("iccom", 34, 50, ZONE_SHOP, "v", (c) => { block(c, 5, 45, 24, 10, 15, PINK, DARK); shopWindow(c, 7, 45, 20, 7); awning(c, 5, 32, 24, "D"); door(c, 15, 45, 5, 7, "O"); bagIcon(c, 17, 24) })
tool("icind", 34, 50, ZONE_WORK, "z", (c) => { chimney(c, 10, 8, 32, 4, "234", "D"); chimney(c, 22, 8, 32, 4, "234", "D"); sawHall(c, 5, 46, 24, 14, 11, "FGH", "tuv", 2); gate(c, 9, 46, 8, 7); c.rect(21, 38, 5, 5, "L") })
tool("icpol", 34, 34, CARE, "T", (c) => { c.poly([6, 7, 17, 4, 28, 7, 28, 17, 24, 25, 17, 30, 10, 25, 6, 17], "I"); c.poly([7, 8, 17, 5, 27, 8, 27, 17, 23, 24, 17, 29, 11, 24, 7, 17], "K"); star(c, 17, 16, 8, "W"); c.circ(17, 16, 2, "S") })
tool("icfire", 34, 34, CARE, "x", (c) => { const p = (list) => list.map((v, i) => (i % 2 ? (v - 25) * 0.62 + 17.5 : (v - 38) * 0.62 + 17)); c.poly(p([23, 34, 27, 18, 33, 23, 37, 4, 46, 17, 49, 12, 53, 34, 47, 45, 30, 45]), "8"); c.poly(p([28, 35, 32, 26, 35, 29, 39, 14, 45, 26, 48, 34, 44, 44, 33, 44]), "9"); c.poly(p([33, 38, 39, 26, 43, 37, 41, 44, 35, 44]), "$") })
tool("iccityhall", 34, 34, CARE, "c", (c) => { block(c, 5, 29, 24, 7, 11, WHITE, ROOF, { flat: true }); for (let i = 0; i < 5; i++) c.rect(7 + i * 5, 20, 2, 9, "u"); dome(c, 17, 11, 6, "NOPQ"); c.rect(16, 3, 2, 3, "K"); c.rect(14, 23, 6, 6, "O"); c.hline(4, 29, 26, "v"); c.hline(3, 30, 28, "u") })
tool("icmuseum", 34, 34, CARE, "7", (c) => dinoHead(c))
tool("iclandmark", 34, 34, CARE, "c", (c) => { block(c, 5, 30, 24, 4, 14, WHITE, ROOF, { flat: true, bare: true }); c.hline(4, 16, 26, "w"); c.hline(4, 17, 26, "u"); c.rect(13, 21, 8, 9, "x"); c.ellipse(16.5, 21, 3.5, 3, "x"); for (const x of [7, 24]) { c.vline(x, 18, 12, "w"); c.vline(x + 1, 18, 12, "u") } star(c, 17, 10, 7, "J"); star(c, 17, 9.5, 6, "K") })
/** Head and neck of the dinosaur, because the whole one is too small to read. */
function dinoHead(c) { c.poly([6, 31, 10, 15, 19, 14, 20, 31], "k"); c.poly([6, 31, 10, 15, 13, 15, 10, 31], "l"); c.poly([9, 16, 10, 7, 21, 6, 29, 11, 29, 16, 21, 19, 12, 19], "k"); c.poly([10, 8, 21, 6, 28, 10, 12, 11], "l"); c.rect(16, 8, 5, 5, "W"); c.rect(18, 10, 2, 3, "B"); c.line(20, 16, 29, 15, "D"); c.px(27, 11, "i"); for (const [x, y] of [[7, 9], [6, 14], [5, 19], [4, 24]]) c.poly([x - 3, y, x + 3, y - 3, x + 3, y + 3], "G") }
tool("icstage", 34, 34, CARE, "b", (c) => { for (const [r, k] of [[13, "w"], [11, "O"], [9, "w"], [7, "x"]]) c.clip((x, y) => y < 20, () => c.ellipse(17, 19, r, r * 1.1, k)); c.ellipse(17, 23, 11, 5, "2"); c.ellipse(17, 21, 11, 4, "4"); star(c, 17, 16, 4, "K"); for (const a of [40, 65, 90, 115, 140]) { const w = (a * Math.PI) / 180; c.rect(Math.round(17 + Math.cos(w) * 15) - 1, Math.round(19 + Math.sin(w) * 10), 3, 2, "D") } })
tool("iclargepark", 34, 34, CARE, "c", (c) => { c.ellipse(18, 21, 12, 8, "w"); c.ellipse(18, 21, 10.5, 6.5, "@"); duck(c, 19, 22); c.vline(14, 13, 7, "W"); c.line(14, 13, 11, 15, "W"); c.line(14, 13, 17, 15, "W"); tree(c, 25, 16, "blossom", 5); tree(c, 8, 17, "round", 5) })
tool("icpark", 34, 34, CARE, "c", (c) => { tree(c, 16, 29, "round", 10); flowers(c, 21, 26, 9, 4, "DKZ", 3, 0.5) })
tool("icstation", 34, 34, WAY, "7", (c) => { c.shade([24, 26, 6], 1); c.rect(8, 5, 18, 20, "w"); c.rect(9, 4, 16, 2, "v"); c.rect(8, 17, 18, 8, "D"); c.rect(10, 8, 14, 7, "O"); c.hline(10, 8, 14, "Q"); c.vline(17, 8, 7, "w"); c.rect(10, 19, 3, 3, "L"); c.rect(21, 19, 3, 3, "L"); c.rect(9, 25, 16, 2, "x"); c.line(10, 27, 6, 31, "u", 1); c.line(23, 27, 28, 31, "u", 1); c.hline(8, 29, 19, "2") })
tool("icsolar", 34, 34, POWER, "c", (c) => { c.circ(24, 9, 4.5, "K"); for (let i = 0; i < 8; i++) { const a = i * 0.785; c.px(Math.round(24 + Math.cos(a) * 6.5), Math.round(9 + Math.sin(a) * 6.5), "K") } c.rect(9, 28, 2, 3, "t"); c.rect(22, 28, 2, 3, "t"); c.rect(5, 14, 23, 14, "S"); c.rect(5, 14, 23, 7, "R"); for (let k = 0; k < 24; k += 6) c.vline(5 + k, 14, 14, "T"); c.hline(5, 14, 23, "T"); c.hline(5, 21, 23, "T"); c.hline(5, 27, 23, "v") })
tool("icwind", 34, 34, POWER, "e", (c) => { c.poly([15.5, 31, 16.2, 14, 18, 14, 18.6, 31], "w"); c.vline(18, 15, 16, "t"); for (const a of [-90, 30, 150]) { const w = (a * Math.PI) / 180, u = Math.cos(w), v = Math.sin(w); c.poly([17 + v * 1.4, 14 - u * 1.4, 17 - v * 3 + u * 3, 14 + u * 3 + v * 3, 17 + u * 12, 14 + v * 12], "W"); c.line(17, 14, 17 + u * 12, 14 + v * 12, "t"); c.line(17 + u * 9, 14 + v * 9, 17 + u * 12, 14 + v * 12, "D") } c.rect(15, 12, 4, 4, "K") })
tool("icwire", 34, 34, POWER, "g", (c, state) => { const k = state ? "2" : "4"; c.line(4, 15, 10, 13, "A"); c.line(24, 13, 30, 15, "A"); c.line(13, 30, 16, 6, k, 2); c.line(20, 30, 17, 6, k, 2); c.rect(7, 11, 20, 2, k); c.rect(10, 18, 14, 2, k); c.line(14, 27, 19, 21, k); c.line(19, 27, 14, 21, k); for (const x of [7, 25]) c.rect(x, 13, 2, 3, "O"); bolt(c, 25, 25, 7, "J", null); bolt(c, 24.5, 24.5, 6, "K", null) })
tool("icdozr", 34, 34, WAY, "n", (c) => { c.shade([9, 28, 21, 4], 1); c.rect(10, 22, 18, 7, "x"); for (let x = 12; x < 27; x += 4) c.rect(x, 24, 2, 3, "A"); c.rect(11, 15, 17, 7, "K"); c.hline(11, 21, 17, "J"); c.rect(18, 7, 9, 9, "K"); c.rect(19, 9, 6, 6, "O"); c.hline(19, 9, 6, "Q"); c.hline(17, 6, 11, "J"); c.rect(13, 11, 2, 4, "x"); c.poly([5, 14, 8, 14, 8, 24, 10, 29, 4, 29], "u"); c.vline(7, 14, 14, "w"); c.rect(8, 21, 4, 2, "t") })
tool("icersr", 34, 34, WAY, "O", (c) => { c.poly([6, 22, 19, 7, 28, 14, 15, 29], "Z"); c.poly([6, 22, 11, 16, 20, 23, 15, 29], "W"); c.poly([15, 29, 28, 14, 28, 18, 16, 31], "Y"); c.poly([6, 22, 15, 29, 16, 31, 6, 25], "u"); c.line(7, 21, 19, 7, "0"); for (const [x, y] of [[21, 28], [25, 26], [24, 30]]) c.rect(x, y, 2, 1, "Y") })
tool("icchlk", 34, 34, WAY, "j", (c) => { c.poly([5, 29, 8, 21, 13, 26], "4"); c.poly([5, 29, 6, 26, 8, 28], "B"); c.poly([8, 21, 22, 7, 27, 12, 13, 26], "K"); c.poly([11, 24, 25, 10, 27, 12, 13, 26], "J"); c.poly([22, 7, 25, 4, 30, 9, 27, 12], "Z"); c.line(22, 7, 27, 12, "w", 2) })
tool("icqry", 34, 34, WAY, "Q", (c) => { c.line(21, 21, 29, 29, "2", 4); c.line(22, 21, 29, 28, "3", 1); c.circ(14, 14, 10, "x"); c.circ(14, 14, 8, "W"); c.rect(11, 9, 6, 2, "D"); c.rect(10, 10, 2, 3, "D"); c.rect(16, 10, 2, 4, "D"); c.rect(13, 13, 4, 2, "D"); c.rect(13, 14, 2, 3, "D"); c.rect(13, 18, 2, 2, "D") })
tool("icwideroad", 34, 34, WAY, "f", (c) => { c.rect(0, 6, 34, 22, "y"); c.hline(0, 6, 34, "w"); c.hline(0, 27, 34, "w"); c.rect(0, 15, 34, 4, "k"); c.hline(0, 14, 34, "w"); c.hline(0, 19, 34, "w"); for (const x of [5, 15, 25]) { c.rect(x, 10, 5, 1, "W"); c.rect(x, 23, 5, 1, "W"); c.circ(x + 1, 16, 1.6, "l") } })
tool("icroad", 56, 24, WAY, "f", (c) => { c.rect(0, 5, 56, 14, "y"); c.hline(0, 5, 56, "w"); c.hline(0, 18, 56, "w"); for (let x = 6; x < 52; x += 10) c.rect(x, 11, 6, 2, "W") })
tool("icrail", 56, 24, WAY, "f", (c) => { c.rect(0, 5, 56, 14, "n"); for (let x = 4; x < 54; x += 5) c.rect(x, 6, 2, 12, "2"); for (const y of [8, 15]) { c.hline(0, y, 56, "w"); c.hline(0, y + 1, 56, "x") } })
tool("iccoal", 42, 42, POWER, "z", (c) => { chimney(c, 25, 9, 32, 4, "234", "D"); chimney(c, 34, 9, 32, 4, "234", "D"); block(c, 5, 37, 17, 10, 15, BRICK, DARK); windows(c, 7, 25, 2, 2, { w: 4, h: 4, dx: 7, dy: 6, lit: 0.7, seed: 4 }); block(c, 20, 38, 18, 5, 8, "FGH", "tuv", { flat: true }); bolt(c, 13, 13, 8) })
tool("icnuc", 42, 42, POWER, "b", (c) => { coolingTower(c, 14, 34, 20, 11); coolingTower(c, 31, 34, 17, 9); c.circ(29, 28, 10, "x"); c.ring(29, 28, 10, "K"); atom(c, 29, 28, 8, 0) })
tool("icseap", 42, 42, WAY, "r", (c, state) => { c.rect(3, 26, 36, 13, "q"); waves(c, [[6, 35], [24, 36]]); solid(c, 21, 29, 90, 30, freighter, { scale: 0.42, reach: 22 }) })
tool("icstad", 42, 42, CARE, "c", (c) => { c.shade([24, 24, 17], 1); c.ellipse(20.5, 25, 17, 12, "u"); c.ellipse(20.5, 20, 17, 13, "w"); c.ellipse(20.5, 20, 15.5, 11.5, "D"); c.ellipse(20.5, 20, 12, 8.5, "E"); c.rect(11, 14, 20, 12, "l"); c.box(11, 14, 20, 12, "W"); c.vline(20, 14, 12, "W"); c.ring(20.5, 20, 2.5, "W"); c.circ(31, 31, 7, "B"); c.circ(31, 31, 6, "W"); c.rect(30, 30, 3, 3, "B"); for (const [x, y] of [[31, 25], [25, 30], [36, 30], [28, 36], [34, 36]]) c.rect(x, y, 2, 2, "B") })
tool("icairp", 58, 58, WAY, "b", (c) => { c.rect(0, 36, 58, 14, "y"); c.hline(0, 36, 58, "w"); c.hline(0, 49, 58, "w"); for (let x = 5; x < 54; x += 10) c.rect(x, 42, 6, 2, "W"); solid(c, 28, 30, 45, 24, airliner, { scale: 0.62, reach: 30 }) })
