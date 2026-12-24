// tiles/roads.png, wide_roads.png, rails.png, wires.png, roadwire.png, traffic.png and wide_traffic.png. Everything here lies flat on the
// ground and is seen from straight above; only masts, signs and raised bridges stand up.
if (typeof T === "undefined") include("kit.px.js")

const ARMS = { N: [16, 0], S: [16, 32], E: [32, 16], W: [0, 16] }
const CORNER = { NE: [32, 0], ES: [32, 32], SW: [0, 32], NW: [0, 0] }
/** The distance of a place from the middle line of a way with these arms; a curve runs around its corner. */
function fromWay(ways, x, y) {
  if (CORNER[ways]) return Math.abs(Math.hypot(x - CORNER[ways][0], y - CORNER[ways][1]) - 16)
  let best = 99
  for (const w of ways) {
    const along = w === "N" ? 16 - y : w === "S" ? y - 16 : w === "E" ? x - 16 : 16 - x
    const across = w === "N" || w === "S" ? Math.abs(x - 16) : Math.abs(y - 16)
    best = Math.min(best, along >= 0 ? across : Math.hypot(across, along))
  }
  return best
}
function eachPixel(c, f) { for (let y = 0; y < T; y++) for (let x = 0; x < T; x++) { const k = f(x + 0.5, y + 0.5); if (k) c.px(x, y, k) } }
/** Whether the place at `d` along a curve or arm carries a dash: two dashes a tile that meet those of the neighbors. */
function dashed(ways, x, y) {
  if (CORNER[ways]) { const [cx, cy] = CORNER[ways], a = Math.atan2(Math.abs(y - cy), Math.abs(x - cx)) / (Math.PI / 2); return (a > 0.14 && a < 0.36) || (a > 0.64 && a < 0.86) }
  const t = ways === "NS" ? y : x
  return (t % 16) > 4 && (t % 16) < 12
}

