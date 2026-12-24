// What all pictures share: the projection, the light and the small things that stand on lots.
//
// Projection: a roof is the undistorted ground plan, moved straight up by the height of the building, and only the
// front wall (south) is seen below it. `yb` is always the line on the ground where the front wall stands.
// Light: from the upper left; roofs are lit, front walls are one tone darker, shadows fall to the lower right.
include("palette.px.js")
include("relief.px.js")

const T = 32
function rnd(seed) {
  let a = (seed * 2654435761) >>> 0
  return () => {
    a = (a + 0x6d2b79f5) >>> 0
    let t = Math.imul(a ^ (a >>> 15), 1 | a)
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296
  }
}
// tones of a ramp: dark, middle and light, whatever its length
const lo = (r) => r[0], mid = (r) => r[Math.floor((r.length - 1) / 2)], hi = (r) => r[r.length - 1]
const up = (r) => r[Math.min(r.length - 1, Math.floor((r.length - 1) / 2) + 1)]

// ---- shadow and blocks

/** The shadow a body of this height throws on the ground, to the lower right. */
function shadow(c, x, yb, w, d, h) {
  const s = Math.min(9, 2 + Math.round(h * 0.22))
  c.shade([x + w, yb - d, x + w + s, yb - d + s, x + w + s, yb + Math.ceil(s / 2), x + s, yb + Math.ceil(s / 2), x, yb, x + w, yb], 1)
}
/** A flat-roofed block: roof with a parapet above, front wall below. */
function block(c, x, yb, w, d, h, wall, roof, o = {}) {
  if (!o.bare) shadow(c, x, yb, w, d, h)
  const top = yb - h - d
  c.rect(x, yb - h, w, h, mid(wall))
  c.vline(x, yb - h, h, up(wall))
  c.vline(x + w - 1, yb - h, h, lo(wall))
  c.rect(x, top, w, d, mid(roof))
  c.hline(x, top, w, hi(roof)); c.vline(x, top, d, hi(roof))
  c.vline(x + w - 1, top, d, lo(roof))
  c.hline(x, yb - h - 1, w, hi(roof))
  c.hline(x, yb - h, w, lo(wall))
  if (!o.flat && w > 7 && d > 7) { c.hline(x + 1, top + 1, w - 2, lo(roof)); c.vline(x + 1, top + 1, d - 2, lo(roof)) }
}
/** Rows of windows on a front wall; about `lit` of them shine in lamp light, by day a pane in the sun. */
function windows(c, x, y, cols, rows, o = {}) {
  const { w = 3, h = 4, dx = 5, dy = 7, glass = GLASS, lit = 0.3, seed = 1, sill } = o
  const r = rnd(seed)
  for (let j = 0; j < rows; j++) for (let i = 0; i < cols; i++) {
    const on = r() < lit, px = x + i * dx, py = y + j * dy
    c.rect(px, py, w, h, on ? "L" : glass[0])
    if (on) { if (h > 2) c.hline(px, py + h - 1, w, "M") } else { c.hline(px, py, w, glass[1]); if (w > 1) c.px(px, py, glass[2]) }
    if (sill) c.hline(px, py + h, w, sill)
  }
}
/** Bands of glass over the whole front, as an office tower has them. */
function glassWall(c, x, y, w, h, o = {}) {
  const { glass = GLASS, step = 5, mull = 4, lit = 0.25, seed = 1, frame } = o
  const r = rnd(seed)
  c.rect(x, y, w, h, glass[1])
  for (let j = 0; j + step - 1 <= h; j += step) {
    c.hline(x, y + j, w, frame ?? glass[2])
    for (let i = 0; i + mull <= w + 1; i += mull) {
      const on = r() < lit
      if (on) c.rect(x + i, y + j + 1, Math.min(mull - 1, w - i), step - 2, "L")
      else if (r() < 0.45) c.rect(x + i, y + j + 1, Math.min(mull - 1, w - i), step - 2, glass[0])
    }
  }
}
function door(c, x, yb, w = 4, h = 6, k = "1") { c.rect(x, yb - h, w, h, k); c.hline(x, yb - h, w, "M"); c.px(x + w - 1, yb - 3, "L") }
/** A striped awning over a shop window. */
function awning(c, x, y, w, k1, k2 = "w", h = 4) {
  for (let i = 0; i < w; i++) c.vline(x + i, y, h - (Math.floor(i / 3) % 2 ? 0 : 0), Math.floor(i / 3) % 2 ? k2 : k1)
  c.hline(x, y + h, w, "B")
}
function shopWindow(c, x, yb, w, h = 6) { c.rect(x, yb - h, w, h, "L"); c.hline(x, yb - 1, w, "M"); for (let i = 5; i < w - 1; i += 6) c.vline(x + i, yb - h, h, "2") }

