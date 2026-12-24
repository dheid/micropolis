// Builds the public buildings, the clean copies of the smoke layers and tiles/misc_animation.png, whose pictures are parts
// of the buildings again: a part that moves is drawn by the function of its building with another phase, so it always fits.
include("public.px.js")
include("terrain.px.js")
include("networks.px.js")

const PUBLIC = { police, firestation, cityhall, museum, station, stage, large_park: largePark, solar: solarPlant }
for (const [name, draw] of Object.entries(PUBLIC)) sprite(name, { w: 96, h: 96 }, (c) => draw(c))
sprite("wind", { w: T, h: T }, (c) => wind(c, true))
sprite("wind_tower", { w: T, h: T }, (c) => wind(c, false))
LANDMARKS.forEach((draw, i) => sprite(`l_landmark${i}`, { w: T, h: T }, draw))
sheet("landmarks", LANDMARKS.map((_, i) => `l_landmark${i}`), { cols: 1, pad: 0 })
sprite("coal", { w: 128, h: 128 }, (c) => coal(c))
sprite("nuclear", { w: 128, h: 128 }, (c) => nuclear(c))
sprite("stadium", { w: 128, h: 128 }, (c) => stadium(c, false))
sprite("stadium2", { w: 128, h: 128 }, (c) => stadium(c, true))
sprite("seaport", { w: 128, h: 128 }, (c) => seaport(c))
sprite("airport", { w: 192, h: 192 }, (c) => airport(c))
// the modern mode draws its smoke itself, so these layers over the chimneys are empty
for (const n of ["03", "04", "07", "08"]) sprite(`ind${n}_smoke_frames`, { w: 384, h: 96 }, () => {})
sprite("coal_smoke_frames", { w: 512, h: 128 }, () => {})