// ---- the normal road: a verge of meadow, a light sidewalk, asphalt with a dashed line
const SHAPES = ["EW", "NS", "NE", "ES", "SW", "NW", "NEW", "NES", "ESW", "NSW", "NESW"]
function crosswalk(c, w, depth = 5) {
  for (let i = 8; i < 24; i += 4) {
    if (w === "N") c.rect(i, 1, 2, depth - 1, "w"); if (w === "S") c.rect(i, T - depth, 2, depth - 1, "w")
    if (w === "W") c.rect(1, i, depth - 1, 2, "w"); if (w === "E") c.rect(T - depth, i, depth - 1, 2, "w")
  }
}
function road(c, ways) {
  land(c)
  eachPixel(c, (x, y) => { const d = fromWay(ways, x, y); return d < 10 ? "y" : d < 11 ? "x" : d < 13.2 ? "w" : d < 14 ? "u" : null })
  if (ways.length === 2) eachPixel(c, (x, y) => (fromWay(ways, x, y) < 1 && dashed(ways, x, y) ? "W" : null))
  else for (const w of ways) crosswalk(c, w)
  if (ways === "NESW") trafficLight(c, 4, 9), trafficLight(c, 28, 9)
}
function trafficLight(c, x, yb) { c.vline(x, yb - 4, 5, "x"); c.rect(x - 1, yb - 9, 3, 6, "B"); c.px(x, yb - 8, "D"); c.px(x, yb - 6, "K"); c.px(x, yb - 4, "l") }
function water(c, list = [[6, 3], [20, 28]]) { c.rect(0, 0, T, T, "q"); waves(c, list) }
function bridge(c, way) {
  water(c, way === "EW" ? [[3, 1]] : [[1, 12]])
  if (way === "EW") {
    // the deck floats above the water: its front beam, two piers and the shadow below it
    c.rect(0, 27, T, 4, "p")
    for (const x of [5, 21]) { c.rect(x, 26, 6, 6, "t"); c.vline(x, 26, 6, "u") }
    c.rect(0, 3, T, 24, "y"); c.hline(0, 3, T, "w"); c.hline(0, 4, T, "D"); c.hline(0, 5, T, "u")
    c.hline(0, 25, T, "u"); c.rect(0, 26, T, 3, "D"); c.hline(0, 26, T, "E"); c.hline(0, 28, T, "C")
    for (let x = 3; x < T; x += 8) { c.rect(x, 1, 2, 4, "w"); c.rect(x, 24, 2, 5, "w") }
    for (const x of [4, 20]) c.rect(x, 15, 8, 2, "W")
  } else {
    c.rect(28, 0, 4, T, "p")
    c.rect(4, 0, 24, T, "y"); c.vline(4, 0, T, "E"); c.vline(5, 0, T, "D"); c.vline(6, 0, T, "u"); c.vline(25, 0, T, "u"); c.vline(26, 0, T, "D"); c.vline(27, 0, T, "C")
    for (let y = 3; y < T; y += 8) { c.rect(3, y, 3, 3, "w"); c.rect(26, y, 3, 3, "w") }
    for (const y of [4, 20]) c.rect(15, y, 2, 8, "W")
  }
}
sprite("n_bridge_EW", { w: T, h: T }, (c) => bridge(c, "EW"))
sprite("n_bridge_NS", { w: T, h: T }, (c) => bridge(c, "NS"))
for (const s of SHAPES) sprite("n_road_" + s, { w: T, h: T }, (c) => road(c, s))
for (const n of [13, 14]) sprite("n_road_unused" + n, { w: T, h: T }, (c) => land(c))
sprite("n_road_open", { w: T, h: T }, (c) => { water(c); c.circ(8, 16, 2, "D"); c.px(7, 14, "W"); c.circ(24, 16, 2, "D"); c.px(23, 14, "W") })
sheet("roads", ["n_bridge_EW", "n_bridge_NS", ...SHAPES.map((s) => "n_road_" + s), "n_road_unused13", "n_road_unused14", "n_road_open"], { cols: 1, pad: 0 })

// ---- the wide road: an avenue that fills its tile, with a green median and red lanes for bicycles
function avenue(c, ways) {
  land(c)
  const curve = !!CORNER[ways], straight = ways.length === 2
  eachPixel(c, (x, y) => {
    const d = fromWay(ways, x, y)
    if (d >= 15.8 && curve) return null
    if (!straight && Math.max(Math.abs(x - 16), Math.abs(y - 16)) < 15) return d < 15 ? "y" : "w"
    return d < 11 ? "y" : d < 12 ? "w" : d < 14.8 ? "F" : "w"
  })
  if (!straight) {
    // a crossing keeps its corners as sidewalk, and the median ends before the middle
    for (const [cx, cy] of [[0, 0], [T, 0], [0, T], [T, T]]) eachPixel(c, (x, y) => (Math.hypot(x - cx, y - cy) < 4 ? "w" : null))
    if (!ways.includes("N")) c.rect(0, 0, T, 2, "w"); if (!ways.includes("S")) c.rect(0, T - 2, T, 2, "w")
    if (!ways.includes("W")) c.rect(0, 0, 2, T, "w"); if (!ways.includes("E")) c.rect(T - 2, 0, 2, T, "w")
    for (const w of ways) {
      if (w === "N") c.rect(14, 0, 4, 6, "b"), c.box(14, 0, 4, 6, "w"), c.px(15, 0, "c"), c.px(16, 0, "c")
      if (w === "S") c.rect(14, 26, 4, 6, "b"), c.box(14, 26, 4, 6, "w"), c.px(15, 31, "c"), c.px(16, 31, "c")
      if (w === "W") c.rect(0, 14, 6, 4, "b"), c.box(0, 14, 6, 4, "w"), c.px(0, 15, "c"), c.px(0, 16, "c")
      if (w === "E") c.rect(26, 14, 6, 4, "b"), c.box(26, 14, 6, 4, "w"), c.px(31, 15, "c"), c.px(31, 16, "c")
      for (let i = 5; i < 13; i += 4) for (const j of [i, i + 14]) { if (w === "N") c.rect(j, 8, 2, 1, "W"); if (w === "S") c.rect(j, 23, 2, 1, "W"); if (w === "W") c.rect(8, j, 1, 2, "W"); if (w === "E") c.rect(23, j, 1, 2, "W") }
    }
    if (ways === "NESW") { c.circ(15.5, 15.5, 4.5, "w"); c.circ(15.5, 15.5, 3.5, "b"); c.circ(15.5, 15.5, 1.5, "K") }
    return
  }
  eachPixel(c, (x, y) => { const d = fromWay(ways, x, y); return d < 1 ? "b" : d < 2 ? "w" : null })
  if (ways === "EW") for (const x of [8, 24]) { c.circ(x, 15.5, 2.5, "j"); c.circ(x - 1, 14.5, 1.5, "l") }
  if (ways === "NS") for (const y of [8, 24]) { c.circ(15.5, y, 2.5, "j"); c.circ(14.5, y - 1, 1.5, "l") }
}
for (const s of SHAPES) sprite("n_wide_" + s, { w: T, h: T }, (c) => avenue(c, s))
sheet("wide_roads", SHAPES.map((s) => "n_wide_" + s), { cols: 1, pad: 0 })