// ---- pitched roofs

/** Ridge from left to right: the back slope catches the sun, the front slope is wider and one tone darker. */
function gable(c, x, yb, w, d, h, wall, roof, o = {}) {
  const rise = o.rise ?? Math.round(d / 4), eave = yb - h, top = eave - d, ridge = eave - Math.round(d / 2) - rise
  if (!o.bare) shadow(c, x, yb, w, d, h + rise)
  c.rect(x, eave, w, h, mid(wall)); c.vline(x, eave, h, up(wall)); c.vline(x + w - 1, eave, h, lo(wall))
  c.rect(x - 1, top, w + 2, ridge - top, hi(roof))
  c.rect(x - 1, ridge, w + 2, eave - ridge + 1, mid(roof))
  for (let y = ridge + 3; y < eave; y += 3) c.hline(x - 1, y, w + 2, lo(roof))
  c.hline(x - 1, ridge, w + 2, o.ridge ?? hi(roof))
  c.hline(x - 1, eave + 1, w + 2, "B")
  c.vline(x + w, top + 1, eave - top, lo(roof))
}
/** Ridge from back to front, with the gable in the front wall. */
function gableFront(c, x, yb, w, d, h, wall, roof, o = {}) {
  const rise = o.rise ?? Math.round(w / 3), eave = yb - h, m = x + w / 2
  if (!o.bare) shadow(c, x, yb, w, d, h + rise)
  c.rect(x, eave, w, h, mid(wall)); c.vline(x, eave, h, up(wall)); c.vline(x + w - 1, eave, h, lo(wall))
  c.poly([x, eave, m, eave - rise, x + w, eave], mid(wall))
  c.poly([x - 1, eave + 1, m, eave - rise, m, eave - rise - d, x - 1, eave + 1 - d], hi(roof))
  c.poly([x + w + 1, eave + 1, m, eave - rise, m, eave - rise - d, x + w + 1, eave + 1 - d], lo(roof) === "B" ? "B" : mid(roof))
  c.line(m - 0.5, eave - rise - d, m - 0.5, eave - rise, hi(roof))
  c.line(x - 1, eave, m - 1, eave - rise, lo(roof)); c.line(m, eave - rise, x + w, eave, lo(roof))
}

// ---- round things

/** An upright cylinder: `r` radius, `h` height; `cap` the ramp of its top. */
function cylinder(c, cx, yb, r, h, wall, cap, o = {}) {
  if (!o.bare) shadow(c, cx - r, yb - 1, 2 * r, r, h)
  const ry = Math.max(1, Math.round(r * (o.squash ?? 0.8)))
  const w = 2 * r
  c.ellipse(cx - 0.5, yb - ry - 0.5, r, ry, mid(wall))
  for (let i = 0; i < w; i++) {
    const t = i / w, k = t < 0.18 ? mid(wall) : t < 0.45 ? hi(wall) : t < 0.75 ? mid(wall) : lo(wall)
    const edge = Math.round(ry * Math.sqrt(Math.max(0, 1 - Math.pow((i + 0.5 - r) / r, 2))))
    c.vline(cx - r + i, yb - ry - h, h + edge, k)
  }
  c.ellipse(cx - 0.5, yb - ry - h - 0.5, r, ry, cap ? hi(cap) : hi(wall))
  if (r > 2) c.ellipse(cx - 0.5, yb - ry - h - 0.5, r - 1, Math.max(1, ry - 1), cap ? mid(cap) : "B")
}
/** A chimney whose mouth lies at (cx, my), where the smoke of the map starts; it stands on the line yb. */
function chimney(c, cx, my, yb, r = 4, wall = BRICK, band = "D") {
  const ry = Math.max(2, Math.round(r * 0.7)), h = yb - ry - my
  cylinder(c, cx, yb, r, h, wall, null, { squash: 0.7 })
  if (band) for (const y of [my + ry + 2, my + ry + 8]) {
    c.hline(cx - r, y, 2 * r, band); c.hline(cx - r, y + 1, 2 * r, band); c.hline(cx - r, y + 2, 2 * r, "w")
  }
  c.ellipse(cx - 0.5, my - 0.5, r, ry, hi(wall)); c.ellipse(cx - 0.5, my - 0.5, r - 1, ry - 1, "B")
}
function dome(c, cx, cy, r, ramp) {
  c.circ(cx, cy, r, mid(ramp)); c.circ(cx - r * 0.2, cy - r * 0.2, r * 0.72, up(ramp)); c.circ(cx - r * 0.35, cy - r * 0.4, r * 0.35, hi(ramp))
  c.clip((x, y) => y > cy + r * 0.45 && Math.hypot(x - cx, y - cy) <= r, () => c.rect(cx - r, cy, 2 * r + 1, r + 1, lo(ramp)))
}

