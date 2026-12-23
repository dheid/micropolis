// sprites/obj*-*.png and rotor.png: everything that moves. The map adds the shadow (SpriteShadows), so there is none here.
include("solid.px.js")
const S2 = 64, S3 = 96

// ---- obj1 the train and obj8 the bus: north-south, east-west and the two diagonals; the fifth train is under water
const WAYS = [0, 90, 135, 45]
WAYS.forEach((angle, i) => {
  const y = i ? 37 : 40
  sprite("obj1-" + i, { w: S2, h: S2 }, (c) => solid(c, 32, y, angle, 18, tram, { reach: 30 }))
  sprite("obj8-" + i, { w: S2, h: S2 }, (c) => solid(c, 32, y, angle, 18, bus, { reach: 26 }))
})
sprite("obj1-4", { w: S2, h: S2 }, () => {})

// ---- obj2 the helicopter: nose down, skids free, the blades a turning blur; it never stands on the ground
function disc(c, below, cx, cy, rx, ry, blades) {
  for (let y = Math.floor(cy - ry); y <= cy + ry; y++) for (let x = Math.floor(cx - rx); x <= cx + rx; x++) {
    const u = (x + 0.5 - cx) / rx, v = (y + 0.5 - cy) / ry, d = Math.hypot(u, v)
    if (d > 1) continue
    // behind each blade the veil is thick and fades until the next one comes
    const behind = ((((Math.atan2(v, u) - 0.5) * blades) / (2 * Math.PI)) % 1 + 1) % 1
    veil(c, x, y, below, d > 0.93 ? 0.6 : 0.12 + 0.4 * (1 - behind) ** 2)
  }
}
HEADINGS.forEach((angle, i) => sprite("obj2-" + i, { w: S2, h: S2 }, (c) => {
  const a = (angle * Math.PI) / 180, sin = Math.sin(a), cos = Math.cos(a)
  const below = solid(c, 32 - Math.round(sin * -4), 44 - Math.round(cos * 2), angle, 24, (f, r, z) => helicopter(f, r, z + f * 0.2), { reach: 30, low: -6 })
  const hx = 32 + sin * 5, hy = 44 - cos * 3 - 18
  disc(c, below, hx, hy, 23, 19, 4)
  for (let k = 0; k < 4; k++) { const w = 0.5 + (k * Math.PI) / 2; c.line(hx, hy, hx + Math.cos(w) * 21, hy + Math.sin(w) * 17, "y") }
  c.rect(Math.round(hx) - 1, Math.round(hy) - 1, 3, 3, "D")
}))

// ---- obj3 the airplane: eight headings, then the take-off to the east, smallest where it leaves the runway
HEADINGS.forEach((angle, i) => sprite("obj3-" + i, { w: S3, h: S3 }, (c) => solid(c, 48, 54, angle, 24, airliner)))
;[0.88, 0.74, 0.6].forEach((scale, i) => sprite("obj3-" + (8 + i), { w: S3, h: S3 }, (c) => solid(c, 48, 52, 90, 34, (f, r, z) => airliner(f, r, z - 6 - f * 0.12), { scale })))

// ---- obj4 the ship
HEADINGS.forEach((angle, i) => sprite("obj4-" + i, { w: S3, h: S3 }, (c) => solid(c, 48, 56, angle, 30, freighter, { scale: 0.9 })))

// ---- obj5 the monster: three steps to each diagonal, then one picture to each side; it stands on the same spot in every heading, as high as the
// long tail of the heading north allows
const FEET = 62
;[45, 135, 225, 315].forEach((angle, d) => [-1, 0, 1].forEach((step, i) => sprite("obj5-" + (d * 3 + i), { w: S3, h: S3 }, (c) => solid(c, 48, FEET, angle, 54, monster(step), { reach: 46, scale: 0.94 }))))
;[0, 90, 180, 270].forEach((angle, i) => sprite("obj5-" + (12 + i), { w: S3, h: S3 }, (c) => solid(c, 48, FEET, angle, 54, monster(1), { reach: 46, scale: 0.94 })))

