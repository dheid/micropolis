// tiles/terrain.png: land, water, 16 shores, woods, parks, rubble, flood, radiation, fire. Cells in the order of tiles.rc.
// tiles/wood_ends.png: the narrow ends of woods. Cells in the order of drawn_tiles.rc.
if (typeof T === "undefined") include("kit.px.js")

const WAVES = [[[4, 6], [20, 14], [8, 24]], [[18, 5], [3, 16], [21, 26]], [[10, 10], [23, 20], [2, 27]]]
sprite("t_land0", { w: T, h: T }, (c) => land(c))
sprite("t_land1", { w: T, h: T }, (c) => { land(c); c.px(10, 12, "W"); c.px(9, 13, "W"); c.px(11, 13, "W"); c.px(10, 14, "W"); c.px(10, 13, "K") })
WAVES.forEach((w, i) => sprite("t_water" + i, { w: T, h: T }, (c) => { c.rect(0, 0, T, T, "q"); waves(c, w) }))

// how far a place is from the land on this side; a corner is round, and its ends meet those of the straight shores
const FROM_LAND = {
  N: (x, y) => y, S: (x, y) => T - y, W: (x) => x, E: (x) => T - x,
  NE: (x, y) => T - Math.hypot(x, y - T), SE: (x, y) => T - Math.hypot(x, y),
  SW: (x, y) => T - Math.hypot(x - T, y), NW: (x, y) => T - Math.hypot(x - T, y - T),
}
function shore(c, side, variant) {
  land(c)
  for (let y = 0; y < T; y++) for (let x = 0; x < T; x++) {
    const t = side === "E" || side === "W" ? y : side.length === 1 ? x : ((x + (side === "NE" || side === "SW" ? y : T - y)) / 2)
    // the wobble is nothing at both ends, so that every shore fits every other
    const wobble = Math.sin((t / T) * Math.PI) * Math.sin((t / T) * Math.PI * (variant ? 3 : 4) + variant) * 1.2
    // at its ends the shore draws back to the land, because at an inner corner, for which there is no piece, two ends
    // meet open water: what is left of the step is as small as the sand there
    const end = Math.max(0, Math.abs((2 * t) / T - 1) - 0.4) / 0.6
    const d = FROM_LAND[side](x + 0.5, y + 0.5) - wobble + 2.4 * end * end
    const k = d < 0.8 ? null : d < 3.2 ? "o" : d < 4 ? "n" : d < 5.4 ? "s" : d < 8 ? "r" : "q"
    if (k) c.px(x, y, k)
  }
  const mark = { N: [12, 20], S: [12, 9], W: [18, 14], E: [7, 14], NE: [7, 20], SE: [7, 9], SW: [19, 9], NW: [19, 20] }[side]
  waves(c, [[mark[0] + variant * 3, mark[1] + variant * 2]])
}
const SIDES = ["N", "NE", "E", "SE", "S", "SW", "W", "NW"]
for (const s of SIDES) for (const v of [0, 1]) sprite(`t_shore_${s}${v}`, { w: T, h: T }, (c) => shore(c, s, v))