// ---- plants

/** A tree with its trunk on the line yb: round, conifer, palm, blossom, poplar or bush. */
function tree(c, x, yb, kind = "round", r = 6) {
  const ramp = kind === "blossom" ? "YZ00" : kind === "autumn" ? "FGHH" : TREE
  if (kind === "bush") {
    c.shade([x, yb - 1, x + 5, yb + 1, x + 1, yb + 2, x - 2, yb], 1)
    c.circ(x, yb - 3, 3, ramp[1]); c.rect(x - 2, yb - 5, 3, 2, ramp[2]); c.px(x - 1, yb - 6, ramp[3]); return
  }
  c.shade([x - 1, yb - 1, x + r, yb - 3, x + r + 5, yb, x + r + 2, yb + 3, x + 2, yb + 2], 1)
  if (kind === "conifer") {
    c.rect(x - 1, yb - 2, 2, 2, "1")
    for (let i = 0; i < 3; i++) {
      const y = yb - 2 - i * 4, h = 6 - i
      c.poly([x - 6 + i * 1.5, y, x, y - h - 2, x + 6 - i * 1.5, y], ramp[1])
      c.poly([x - 6 + i * 1.5, y, x, y - h - 2, x, y], ramp[2])
      c.hline(Math.round(x - 5 + i * 1.5), y - 1, Math.round(10 - 3 * i), ramp[0])
    }
    c.px(x - 1, yb - 15, ramp[3]); return
  }
  if (kind === "palm") {
    c.line(x, yb - 1, x + 1, yb - 11, "3", 2)
    for (const [dx, dy] of [[-7, 1], [7, 1], [-5, -4], [6, -4], [-3, 4], [4, 4]]) c.line(x + 1, yb - 12, x + 1 + dx, yb - 12 + dy, dy < 0 ? ramp[3] : ramp[2], 2)
    c.circ(x + 1, yb - 12, 1.5, ramp[1]); return
  }
  if (kind === "poplar") {
    c.rect(x - 1, yb - 3, 2, 3, "1"); c.ellipse(x - 0.5, yb - 10, 3.5, 8, ramp[1]); c.ellipse(x - 1.5, yb - 11, 2, 6, ramp[2]); c.px(x - 2, yb - 15, ramp[3]); c.px(x - 2, yb - 14, ramp[3]); return
  }
  const cy = yb - r - 2
  c.rect(x - 1, yb - 4, 2, 4, "1")
  c.circ(x, cy, r, ramp[0]); c.circ(x - 1, cy - 1, r - 1, ramp[1]); c.circ(x - 2, cy - 2, r - 2.4, ramp[2])
  c.rect(x - 3, cy - r + 2, 2, 2, ramp[3]); c.px(x - 4, cy - 2, ramp[3]); c.px(x + 1, cy - 1, ramp[3])
}
function flowers(c, x, y, w, h, keys = "DKZ", seed = 1, n = 0.22) {
  const r = rnd(seed)
  for (let j = 0; j < h; j += 2) for (let i = (j / 2) % 2; i < w; i += 2) if (r() < n * 2) c.px(x + i, y + j, keys[Math.floor(r() * keys.length)])
}
function hedge(c, x, y, w, h = 3) { c.rect(x, y, w, h, "j"); c.hline(x, y, w, "k"); for (let i = 1; i < w; i += 4) c.px(x + i, y, "l"); c.hline(x, y + h - 1, w, "i") }
function bed(c, x, y, w, h, keys, seed) { c.rect(x, y, w, h, "a"); c.box(x, y, w, h, "n"); flowers(c, x + 1, y + 1, w - 2, h - 2, keys, seed, 0.4) }