// ---- rails: ballast, wooden sleepers, two shining rails
function track(c, ways) {
  const curve = !!CORNER[ways]
  const lines = curve || ways.length === 2 ? [ways] : junction(ways)
  for (const l of lines) eachPixel(c, (x, y) => { const d = fromWay(l, x, y); return d < 9 ? "u" : d < 10 ? "t" : null })
  for (const l of lines) eachPixel(c, (x, y) => (fromWay(l, x, y) < 7.5 && sleeper(l, x, y) ? "2" : null))
  for (const l of lines) eachPixel(c, (x, y) => { const d = fromWay(l, x, y); return d > 3.4 && d < 5 ? "w" : d >= 5 && d < 6 ? "x" : null })
}
function sleeper(l, x, y) {
  if (CORNER[l]) { const [cx, cy] = CORNER[l], a = Math.atan2(Math.abs(y - cy), Math.abs(x - cx)) / (Math.PI / 2); return (a * 6) % 1 > 0.25 && (a * 6) % 1 < 0.7 }
  return ((l === "NS" ? y : x) % 8) > 2 && ((l === "NS" ? y : x) % 8) < 5.5
}
/** The straight track and the curves that a junction joins. */
function junction(ways) {
  const all = { NE: "NE", ES: "ES", SW: "SW", WN: "NW" }, out = []
  if (ways.includes("N") && ways.includes("E")) out.push("NE")
  if (ways.includes("E") && ways.includes("S")) out.push("ES")
  if (ways.includes("S") && ways.includes("W")) out.push("SW")
  if (ways.includes("N") && ways.includes("W")) out.push("NW")
  if (ways === "NESW") return ["EW", "NS"]
  return [...out, ways.includes("E") && ways.includes("W") ? "EW" : "NS"]
}
function tunnel(c, way) {
  water(c, way === "EW" ? [[6, 3], [20, 28]] : [[1, 6], [25, 22]])
  if (way === "EW") { c.rect(0, 8, T, 16, "p"); for (const y of [11, 20]) for (let x = 2; x < T; x += 8) c.hline(x, y, 5, "r") } else { c.rect(8, 0, 16, T, "p"); for (const x of [11, 20]) for (let y = 2; y < T; y += 8) c.vline(x, y, 5, "r") }
}
function levelCrossing(c, rail) {
  road(c, rail === "EW" ? "NS" : "EW")
  if (rail === "EW") { c.rect(0, 9, 6, 14, "u"); c.rect(26, 9, 6, 14, "u"); for (const y of [11, 20]) { c.rect(0, y, T, 2, "w"); c.hline(0, y + (y < 16 ? -1 : 2), T, "x") } c.rect(6, 7, 20, 1, "W"); c.rect(6, 24, 20, 1, "W"); barrier(c, 3, 8); barrier(c, 29, 28) }
  else { c.rect(9, 0, 14, 6, "u"); c.rect(9, 26, 14, 6, "u"); for (const x of [11, 20]) { c.rect(x, 0, 2, T, "w"); c.vline(x + (x < 16 ? -1 : 2), 0, T, "x") } c.rect(7, 6, 1, 20, "W"); c.rect(24, 6, 1, 20, "W"); barrier(c, 5, 6); barrier(c, 27, 31) }
}
function barrier(c, x, yb) { c.vline(x, yb - 6, 6, "x"); c.line(x - 2, yb - 9, x + 2, yb - 5, "D"); c.line(x + 2, yb - 9, x - 2, yb - 5, "W"); c.px(x, yb - 7, "D") }
sprite("n_tunnel_EW", { w: T, h: T }, (c) => tunnel(c, "EW"))
sprite("n_tunnel_NS", { w: T, h: T }, (c) => tunnel(c, "NS"))
for (const s of SHAPES) sprite("n_rail_" + s, { w: T, h: T }, (c) => { land(c); track(c, s) })
sprite("n_crossing_EW", { w: T, h: T }, (c) => levelCrossing(c, "EW"))
sprite("n_crossing_NS", { w: T, h: T }, (c) => levelCrossing(c, "NS"))
sprite("n_rail_unused15", { w: T, h: T }, (c) => land(c))
sheet("rails", ["n_tunnel_EW", "n_tunnel_NS", ...SHAPES.map((s) => "n_rail_" + s), "n_crossing_EW", "n_crossing_NS", "n_rail_unused15"], { cols: 1, pad: 0 })