// ---- woods: a tree reaches into a neighbor only in the middle of a side, where every piece with a wood on that side has
// the same one; all others stay inside their tile. So no crown is cut, not even at an inner corner, which has no piece
const ON_SIDE = { N: [16, 8, 7], E: [32, 19, 8], S: [16, 40, 7], W: [0, 19, 8] }
const INSIDE = { NW: [5, 10, 4], NE: [27, 11, 4], C: [15, 24, 6], SW: [8, 31, 7], SE: [24, 30, 5] }
const BUSHES = { SW: [4, 31], SE: [28, 31] }
const WOODED = {
  all: ["NESW", "NW NE C SW SE"], S: ["ESW", "C SW SE"], N: ["NEW", "NW NE C"], W: ["NSW", "NW C SW"], E: ["NES", "NE C SE"],
  SW: ["SW", "SW C"], NW: ["NW", "NW C"], NE: ["NE", "NE C"], SE: ["ES", "SE C"],
}
// woods one tile wide, for which the original has no piece: the sides with woods and the trees of both variants. They stay
// clear of the open sides with their shadows too, because a road may lie there
const ENDS = {
  alone: ["", [[13, 16, 4], [21, 21, 4], [12, 26, 5]], [[11, 17, 4], [20, 25, 5, "conifer"], [11, 26, 4]]],
  north: ["N", [[11, 18, 4], [19, 24, 5]], [[21, 17, 4], [14, 25, 5, "conifer"]]],
  east: ["E", [[12, 18, 4], [19, 25, 5]], [[22, 15, 4], [13, 24, 5, "conifer"], [21, 26, 4]]],
  south: ["S", [[20, 18, 4], [12, 24, 5]], [[12, 17, 4], [19, 25, 5, "conifer"]]],
  west: ["W", [[20, 18, 4], [12, 25, 5]], [[11, 15, 4], [19, 24, 5, "conifer"], [11, 26, 4]]],
  ns: ["NS", [[20, 18, 4], [12, 24, 5]], [[11, 18, 4], [20, 25, 5, "conifer"]]],
  ew: ["EW", [[11, 25, 5], [19, 19, 4], [22, 26, 4]], [[21, 25, 5], [12, 26, 4], [14, 20, 5, "conifer"]]],
}
function forest(c, trees) {
  for (const [x, y, , , floor = [10, 6]] of trees) c.ellipse(x, y - 2, ...floor, "a")
  trees.sort((p, q) => p[1] - q[1])
  flat(c, () => { for (const [x, y, r, kind = "round"] of trees) tree(c, x, y, kind, r) })
}
const onSides = (sides) => [...sides].map((s) => [...ON_SIDE[s], "round"])
function woods(c, side, variant) {
  land(c)
  const [sides, places] = WOODED[side]
  const conifer = side === "all" ? "SE" : variant ? "C" : ""
  // the forest floor, darker than the meadow
  const wooded = (s) => sides.includes(s)
  for (const [y, n] of [[0, "N"], [T / 2, "S"]]) for (const [x, w] of [[0, "W"], [T / 2, "E"]]) if (wooded(n) && wooded(w)) c.rect(x, y, T / 2, T / 2, "a")
  forest(c, [...onSides(sides), ...places.split(" ").map((place) => [...INSIDE[place], place === conifer ? "conifer" : "round"])])
  for (const place of places.split(" ")) if (BUSHES[place]) flat(c, () => tree(c, ...BUSHES[place], "bush"))
}
function woodEnd(c, side, variant) {
  land(c)
  const [sides, ...trees] = ENDS[side]
  forest(c, [...onSides(sides), ...trees[variant].map(([x, y, r, kind]) => [x, y, r, kind, [r + 4, r]])])
}
const WOOD_SIDES = ["S", "SW", "W", "NW", "N", "NE", "E", "SE"]
for (const s of WOOD_SIDES) for (const v of [0, 1]) sprite(`t_wood_${s}${v}`, { w: T, h: T }, (c) => woods(c, s, v))
sprite("t_wood_all", { w: T, h: T }, (c) => woods(c, "all", 0))
const END_SIDES = Object.keys(ENDS)
for (const s of END_SIDES) for (const v of [0, 1]) sprite(`t_wood_end_${s}${v}`, { w: T, h: T }, (c) => woodEnd(c, s, v))

// ---- the four parks of the park tool, a tile each
function parkGround(c) { c.rect(0, 0, T, T, "c"); for (const [x, y] of [[4, 12], [25, 7], [14, 27]]) { c.hline(x, y, 3, "d"); c.hline(x + 9, y + 6, 2, "b") } }
sprite("t_park0", { w: T, h: T }, (c) => { parkGround(c); c.line(0, 25, 31, 25, "o", 4); bed(c, 18, 5, 10, 8, "DKW", 3); tree(c, 9, 20, "round", 7); bench(c, 19, 17) })
sprite("t_park1", { w: T, h: T }, (c) => { parkGround(c); c.circ(16, 17, 10, "o"); c.circ(16, 17, 7, "b"); flowers(c, 10, 11, 13, 13, "ZDKW", 5, 0.35); tree(c, 16, 20, "blossom", 6); tree(c, 4, 9, "bush"); tree(c, 28, 30, "bush") })
sprite("t_park2", { w: T, h: T }, (c) => { parkGround(c); c.ellipse(18, 18, 11, 8, "o"); c.ellipse(18, 18, 9.5, 6.5, "@"); c.ellipse(18, 16.5, 8, 4, "@"); c.hline(11, 13, 12, "!"); c.hline(20, 21, 5, "Q"); duck(c, 14, 17); tree(c, 6, 19, "poplar"); tree(c, 27, 31, "bush") })
sprite("t_park3", { w: T, h: T }, (c) => { parkGround(c); tree(c, 8, 16, "conifer"); tree(c, 23, 18, "autumn", 6); tree(c, 12, 30, "round", 6); c.circ(25, 27, 2, "D"); c.hline(24, 26, 2, "W"); c.rect(25, 29, 1, 1, "w") })