// ---- on roofs and lots

function ac(c, x, y) { c.shade([x + 1, y + 1, 6, 5], 1); c.rect(x, y, 5, 4, "v"); c.hline(x, y, 5, "w"); c.rect(x + 1, y + 1, 3, 2, "t"); c.hline(x, y + 4, 5, "u") }
function solar(c, x, y, n = 1, w = 5, h = 6) { for (let i = 0; i < n; i++) { const p = x + i * (w + 1); c.rect(p, y, w, h, "R"); c.hline(p, y, w, "T"); c.vline(p + (w >> 1), y, h, "S"); c.hline(p, y + (h >> 1), w, "S") } }
function skylight(c, x, y, w = 6, h = 4) { c.rect(x, y, w, h, "O"); c.hline(x, y, w, "Q"); c.vline(x, y, h, "P"); c.px(x + 2, y + 1, "Q") }
function roofGarden(c, x, y, w, h, seed = 1) { c.rect(x, y, w, h, "b"); c.box(x, y, w, h, "3"); flowers(c, x + 1, y + 1, w - 2, h - 2, "DKZc", seed, 0.3) }
function pool(c, x, y, w, h) { c.box(x - 1, y - 1, w + 2, h + 2, "w"); c.rect(x, y, w, h, "@"); c.hline(x, y, w, "!"); c.vline(x, y, h, "!"); c.hline(x + 2, y + 2, Math.min(4, w - 3), "Q"); if (h > 6) c.hline(x + w - 6, y + h - 3, 4, "Q") }
function duck(c, x, y) { c.rect(x, y + 1, 4, 2, "K"); c.rect(x + 2, y - 1, 2, 2, "K"); c.px(x + 4, y, "G"); c.px(x + 3, y - 1, "B"); c.hline(x, y + 3, 4, "J") }
function parasol(c, x, y, k1 = "D", k2 = "w") { c.shade([x + 3, y + 3, 4], 1); c.circ(x, y, 3.5, k1); c.rect(x - 3, y - 1, 3, 1, k2); c.rect(x, y - 3, 1, 3, k2); c.rect(x + 1, y, 3, 1, k2); c.rect(x, y + 1, 1, 3, k2); c.px(x, y, "J") }
function bench(c, x, y) { c.rect(x, y, 7, 2, "4"); c.hline(x, y + 2, 7, "2"); c.px(x, y + 3, "1"); c.px(x + 6, y + 3, "1") }
function flag(c, x, yb, h, k1, k2 = k1) { c.vline(x, yb - h, h, "u"); c.rect(x + 1, yb - h, 6, 2, k1); c.rect(x + 1, yb - h + 2, 5, 2, k2); c.px(x, yb - h - 1, "K") }
function helipad(c, x, y, r = 8) { c.circ(x, y, r, "y"); c.ring(x, y, r - 1, "K"); c.rect(x - 3, y - 3, 2, 7, "w"); c.rect(x + 2, y - 3, 2, 7, "w"); c.rect(x - 1, y - 1, 3, 2, "w") }
function dish(c, x, y) { c.circ(x, y, 2, "w"); c.px(x + 1, y + 1, "u"); c.px(x, y, "D") }
function crate(c, x, yb, k = "3", w = 6) { c.shade([x + w, yb - 4, 2, 5], 1); c.rect(x, yb - 7, w, 4, "4"); c.rect(x, yb - 4, w, 4, k); c.hline(x, yb - 4, w, "2"); c.px(x + (w >> 1), yb - 2, "2") }
function drum(c, x, yb, k = RED) { c.rect(x, yb - 5, 4, 5, mid(k)); c.vline(x, yb - 5, 5, hi(k)); c.vline(x + 3, yb - 5, 5, lo(k)); c.hline(x, yb - 6, 4, hi(k)); c.hline(x, yb - 3, 4, lo(k)) }
function container(c, x, yb, w, k, h = 6, d = 6) { c.shade([x + w, yb - d - h + 6, 3, d + h - 5], 1); c.rect(x, yb - h - d, w, d, hi(k)); c.rect(x, yb - h, w, h, mid(k)); for (let i = 1; i < w; i += 2) c.vline(x + i, yb - h + 1, h - 1, lo(k)); c.hline(x, yb - h, w, hi(k)) }
/** A horizontal pipe with flanges. */
function pipe(c, x, y, w, k = STONE) { c.rect(x, y, w, 3, k[1]); c.hline(x, y, w, hi(k)); c.hline(x, y + 2, w, lo(k)); for (let i = 3; i < w; i += 9) c.vline(x + i, y - 1, 5, k[1]) }
function pipeDown(c, x, y, h, k = STONE) { c.rect(x, y, 3, h, k[1]); c.vline(x, y, h, hi(k)); c.vline(x + 2, y, h, lo(k)) }