// ---- power lines: a mast that stands upright, with the wires at the height of its arms
const WIRE_Y = [8, 13], WIRE_X = [12, 19]
function wires(c, ways) {
  const kx = "B"
  for (const w of ways) for (const i of [0, 1]) {
    if (w === "E") c.line(16, WIRE_Y[i], 31, WIRE_Y[i], kx); if (w === "W") c.line(0, WIRE_Y[i], 16, WIRE_Y[i], kx)
    if (w === "N") c.vline(WIRE_X[i], 0, 11, kx); if (w === "S") c.vline(WIRE_X[i], 10, T - 10, kx)
  }
}
function wireShade(c, ways) {
  for (const w of ways) {
    if (w === "E") c.shade([18, 27, 14, 1], 1); if (w === "W") c.shade([0, 27, 18, 1], 1)
    if (w === "N") c.shade([24, 0, 1, 16], 1); if (w === "S") c.shade([24, 16, 1, 16], 1)
  }
}
function mast(c) {
  c.shade([17, 26, 24, 24, 26, 26, 17, 29], 1)
  c.line(13, 28, 15, 6, "t"); c.line(18, 28, 16, 6, "x"); c.line(14, 22, 17, 17, "u"); c.line(17, 22, 14, 17, "u")
  c.rect(10, 8, 12, 2, "u"); c.hline(10, 9, 12, "x"); c.rect(10, 13, 12, 2, "u"); c.hline(10, 14, 12, "x")
  for (const x of WIRE_X) { c.px(x, 10, "Q"); c.px(x, 15, "Q") }
  c.rect(15, 3, 2, 4, "u"); c.px(15, 2, "D"); c.px(16, 2, "D")
}
function powerLine(c, ways) { land(c); wireShade(c, ways); wires(c, ways); mast(c) }
function cable(c, way) {
  water(c)
  if (way === "NS") for (const x of [12, 19]) for (let y = 1; y < T; y += 4) c.rect(x, y, 1, 2, "s"); else for (const y of [12, 19]) for (let x = 1; x < T; x += 4) c.rect(x, y, 2, 1, "s")
  c.circ(16, 16, 3, "K"); c.poly([17, 13, 14, 17, 16, 17, 15, 20, 18, 16, 16, 16], "B")
}
sprite("n_cable_NS", { w: T, h: T }, (c) => cable(c, "NS"))
sprite("n_cable_EW", { w: T, h: T }, (c) => cable(c, "EW"))
for (const s of SHAPES) sprite("n_wire_" + s, { w: T, h: T }, (c) => powerLine(c, s))
sprite("n_wire_rail_EW", { w: T, h: T }, (c) => { land(c); track(c, "EW"); for (const x of WIRE_X) c.vline(x, 0, T, "B") })
sprite("n_wire_rail_NS", { w: T, h: T }, (c) => { land(c); track(c, "NS"); for (const y of WIRE_Y) c.hline(0, y, T, "B") })
sprite("n_wire_unused15", { w: T, h: T }, (c) => land(c))
sheet("wires", ["n_cable_NS", "n_cable_EW", ...SHAPES.map((s) => "n_wire_" + s), "n_wire_rail_EW", "n_wire_rail_NS", "n_wire_unused15"], { cols: 1, pad: 0 })
// dark over sidewalk and verge like the wires of the fields, light over the asphalt, where dark ones would not be seen
const ASPHALT_FROM = 5, ASPHALT_WIDTH = 22
sprite("n_over_NS", { w: T, h: T }, (c) => { for (const x of WIRE_X) { c.vline(x, 0, T, "B"); c.vline(x, ASPHALT_FROM, ASPHALT_WIDTH, "v") } })
sprite("n_over_EW", { w: T, h: T }, (c) => { for (const y of WIRE_Y) { c.hline(0, y, T, "B"); c.hline(ASPHALT_FROM, y, ASPHALT_WIDTH, "v") } })
sheet("roadwire", ["n_over_NS", "n_over_EW"], { cols: 1, pad: 0 })