// ---- misc_animation: one column of 133 cells
const cells = new Array(133).fill("m_land")
sprite("m_land", { w: T, h: T }, (c) => land(c))
/** Fills cells with one tile of a building in all its phases; column and row of the tile in the building. */
function moving(first, phases, name, size, draw, column, row) {
  for (let i = 0; i < phases; i++) {
    sprite(`_${name}${i}_${row}`, { w: size * T, h: size * T }, (c) => draw(c, i))
    cells[first + i] = `m_${name}${i}_${row}`
    sprite(cells[first + i], { w: T, h: T }, stamp(`_${name}${i}_${row}`, -column * T, -row * T))
  }
}
// the sign on places without power
cells[0] = "m_bolt"
sprite("m_bolt", { w: T, h: T }, (c) => { c.rect(0, 0, T, T, "y"); c.dither(0, 0, T, T, "y", "x", 0.4); c.poly([16, 1, 31, 28, 1, 28], "B"); c.poly([16, 4, 28, 26, 4, 26], "K"); c.poly([18, 9, 11, 18, 15, 18, 13, 25, 21, 15, 17, 15], "B"); c.line(5, 4, 27, 29, "D", 3) })
// the open bridge: each leaf stands up at its end of the gap, so it reaches into the tile behind it
function leafEast(c, dx, dy, flip) {
  const X = (x) => (flip ? 31 - x - dx : x - dx), Y = (y) => y - dy, box = (x, y, w, h, k) => { for (let i = 0; i < w; i++) c.vline(X(x + i), Y(y), h, k) }
  water(c); box(0, 59, 14, 4, "p"); box(5, 58, 6, 6, "t"); box(0, 35, 12, 24, "y"); box(0, 35, 12, 1, "w"); box(0, 36, 12, 1, "D"); box(0, 57, 12, 3, "D"); box(4, 47, 6, 2, "W")
  for (let i = 0; i < 17; i++) { const y = Math.round(i * 1.55); box(12 + i, 36 - y, 1, 22, i > 14 ? "K" : "z"); box(12 + i, 35 - y, 1, 1, "w"); box(12 + i, 36 - y, 1, 1, "D"); box(12 + i, 58 - y, 1, 3, "C"); if (i % 8 > 1 && i % 8 < 7) box(12 + i, 47 - y, 1, 2, "W") }
  box(28, 9, 2, 3, "D"); box(28, 32, 2, 3, "D")
}
sprite("m_leaf0", { w: T, h: T }, (c) => leafEast(c, 0, 32, false)); sprite("m_leaf1", { w: T, h: T }, (c) => leafEast(c, 0, 0, false))
sprite("m_leaf2", { w: T, h: T }, (c) => leafEast(c, 0, 32, true)); sprite("m_leaf3", { w: T, h: T }, (c) => leafEast(c, 0, 0, true))
for (let i = 0; i < 4; i++) cells[1 + i] = "m_leaf" + i
function leafNorth(c, far) {
  water(c); c.rect(28, 0, 4, far ? 12 : T, "p"); c.rect(4, far ? 0 : 20, 24, 12, "y")
  // the far leaf shows its underside, the near one its lanes
  const y = far ? 6 : 1, k = far ? "t" : "z"; c.rect(4, y, 24, 22, k); c.rect(4, y, 24, 2, "K"); for (const x of [4, 5]) { c.vline(x, 0, far ? 28 : T, x === 4 ? "E" : "D"); c.vline(x + 22, 0, far ? 28 : T, x === 4 ? "D" : "C") }
  if (far) { for (let i = 0; i < 3; i++) c.rect(6, y + 6 + i * 6, 20, 2, "u"); c.line(7, y + 4, 24, y + 20, "u"); c.line(24, y + 4, 7, y + 20, "u"); c.rect(4, 28, 24, 2, "p") } else { c.rect(15, 6, 2, 6, "W"); c.rect(15, 16, 2, 5, "W"); c.rect(15, 26, 2, 5, "W") }
  c.rect(4, y, 2, 2, "D"); c.rect(26, y, 2, 2, "D")
}
sprite("m_leaf4", { w: T, h: T }, (c) => leafNorth(c, true)); sprite("m_leaf6", { w: T, h: T }, (c) => leafNorth(c, false)); sprite("m_leaf5", { w: T, h: T }, (c) => water(c)); sprite("m_leaf7", { w: T, h: T }, (c) => water(c, [[14, 9], [4, 24]]))
for (let i = 0; i < 4; i++) cells[121 + i] = "m_leaf" + (4 + i)
moving(5, 8, "airport", 6, airport, 2, 0)
moving(25, 8, "works", 3, (c, i) => { lot(c, 3, "works", 0, 60); OLD[0](c, i) }, 0, 0)
moving(105, 8, "match", 4, (c, i) => stadium(c, true, i), 2, 1)
moving(113, 8, "match", 4, (c, i) => stadium(c, true, i), 2, 2)
moving(125, 4, "atom", 4, nuclear, 1, 2)
// the fountain of the small parks
for (let i = 0; i < 4; i++) {
  cells[13 + i] = "m_fountain" + i
  sprite(cells[13 + i], { w: T, h: T }, (c) => {
    parkGround(c); c.shade([19, 20, 11], 1); c.circ(15.5, 17, 12, "w"); c.circ(15.5, 17, 10, "!"); c.circ(15.5, 17.5, 9, "@"); c.ring(15.5, 17, 4 + i * 1.4, "Q"); c.circ(15.5, 15, 3, "v"); c.rect(14, 8, 4, 8, "w"); c.vline(17, 8, 8, "u"); c.rect(12, 7, 8, 2, "w")
    for (const s of [-1, 1]) for (let k = 0; k < 7; k++) { const t = k / 6, x = 15.5 + s * (1 + t * 7), y = 6 - Math.sin(t * 2.4) * 5 + t * 11; if ((k + i) % 4) c.px(Math.round(x), Math.round(y), "W") }
    c.rect(15, 1 + (i >> 1), 2, 6, "W"); flowers(c, 1, 27, 9, 4, "DKZ", 3, 0.4); flowers(c, 23, 27, 8, 4, "DKZ", 5, 0.4)
  })
}
// the small explosion of a crash: a ball of fire, then rubble
for (let i = 0; i < 8; i++) {
  cells[33 + i] = "m_blast" + i
  sprite(cells[33 + i], { w: T, h: T }, (c) => {
    if (i > 3) rubble(c, 0); else land(c)
    const r = rnd(7), size = [4, 9, 14, 15, 11, 7, 3, 0][i]
    for (const [k, q] of [["8", 1], ["9", 0.72], ["$", 0.45]]) { const p = []; for (let n = 0; n < 18; n++) { const a = (n / 18) * 6.283, d = size * q * (n % 2 ? 0.65 : 1); p.push(16 + Math.cos(a) * d, 16 + Math.sin(a) * d) } if (size > 1) c.poly(p, k) }
    if (i > 1 && i < 7) for (let n = 0; n < 9; n++) { const a = r() * 6.28, d = 6 + i * 1.6; c.circ(Math.round(16 + Math.cos(a) * d), Math.round(16 + Math.sin(a) * d), 2.4 - i * 0.2, "y") }
  })
}
sheet("misc_animation", cells.map((name, i) => { sprite("c_" + i + "_", { w: T, h: T }, stamp(name, 0, 0)); return "c_" + i + "_" }), { cols: 1, pad: 0 })