/** A sign on two posts that shows the kind of a zone as a picture, without a letter. */
function board(c, x, yb, ramp, icon) { shadow(c, x, yb, 34, 3, 24); c.rect(x + 4, yb - 8, 3, 8, "2"); c.rect(x + 27, yb - 8, 3, 8, "2"); c.rect(x, yb - 36, 34, 30, mid(ramp)); c.box(x, yb - 36, 34, 30, hi(ramp)); c.hline(x, yb - 6, 34, lo(ramp)); icon(c, x + 17, yb - 21) }

// ---- what of these stands up, for the height pictures
const boxOf = (x, yb, w, d, h) => ["block", [x, yb, w, d, h], [x + (w >> 1), yb - 1]]
block = body(block, boxOf)
gable = body(gable, (x, yb, w, d, h, wall, roof, o = {}) => ["gable", [x, yb, w, d, h, o.rise ?? Math.round(d / 4)], [x + (w >> 1), yb - 1]])
gableFront = body(gableFront, (x, yb, w, d, h, wall, roof, o = {}) => ["gable_front", [x, yb, w, d, h, o.rise ?? Math.round(w / 3)], [x + (w >> 1), yb - 1]])
cylinder = body(cylinder, (cx, yb, r, h, wall, cap, o = {}) => ["cylinder", [cx, yb, r, h, Math.max(1, Math.round(r * (o.squash ?? 0.8)))], [cx, yb - 1]])
dome = body(dome, (cx, cy, r) => ["ball", [cx, cy, r, 0], [cx, cy]])
tree = body(tree, (x, yb, kind = "round", r = 6) => {
  const foot = [x, yb - 1]
  if (kind === "bush") return ["ball", [x, yb - 3, 3, 3], foot]
  if (kind === "conifer" || kind === "poplar" || kind === "palm") return ["upright", [yb, 6], foot]
  return ["ball", [x, yb - r - 2, r, r + 2], foot]
})
container = body(container, (x, yb, w, k, h = 6, d = 6) => boxOf(x, yb, w, d, h))
crate = body(crate, (x, yb, k, w = 6) => boxOf(x, yb, w, 3, 4))
drum = body(drum, (x, yb) => boxOf(x, yb, 4, 1, 5))
ac = body(ac, (x, y) => boxOf(x, y + 5, 5, 4, 1))
parasol = body(parasol, (x, y) => ["slab", [5], [x, y]])
board = body(board, (x, yb) => ["upright", [yb, 3], [x + 17, yb - 1]])
flag = upright(flag, 1)

// ---- the ground and edge of a lot