// ---- traffic: cars as layers over the road. The game counts the columns of a loop backwards, and a car moves a quarter
// of a tile per frame, so that it leaves a tile where the next one takes it over.
const CARS = [RED, YELLOW, WHITE, GLASS, VIOLET, TERRA]
function car(c, x, y, dx, dy, ramp) {
  x = Math.round(x); y = Math.round(y)
  if (dy === 0) {
    c.shade([x - 3, y - 1, 8, 4], 1); c.rect(x - 3, y - 2, 7, 4, mid(ramp)); c.hline(x - 3, y - 2, 7, hi(ramp)); c.hline(x - 3, y + 2, 7, lo(ramp)); c.px(x - 2, y + 2, "B"); c.px(x + 2, y + 2, "B")
    c.rect(x - 1, y - 1, 3, 2, "N"); c.vline(dx > 0 ? x + 3 : x - 3, y - 1, 2, "W")
  } else {
    c.rect(x - 2, y - 3, 4, 7, mid(ramp)); c.vline(x - 2, y - 3, 7, hi(ramp)); c.hline(x - 2, y + 4, 4, lo(ramp)); c.px(x - 2, y + 4, "B"); c.px(x + 1, y + 4, "B")
    c.rect(x - 1, dy > 0 ? y : y - 1, 2, 2, "N"); c.hline(x - 1, dy > 0 ? y + 3 : y - 3, 2, "W")
  }
}
// lane is the distance of the cars from the middle of the road
const LANE = 5, WIDE_LANE = 7
function onWay(c, ways, step, heavy, lane = LANE) {
  const at = (p) => (((p + step * 8) % T) + T) % T
  const gaps = heavy ? [0, 11, 22] : [0]
  const cars = (from, k) => gaps.map((g, i) => [at(from + g), CARS[(k + i) % CARS.length]])
  if (ways === "EW") { for (const [p, r] of cars(6, 0)) drive(c, p, (q) => car(c, q, 16 + lane, 1, 0, r)); for (const [p, r] of cars(18, 3)) drive(c, p, (q) => car(c, T - q, 16 - lane, -1, 0, r)) }
  if (ways === "NS") { for (const [p, r] of cars(6, 1)) drive(c, p, (q) => car(c, 16 - lane, q, 0, 1, r)); for (const [p, r] of cars(18, 4)) drive(c, p, (q) => car(c, 16 + lane, T - q, 0, -1, r)) }
  if (CORNER[ways]) {
    const [cx, cy] = CORNER[ways], sx = cx ? -1 : 1, sy = cy ? -1 : 1
    // cars keep right, so the lane near the corner of these two curves runs from its north or south end
    const inner = ways === "ES" || ways === "NW"
    for (const [radius, from, k, turn] of [[16 - lane, 6, 0, inner], [16 + lane, 18, 3, !inner]]) for (const [p, r] of cars(from, k).slice(0, radius < 16 ? 2 : 3)) {
      const a = ((turn ? p : T - p) / T) * (Math.PI / 2), x = cx + sx * Math.cos(a) * radius, y = cy + sy * Math.sin(a) * radius
      const flat = Math.sin(a) > 0.7; car(c, x, y, flat ? (Math.sign(turn ? -sx : sx)) : 0, flat ? 0 : (turn ? sy : -sy), r)
    }
  }
}
function drive(c, p, f) { f(p); if (p < 5) f(p + T); if (p > T - 5) f(p - T) }
const LIGHT_ORDER = [0, 3, 2, 1]
function trafficSheet(c) {
  const rows = { 0: "EW", 1: "NS", 4: "NE", 5: "ES", 6: "SW", 7: "NW" }
  for (let col = 0; col < 8; col++) {
    const step = LIGHT_ORDER[col % 4], heavy = col > 3
    for (const [row, ways] of Object.entries(rows)) c.stamp(`_cars_${ways}_${step}_${heavy ? 1 : 0}`, col * T, row * T)
    c.stamp(`_cars_X_${step}_${heavy ? 1 : 0}`, col * T, 12 * T)
  }
}
for (const step of [0, 1, 2, 3]) for (const h of [0, 1]) {
  for (const w of ["EW", "NS", "NE", "ES", "SW", "NW"]) sprite(`_cars_${w}_${step}_${h}`, { w: T, h: T }, (c) => onWay(c, w, step, h === 1))
  sprite(`_cars_X_${step}_${h}`, { w: T, h: T }, (c) => { onWay(c, "EW", step, false); if (h) onWay(c, "NS", (step + 2) % 4, false) })
}
scene("traffic", { w: 8 * T, h: 16 * T }, (c) => trafficSheet(c))

// the same cars on the lanes of the wide road, which leave its median free; a row for each way and one for the crossing
const WIDE_ROWS = ["EW", "NS", "NE", "ES", "SW", "NW"]
scene("wide_traffic", { w: 8 * T, h: 7 * T }, (c) => {
  for (let col = 0; col < 8; col++) {
    const suffix = `${LIGHT_ORDER[col % 4]}_${col > 3 ? 1 : 0}`
    for (const [row, ways] of [...WIDE_ROWS, "X"].entries()) c.stamp(`_wide_cars_${ways}_${suffix}`, col * T, row * T)
  }
})
for (const step of [0, 1, 2, 3]) for (const h of [0, 1]) {
  for (const w of WIDE_ROWS) sprite(`_wide_cars_${w}_${step}_${h}`, { w: T, h: T }, (c) => onWay(c, w, step, h === 1, WIDE_LANE))
  sprite(`_wide_cars_X_${step}_${h}`, { w: T, h: T }, (c) => { onWay(c, "EW", step, false, WIDE_LANE); if (h) onWay(c, "NS", (step + 2) % 4, false, WIDE_LANE) })
}