// ---- rubble, flood, radiation
function rubble(c, v) {
  land(c); const r = rnd(40 + v)
  c.ellipse(16, 17, 15, 13, "m"); c.ellipse(15, 16, 13, 11, "n")
  const heap = []
  for (let i = 0; i < 17; i++) { const a = r() * 6.28, d = Math.sqrt(r()) * 11; heap.push([16 + Math.cos(a) * d, 17 + Math.sin(a) * d * 0.85, r(), r()]) }
  heap.sort((p, q) => p[1] - q[1])
  for (const [x, y, k, s] of heap) { const px = Math.round(x) - 2, py = Math.round(y) - 2, w = 4 + Math.round(s * 3), ramp = k < 0.45 ? TERRA : k < 0.8 ? STONE : BRICK; c.shade([px + 1, py + 2, w + 1, 4], 1); c.rect(px, py, w, 2, hi(ramp)); c.rect(px, py + 2, w, 2, lo(ramp)) }
  c.line(6 + v * 4, 12, 15 + v * 3, 8 + v, "3", 2); c.line(6 + v * 4, 11, 15 + v * 3, 7 + v, "4")
}
for (const v of [0, 1, 2, 3]) sprite("t_rubble" + v, { w: T, h: T }, (c) => rubble(c, v))
function flood(c, v) {
  c.rect(0, 0, T, T, "q"); const r = rnd(60 + v)
  for (let i = 0; i < 7; i++) { const x = Math.floor(r() * 26), y = 2 + i * 4 + Math.floor(r() * 2); c.hline(x, y, 6, "s"); c.hline(x + 2, y + 1, 6, "r") }
  if (v === 0) { c.line(9, 19, 19, 16, "3", 3); c.line(9, 18, 19, 15, "4") }
  if (v === 1) { c.ring(20, 12, 4, "D"); c.ring(20, 12, 3, "W") }
  if (v === 2) duck(c, 12, 17)
  if (v === 3) { c.ellipse(21, 20, 5, 4, "j"); c.ellipse(20, 19, 3, 2, "k") }
}
for (const v of [0, 1, 2, 3]) sprite("t_flood" + v, { w: T, h: T }, (c) => flood(c, v))
function radiation(c, v) {
  land(c); c.ellipse(16, 18, 14, 11, "e"); c.ellipse(16, 18, 12, 9, "+"); c.ellipse(15 + (v % 2), 17, 8, 6, "*")
  c.circ(8 + v * 3, 21, 1.6, "h"); c.circ(23 - v * 2, 14, 1.2, "h")
  // the warning sign stands upright, like everything else
  c.shade([18, 23, 8, 3], 1); c.vline(16, 14, 12, "x"); c.vline(15, 14, 12, "y")
  c.poly([15.5, 1, 26, 17, 5, 17], "B"); c.poly([15.5, 3.5, 23.5, 16, 7.5, 16], "K")
  c.circ(15, 12, 1, "B"); c.poly([12, 7.5, 15, 10, 11, 11], "B"); c.poly([19, 7.5, 16, 10, 20, 11], "B"); c.poly([13.5, 15.5, 15.5, 13, 17.5, 15.5], "B")
}
for (const v of [0, 1, 2, 3]) sprite("t_radiation" + v, { w: T, h: T }, (c) => radiation(c, v))

// ---- fire: eight frames of the same tongues, each swaying at its own phase
function flame(c, x, yb, w, h, lean) {
  c.poly([x - w, yb - 2, x - w * 0.7, yb - h * 0.5, x + lean, yb - h, x + w * 0.75, yb - h * 0.45, x + w, yb - 2, x + w * 0.5, yb, x - w * 0.5, yb], "8")
  c.poly([x - w * 0.65, yb - 1, x - w * 0.45, yb - h * 0.38, x + lean * 0.7, yb - h * 0.74, x + w * 0.5, yb - h * 0.34, x + w * 0.65, yb - 1], "9")
  c.poly([x - w * 0.35, yb - 1, x + lean * 0.4, yb - h * 0.48, x + w * 0.35, yb - 1], "$")
}
function fire(c, frame) {
  c.rect(0, 0, T, T, "f"); c.ellipse(16, 21, 15, 9, "1"); c.ellipse(16, 21, 13, 7.5, "B")
  for (const [x, yb, w, h, p] of [[9, 21, 5, 17, 0], [23, 20, 5, 15, 3], [16, 25, 7, 23, 5], [7, 28, 4, 12, 2], [25, 28, 5, 14, 6]]) {
    const a = ((frame + p) / 8) * Math.PI * 2
    flame(c, x, yb, w, h + Math.round(Math.sin(a) * 3), Math.round(Math.cos(a) * 2))
  }
  for (let i = 0; i < 3; i++) { const y = (30 - ((frame + i * 3) % 8) * 4); c.px(6 + i * 9 + (frame % 2), Math.max(0, y - 6), i % 2 ? "$" : "9") }
}
for (let f = 0; f < 8; f++) sprite("t_fire" + f, { w: T, h: T }, (c) => fire(c, f))

// two cells that no tile uses
for (const n of [38, 39]) sprite("t_unused" + n, { w: T, h: T }, (c) => land(c))
sheet("terrain", [
  "t_land0", "t_land1", "t_water0", "t_water1", "t_water2",
  ...SIDES.flatMap((s) => [`t_shore_${s}0`, `t_shore_${s}1`]),
  ...WOOD_SIDES.map((s) => `t_wood_${s}0`), ...WOOD_SIDES.map((s) => `t_wood_${s}1`), "t_wood_all", "t_unused38", "t_unused39",
  "t_park0", "t_park1", "t_park2", "t_park3", ...[0, 1, 2, 3].map((v) => "t_rubble" + v), ...[0, 1, 2, 3].map((v) => "t_flood" + v),
  ...[0, 1, 2, 3].map((v) => "t_radiation" + v), ...[0, 1, 2, 3, 4, 5, 6, 7].map((f) => "t_fire" + f),
], { cols: 1, pad: 0 })
sheet("wood_ends", [0, 1].flatMap((v) => END_SIDES.map((s) => `t_wood_end_${s}${v}`)), { cols: 1, pad: 0 })