/** The ground of a lot. Kinds tell the zones apart from afar: hedge, paving or striped fence at the edge. */
function lot(c, n, kind, value = 2, seed = 1) {
  const s = n * T, r = rnd(seed)
  if (kind === "home") {
    const g = value === 0 ? ["n", "o", "e"] : value === 1 ? ["f", "g", "e"] : value === 2 ? ["b", "c", "a"] : ["c", "d", "b"]
    c.rect(0, 0, s, s, g[0])
    for (let i = 0; i < n * 7; i++) { const x = 5 + Math.floor(r() * (s - 12)), y = 5 + Math.floor(r() * (s - 10)); c.hline(x, y, 2, g[1]); c.px(x + 1, y - 1, g[2]) }
    if (value === 0) { fence(c, s) } else { hedge(c, 0, 0, s, 3); hedge(c, 0, s - 3, s, 3); c.rect(0, 0, 3, s, "j"); c.vline(0, 0, s, "k"); c.rect(s - 3, 0, 3, s, "j"); c.vline(s - 1, 0, s, "i"); for (let y = 4; y < s; y += 5) { c.px(1, y, "l"); c.px(s - 2, y, "k") } }
    if (value === 3) for (let i = 6; i < s; i += 12) { c.px(i, 1, "0"); c.px(i, s - 2, "0") }
  } else if (kind === "shop") {
    const g = value === 0 ? ["u", "v", "t"] : value === 1 ? ["v", "w", "u"] : value === 2 ? ["6", "7", "5"] : ["7", "w", "6"]
    c.rect(0, 0, s, s, g[0])
    for (let y = 8; y < s; y += 8) c.hline(0, y, s, value === 0 && y % 16 ? g[0] : g[2] === "t" ? "u" : g[2])
    for (let y = 0; y < s; y += 8) for (let x = (y / 8) % 2 ? 4 : 12; x < s; x += 16) c.vline(x, y, 8, g[2] === "t" ? "u" : g[2])
    if (value === 0) for (let i = 0; i < n * 3; i++) { const x = 6 + Math.floor(r() * (s - 16)), y = 6 + Math.floor(r() * (s - 12)); c.line(x, y, x + 3, y + 2, "t"); c.line(x + 3, y + 2, x + 5, y + 1, "t") }
    c.box(0, 0, s, s, "O"); c.box(1, 1, s - 2, s - 2, "w")
  } else if (kind === "works") {
    c.rect(0, 0, s, s, value === 0 ? "z" : "z")
    for (let i = 0; i < n * 5; i++) { const x = 6 + Math.floor(r() * (s - 18)), y = 6 + Math.floor(r() * (s - 12)); c.hline(x, y, 4, value === 0 ? "y" : "A") }
    for (let i = -s; i < s * 2; i++) { const k = (((i % 8) + 8) % 8) < 4 ? "J" : "B"; if (i >= 0 && i < s) { c.px(i, 0, k); c.px(i, 1, (((i + 1) % 8) + 8) % 8 < 4 ? "J" : "B"); c.px(i, s - 2, k); c.px(i, s - 1, (((i + 1) % 8) + 8) % 8 < 4 ? "J" : "B"); c.px(0, i, k); c.px(1, i, k); c.px(s - 2, i, k); c.px(s - 1, i, k) } }
  } else {
    c.rect(0, 0, s, s, "b")
    for (let i = 0; i < n * 7; i++) { const x = 5 + Math.floor(r() * (s - 12)), y = 5 + Math.floor(r() * (s - 10)); c.hline(x, y, 2, "c"); c.px(x + 1, y - 1, "a") }
    c.box(0, 0, s, s, "v"); c.box(1, 1, s - 2, s - 2, "a")
  }
}
function fence(c, s) { for (const y of [0, s - 3]) { c.hline(0, y + 1, s, "3"); for (let i = 0; i < s; i += 4) { c.vline(i, y, 3, "4"); c.vline(i + 1, y, 3, "3") } } for (const x of [0, s - 2]) { c.rect(x, 0, 2, s, "3"); for (let i = 0; i < s; i += 4) c.rect(x, i, 2, 2, "4") } }
function path(c, x, y, w, h, k = "o") { c.rect(x, y, w, h, k); c.vline(x, y, h, k === "o" ? "n" : "u") }

// ---- open land and water, which every sheet of the terrain and of the networks stands on
function land(c) {
  c.rect(0, 0, T, T, "f")
  for (const [x, y] of [[5, 8], [21, 4], [13, 19], [27, 24]]) { c.hline(x, y, 3, "g"); c.px(x + 1, y - 1, "g") }
  for (const [x, y] of [[17, 11], [3, 26]]) { c.hline(x, y, 3, "e") }
}
function waves(c, list) { for (const [x, y] of list) { c.hline(x + 1, y, 4, "r"); c.px(x, y + 1, "r"); c.px(x + 5, y + 1, "r") } }