// ---- obj6 the tornado stands upright like a tower and carries off what it meets
for (let frame = 0; frame < 3; frame++) sprite("obj6-" + frame, { w: S3, h: S3 }, (c) => {
  const r = rnd(5 + frame)
  c.ellipse(48, 86, 17, 6, "n"); c.ellipse(46, 85, 13, 4, "o")
  for (let y = 86; y > 8; y--) {
    const t = (86 - y) / 78, half = 4 + t ** 1.6 * 34, mid2 = 48 + Math.sin(t * 5 + frame * 2.1) * 6 * (1 - t * 0.4)
    for (let x = Math.round(mid2 - half); x <= mid2 + half; x++) {
      const u = (x - mid2) / half, band = (y * 0.55 + u * 5 + frame * 3.1 + 60) % 7
      c.px(x, y, u < -0.72 ? "v" : u < -0.1 ? (band < 2 ? "w" : "v") : u < 0.5 ? (band < 2 ? "v" : "u") : u < 0.82 ? (band < 2 ? "u" : "t") : "z")
    }
  }
  c.ellipse(48 + Math.sin(5 + frame * 2.1) * 4, 11, 40, 8, "u"); c.ellipse(46 + Math.sin(5 + frame * 2.1) * 4, 9, 34, 5, "v"); c.ellipse(48 + Math.sin(5 + frame * 2.1) * 4, 10, 18, 2.6, "t")
  const turn = (frame * 2 * Math.PI) / 3, spot = (a, rx, y) => [Math.round(48 + Math.cos(turn + a) * rx), Math.round(y + Math.sin(turn + a) * 5)]
  const [cx, cy] = spot(0, 33, 42); c.rect(cx - 5, cy - 3, 10, 5, "W"); c.rect(cx - 3, cy - 3, 3, 2, "B"); c.rect(cx + 2, cy - 1, 2, 2, "B"); c.rect(cx + 5, cy - 5, 4, 4, "W"); c.rect(cx + 7, cy - 3, 3, 2, "Z"); c.px(cx + 6, cy - 6, "B"); for (const l of [-4, -2, 2, 4]) c.vline(cx + l, cy + 2, 2, "B")
  const [hx, hy] = spot(2.1, 25, 62); c.poly([hx - 6, hy, hx, hy - 6, hx + 6, hy], "D"); c.rect(hx - 4, hy, 8, 5, "7"); c.rect(hx - 1, hy + 2, 2, 3, "2")
  const [bx, by] = spot(4.2, 30, 28); c.line(bx - 4, by, bx + 4, by - 3, "3", 2); for (let i = 0; i < 12; i++) c.rect(Math.round(20 + r() * 56), Math.round(22 + r() * 62), 2, 2, "23GB"[i % 4])
})

// ---- obj7 the explosion: a ball of fire that opens into sparks and dark puffs
for (let frame = 0; frame < 6; frame++) sprite("obj7-" + frame, { w: S3, h: S3 }, (c) => {
  const r = rnd(71), size = [13, 24, 33, 38, 41, 44][frame]
  if (frame > 1) for (let i = 0; i < 16; i++) { const a = r() * 6.28, d = size * (0.35 + r() * 0.5), s = Math.max(1, [0, 0, 8, 7, 4.5, 2.5][frame] * (0.6 + r() * 0.6)); c.circ(Math.round(48 + Math.cos(a) * d), Math.round(48 + Math.sin(a) * d * 0.9 - frame * 2), s, i % 3 ? "y" : "z") }
  if (frame < 4) for (const [k, q] of [["8", 1], ["9", 0.76], ["$", 0.5], ["W", 0.24]]) {
    const points = []; for (let i = 0; i < 24; i++) { const a = (i / 24) * 6.283, d = size * q * (i % 2 ? 0.68 + r() * 0.12 : 0.88 + r() * 0.12) * (frame === 3 ? 0.62 : 1); points.push(48 + Math.cos(a) * d, 48 + Math.sin(a) * d * 0.92) }
    if (frame < 3 || k !== "W") c.poly(points, k)
  }
  if (frame > 0) for (let i = 0; i < 22; i++) { const a = (i / 22) * 6.283 + r() * 0.2, d = size * (0.9 + r() * 0.12), k = "8$9"[i % 3], x = Math.round(48 + Math.cos(a) * d), y = Math.round(48 + Math.sin(a) * d * 0.92); if (frame < 5 || i % 2) c.rect(x, y, frame < 4 ? 3 : 2, frame < 4 ? 3 : 2, k); if (frame === 2 || frame === 3) c.line(x, y, 48 + Math.cos(a) * d * 0.8, 48 + Math.sin(a) * d * 0.74, k) }
})

// ---- the blades of the wind power plant, turned around (16 | 14) by the map
sprite("rotor", { w: T, h: T }, (c) => {
  for (const a of [-90, 30, 150]) { const w = (a * Math.PI) / 180, x = 16 + Math.cos(w) * 13, y = 14 + Math.sin(w) * 13, nx = -Math.sin(w), ny = Math.cos(w); c.poly([16 - nx, 14 - ny, 16 + nx * 2.4 + Math.cos(w) * 3, 14 + ny * 2.4 + Math.sin(w) * 3, x, y], "W"); c.line(16, 14, x, y, "v"); c.line(16 + Math.cos(w) * 10, 14 + Math.sin(w) * 10, x, y, "D") }
  c.rect(14, 12, 4, 4, "u"); c.rect(15, 13, 2, 2, "K")
})
