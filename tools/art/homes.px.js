// tiles/res_zones.png and res_houses.png: the residential zones. The four values of the land differ in everything: from
// trailers on dusty ground over brick houses and wooden cubes to villas with a pool. The densities of a value grow in height.
if (typeof T === "undefined") include("kit.px.js")
const L3 = 3 * T

// ---- parts of homes
/** Balconies along the front, one per storey, with plants on every other one. */
function balconies(c, x, y, w, rows, o = {}) {
  const { dy = 7, rail = "w", plant = true } = o
  for (let j = 0; j < rows; j++) { c.rect(x, y + j * dy, w, 2, rail); c.hline(x, y + j * dy + 2, w, "t"); if (plant && j % 2 === (o.phase ?? 0)) { c.hline(x + 1, y + j * dy - 1, Math.min(4, w - 2), "k"); c.px(x + 2, y + j * dy - 1, "Z") } }
}
function laundry(c, x, y, w) { c.vline(x, y, 6, "2"); c.vline(x + w, y, 6, "2"); c.hline(x, y, w, "t"); for (let i = 2, n = 0; i < w - 3; i += 5, n++) c.rect(x + i, y + 1, 3, 3 + (n % 2), "DKZOX"[n % 5]) }
function vegetables(c, x, y, w, h) { c.rect(x, y, w, h, "2"); for (let j = 1; j < h; j += 3) for (let i = 1; i < w - 1; i += 3) { c.px(x + i, y + j, "l"); c.px(x + i + 1, y + j, j % 2 ? "k" : "G") } }
function court(c, x, y, w, h) { c.rect(x, y, w, h, "G"); c.box(x, y, w, h, "w"); c.vline(x + (w >> 1), y, h, "w"); c.ring(x + (w >> 1), y + (h >> 1), 3, "w"); for (const bx of [x + 1, x + w - 3]) { c.rect(bx, y + (h >> 1) - 5, 2, 4, "w"); c.px(bx, y + (h >> 1) - 1, "D") } }
function tennis(c, x, y, w, h) { c.rect(x, y, w, h, "O"); c.box(x + 1, y + 1, w - 2, h - 2, "w"); c.hline(x + 1, y + (h >> 1), w - 2, "w"); c.hline(x, y + (h >> 1) - 1, w, "Q"); c.vline(x + (w >> 1), y + 4, h - 8, "w"); c.px(x + 5, y + 4, "K") }
function playground(c, x, y) { c.ellipse(x + 9, y + 7, 11, 7, "o"); c.line(x + 2, y + 9, x + 5, y + 1, "D"); c.line(x + 8, y + 9, x + 5, y + 1, "D"); c.line(x + 5, y + 1, x + 14, y + 1, "D"); c.line(x + 14, y + 1, x + 12, y + 9, "D"); c.line(x + 14, y + 1, x + 17, y + 9, "D"); c.vline(x + 10, y + 2, 5, "t"); c.hline(x + 9, y + 7, 3, "K") }
function trampoline(c, x, y) { c.shade([x + 1, y + 3, 6], 1); c.ellipse(x, y, 6, 4.5, "S"); c.ellipse(x, y, 4.6, 3.2, "x") }
function mural(c, x, y, w, h, kind) {
  if (kind === "whale") { c.rect(x, y, w, h, "Q"); c.ellipse(x + w / 2 - 1, y + h * 0.6, w * 0.36, h * 0.16, "O"); c.rect(x + w - 7, y + h * 0.6 - 7, 2, 6, "O"); c.rect(x + w - 9, y + h * 0.6 - 8, 6, 2, "O"); c.px(x + 5, y + h * 0.6 - 1, "w"); c.vline(x + 9, y + h * 0.3, 4, "w"); c.px(x + 8, y + h * 0.3 - 1, "w"); c.px(x + 10, y + h * 0.3 - 1, "w") }
  if (kind === "sun") { c.rect(x, y, w, h, "Z"); c.circ(x + w / 2, y + h * 0.55, w * 0.27, "K"); for (let i = 0; i < 8; i++) { const a = i * 0.785; c.px(x + w / 2 + Math.cos(a) * w * 0.4, y + h * 0.55 + Math.sin(a) * w * 0.4, "K") } }
  if (kind === "stripes") { ["D", "G", "K", "P", "V"].forEach((k, i) => c.rect(x, y + Math.round((i * h) / 5), w, Math.ceil(h / 5), k)) }
}
/** A small house with a gable to the side: walls, roof, a door and two windows. */
function cottage(c, x, yb, w, wall, roof, o = {}) {
  const h = o.h ?? 9, d = o.d ?? 13
  gable(c, x, yb, w, d, h, wall, roof, o)
  const m = x + (w >> 1)
  door(c, m - 2, yb, 4, 7, o.door ?? "1")
  windows(c, x + 2, yb - h + 3, 1, 1, { w: 4, h: 4, lit: o.lit ?? 1, seed: x }); windows(c, x + w - 6, yb - h + 3, 1, 1, { w: 4, h: 4, lit: 0, seed: yb })
  if (!o.plain) { c.rect(x + w - 6, yb - h - d - 2, 3, 6, "2"); c.hline(x + w - 7, yb - h - d - 3, 5, "3") }
}
/** A cube of the modern kind: plaster and wood, big panes, a green or solar roof. */
function cube(c, x, yb, w, d, h, wall, o = {}) {
  block(c, x, yb, w, d, h, wall, o.roof ?? ROOF)
  if (o.wood) { c.rect(x + 1, yb - h + 1, Math.round(w * 0.35), h - 1, "3"); for (let i = 2; i < w * 0.35; i += 2) c.vline(x + i, yb - h + 1, h - 1, "2") }
  if (o.garden) roofGarden(c, x + 3, yb - h - d + 3, w - 6, d - 6, x)
  if (o.solar) solar(c, x + 4, yb - h - d + 3, Math.floor((w - 6) / 6), 5, Math.min(7, d - 5))
  const g = Math.round(w * 0.4), rows = Math.floor((h - 1) / 8)
  for (let j = 0; j < rows; j++) windows(c, x + g, yb - h + 3 + j * 8, Math.floor((w - g - 1) / 7), 1, { w: 6, h: 5, dx: 7, lit: 0.5, seed: x + j })
  door(c, x + 3, yb, 4, 7, "D")
}

// ---- value 0: little money, many ideas
const POOR = [
  (c) => {
    trailer(c, 10, 34, 32, "P"); trailer(c, 54, 42, 32, "E"); trailer(c, 14, 78, 30, "K")
    vegetables(c, 58, 56, 26, 12); laundry(c, 10, 44, 24); tree(c, 82, 86, "autumn", 6); tree(c, 50, 26, "bush")
    for (const [x, y] of [[54, 84], [59, 86], [56, 81]]) { c.circ(x, y, 2.5, "B"); c.px(x, y, "u") }
  },
  (c) => {
    slab(c, 10, 46, 42, 14, 24, 3, "K", 1); slab(c, 44, 88, 42, 14, 24, 3, "P", 5)
    court(c, 9, 62, 28, 22); laundry(c, 60, 34, 24); tree(c, 84, 28, "round", 6); tree(c, 64, 47, "bush"); tree(c, 14, 60, "bush")
  },
  (c) => {
    slab(c, 8, 56, 34, 14, 36, 5, "D", 2); slab(c, 52, 50, 34, 14, 32, 4, "K", 3); slab(c, 26, 90, 46, 13, 24, 3, "V", 7)
    laundry(c, 76, 62, 13); tree(c, 14, 78, "round", 6); tree(c, 84, 86, "autumn", 6); vegetables(c, 8, 82, 14, 8)
  },
  (c) => {
    slab(c, 7, 74, 38, 15, 50, 7, "P", 2, "whale"); slab(c, 51, 80, 38, 15, 56, 8, "Z", 4, "sun")
    court(c, 12, 78, 28, 12); tree(c, 48, 92, "round", 5); tree(c, 84, 92, "bush"); laundry(c, 55, 83, 20)
  },
]
function trailer(c, x, yb, w, stripe) {
  block(c, x, yb, w, 11, 8, WHITE, ROOF, { flat: true })
  c.rect(x + 1, yb - 4, w - 2, 2, stripe); windows(c, x + 3, yb - 7, 1, 1, { w: 5, h: 3, lit: 1 }); windows(c, x + w - 14, yb - 7, 2, 1, { w: 4, h: 3, dx: 6, lit: 0 })
  door(c, x + 12, yb, 4, 7, "2"); for (let i = 4; i < w; i += 5) c.vline(x + i, yb - 18, 9, "v"); dish(c, x + w - 5, yb - 14); c.rect(x + 3, yb - 16, 5, 4, "F"); c.hline(x + 3, yb - 16, 5, "G")
  c.rect(x + 2, yb, 2, 1, "B"); c.rect(x + w - 5, yb, 2, 1, "B")
}
/** A block of flats made of concrete panels, with a painted wall or painted stairs. */
function slab(c, x, yb, w, d, h, floors, k, seed, art) {
  block(c, x, yb, w, d, h, CONCRETE, "xyzz")
  const from = art ? 16 : 3
  windows(c, x + from, yb - h + 3, Math.floor((w - from - 2) / 6), floors, { w: 4, h: 4, dx: 6, dy: 7, seed, lit: 0.4, sill: "t" })
  if (art) mural(c, x + 1, yb - h + 1, 14, h - 1, art); else for (let j = 0; j < floors; j++) c.rect(x + w - 7, yb - h + 3 + j * 7, 4, 4, j % 2 ? k : "w")
  door(c, x + (w >> 1), yb, 5, 6, k); dish(c, x + 6, yb - h - 8); dish(c, x + w - 8, yb - h - 5); ac(c, x + 14, yb - h - 9); c.rect(x + w - 16, yb - h - d + 2, 6, 5, "v"); c.hline(x + w - 16, yb - h - d + 7, 6, "t")
}

// ---- value 1: brick and tiles
const PLAIN = [
  (c) => {
    c.rect(44, 4, 6, 88, "o"); cottage(c, 11, 36, 24, CREAM, TERRA); cottage(c, 60, 38, 24, RED, TERRA, { door: "O" }); cottage(c, 10, 80, 24, BRICK, "NOP", { door: "K" }); cottage(c, 59, 82, 25, WHITE, TERRA, { door: "D" })
    path(c, 23, 37, 21, 3); path(c, 50, 40, 21, 3); path(c, 21, 82, 23, 3); path(c, 50, 84, 21, 3)
    tree(c, 13, 54, "round", 6); tree(c, 84, 56, "round", 6); tree(c, 37, 66, "bush"); flowers(c, 56, 46, 18, 5, "DKZ", 3)
  },
  (c) => {
    const w = 19, walls = [RED, CREAM, "NOP", TERRA]
    for (let i = 0; i < 4; i++) { const x = 9 + i * 20; gableFront(c, x, 58, w, 22, 18, walls[i], i % 2 ? TERRA : "123", { bare: i < 3, rise: 7 }); windows(c, x + 3, 43, 2, 1, { w: 4, h: 4, dx: 9, seed: i + 3, lit: 0.5 }); windows(c, x + 11, 51, 1, 1, { w: 5, h: 4, lit: i % 2 }); door(c, x + 3, 58, 4, 8, "DOKV"[i]); path(c, x + 3, 59, 4, 12) }
    c.rect(4, 71, 88, 5, "o"); playground(c, 14, 77); tree(c, 48, 90, "round", 6); tree(c, 66, 91, "blossom", 6); tree(c, 84, 90, "round", 6)
  },
  (c) => {
    gable(c, 10, 46, 76, 16, 24, BRICK, TERRA); windows(c, 14, 25, 12, 3, { w: 4, h: 4, dx: 6, seed: 4, lit: 0.35, sill: "4" }); door(c, 45, 46, 6, 6, "O")
    gableFront(c, 9, 90, 26, 18, 24, CREAM, TERRA, { rise: 8 }); windows(c, 13, 71, 3, 2, { w: 4, h: 4, dx: 7, seed: 8, lit: 0.5 }); door(c, 20, 90, 5, 7)
    gableFront(c, 61, 90, 26, 18, 24, RED, TERRA, { rise: 8 }); windows(c, 65, 71, 3, 2, { w: 4, h: 4, dx: 7, seed: 9, lit: 0.5 }); door(c, 72, 90, 5, 7, "K")
    c.rect(40, 50, 16, 42, "o"); tree(c, 48, 72, "round", 7); bench(c, 44, 78); flowers(c, 41, 84, 14, 7, "DKZ", 4)
  },
  (c) => {
    block(c, 9, 72, 38, 18, 46, BRICK, "123W".slice(0, 3)); windows(c, 13, 29, 5, 6, { w: 4, h: 4, dx: 7, seed: 3, lit: 0.35, sill: "4" }); roofGarden(c, 13, 11, 20, 11, 4); waterTank(c, 40, 24)
    block(c, 50, 88, 38, 20, 56, RED, TERRA); windows(c, 54, 35, 5, 7, { w: 4, h: 4, dx: 7, seed: 6, lit: 0.4, sill: "E" }); roofGarden(c, 66, 15, 18, 13, 7); ac(c, 55, 19); parasol(c, 58, 26, "K")
    door(c, 25, 72, 6, 6, "O"); door(c, 66, 88, 6, 6, "K"); awning(c, 63, 79, 12, "K"); path(c, 25, 73, 6, 19); tree(c, 13, 90, "round", 6); tree(c, 38, 90, "autumn", 5)
  },
]
function waterTank(c, x, yb) { c.vline(x - 4, yb - 5, 6, "x"); c.vline(x + 3, yb - 5, 6, "x"); c.vline(x, yb - 4, 5, "x"); c.rect(x - 5, yb - 14, 10, 9, "3"); c.vline(x - 5, yb - 14, 9, "4"); c.vline(x + 4, yb - 14, 9, "2"); c.hline(x - 5, yb - 11, 10, "2"); c.poly([x - 6, yb - 14, x, yb - 19, x + 6, yb - 14], "2"); c.poly([x - 6, yb - 14, x, yb - 19, x, yb - 14], "3") }
waterTank = upright(waterTank, 10)

// ---- value 2: new wood, plaster, gardens on the roof
const FINE = [
  (c) => {
    cube(c, 11, 44, 36, 18, 11, WHITE, { wood: true, solar: true }); cube(c, 50, 86, 36, 18, 11, CREAM, { wood: true, garden: true })
    pool(c, 60, 16, 22, 14); parasol(c, 55, 22, "K"); trampoline(c, 29, 58); path(c, 14, 45, 5, 47); path(c, 19, 88, 34, 4)
    tree(c, 34, 80, "round", 7); tree(c, 82, 54, "blossom", 6); tree(c, 44, 68, "bush"); hedge(c, 50, 50, 24, 4); flowers(c, 24, 72, 7, 10, "DKZ", 9)
  },
  (c) => {
    cube(c, 9, 52, 24, 20, 19, WHITE, { wood: true, garden: true }); cube(c, 36, 52, 24, 20, 19, "FGH", { garden: true }); cube(c, 63, 52, 24, 20, 19, CREAM, { wood: true, solar: true })
    c.rect(4, 60, 88, 5, "w"); for (const x of [13, 40, 67]) path(c, x, 53, 4, 7, "w"); bed(c, 10, 70, 22, 12, "DKZ", 4); tree(c, 44, 88, "round", 8); bench(c, 56, 80); tree(c, 80, 88, "blossom", 7); tree(c, 14, 92, "bush")
  },
  (c) => {
    // terraces: each storey steps back and leaves a garden to the one below
    block(c, 10, 84, 76, 12, 10, WHITE, ROOF, { flat: true }); roofGarden(c, 12, 63, 72, 10, 3); windows(c, 14, 76, 10, 1, { w: 5, h: 5, dx: 7, seed: 1, lit: 0.4 })
    block(c, 16, 64, 64, 12, 12, "567", ROOF, { flat: true, bare: true }); roofGarden(c, 18, 41, 60, 10, 8); windows(c, 20, 54, 8, 1, { w: 5, h: 5, dx: 7, seed: 2, lit: 0.4 })
    block(c, 24, 42, 48, 18, 12, WHITE, ROOF, { bare: true }); windows(c, 28, 32, 6, 1, { w: 5, h: 5, dx: 7, seed: 3, lit: 0.6 }); solar(c, 30, 15, 4, 5, 10); c.rect(60, 16, 7, 6, "v"); c.hline(60, 22, 7, "t")
    for (const x of [20, 48, 76]) tree(c, x, 71, "bush"); for (const x of [30, 62]) tree(c, x, 50, "bush"); door(c, 45, 84, 6, 7, "G"); path(c, 45, 85, 6, 7, "w"); tree(c, 13, 32, "round", 6); tree(c, 84, 34, "poplar")
  },
  (c) => {
    // the tower that wears a forest
    block(c, 27, 84, 40, 22, 54, WHITE, ROOF); windows(c, 31, 34, 6, 6, { w: 4, h: 5, dx: 6, dy: 8, seed: 11, lit: 0.4 })
    for (let j = 0; j < 6; j++) { const y = 40 + j * 8; c.hline(25, y, 44, "w"); c.hline(25, y + 1, 44, "t"); for (let i = 0; i < 6; i++) { const x = 26 + ((i * 8 + j * 5) % 42); c.circ(x, y - 2, 2, "j"); c.px(x - 1, y - 3, "l"); c.px(x, y - 3, "k") } }
    roofGarden(c, 30, 11, 34, 14, 5); tree(c, 38, 23, "round", 5); tree(c, 56, 24, "blossom", 5); door(c, 44, 84, 7, 7, "G")
    path(c, 44, 85, 7, 7, "w"); tree(c, 13, 50, "round", 7); tree(c, 12, 84, "blossom", 7); tree(c, 82, 88, "round", 7); cube(c, 74, 48, 13, 14, 10, CREAM, { garden: false }); bench(c, 10, 62); bed(c, 73, 56, 14, 10, "DKZ", 6)
  },
]

// ---- value 3: villas, palms, turquoise pools
const RICH = [
  (c) => {
    block(c, 12, 42, 50, 20, 12, WHITE, ROOF); c.rect(14, 32, 30, 8, "P"); glassWall(c, 14, 32, 30, 10, { mull: 5, lit: 0.5, seed: 3 }); roofGarden(c, 40, 14, 18, 13, 3); skylight(c, 20, 16, 10, 7); door(c, 50, 42, 6, 9, "J")
    block(c, 62, 46, 22, 16, 8, "FGH", ROOF, { bare: true }); windows(c, 65, 40, 2, 1, { w: 7, h: 4, dx: 9, lit: 1 })
    c.rect(12, 50, 50, 34, "7"); pool(c, 18, 56, 34, 20); duck(c, 24, 63); parasol(c, 57, 58, "Z"); parasol(c, 57, 72, "K"); palm3(c, [[74, 74], [84, 88], [66, 90]]); tree(c, 82, 28, "poplar"); bed(c, 68, 54, 16, 8, "DZ0", 2)
  },
  (c) => {
    villa(c, 10, 44, 34, "J"); villa(c, 52, 50, 34, "Z"); tennis(c, 54, 58, 32, 26); pool(c, 14, 56, 24, 14); duck(c, 22, 60); parasol(c, 44, 60, "D")
    tree(c, 48, 92, "poplar"); tree(c, 12, 90, "palm"); tree(c, 30, 90, "blossom", 6); flowers(c, 36, 78, 8, 10, "Z0w", 4)
  },
  (c) => {
    block(c, 10, 70, 76, 22, 34, WHITE, ROOF); glassWall(c, 14, 38, 68, 30, { step: 7, mull: 6, lit: 0.35, seed: 5, frame: "w" }); balconies(c, 14, 44, 30, 4, { rail: "K", dy: 7 }); balconies(c, 52, 44, 30, 4, { rail: "K", dy: 7, phase: 1 })
    pool(c, 16, 20, 30, 10); duck(c, 22, 23); parasol(c, 52, 21, "D"); parasol(c, 60, 27, "K"); roofGarden(c, 66, 18, 16, 14, 4); c.rect(44, 60, 8, 10, "J"); door(c, 45, 70, 6, 9, "1")
    c.rect(43, 71, 10, 21, "7"); tree(c, 18, 88, "palm"); tree(c, 34, 90, "palm"); tree(c, 64, 90, "palm"); tree(c, 80, 88, "palm"); flowers(c, 55, 82, 6, 8, "Z0", 2)
  },
  (c) => {
    // two golden towers with a pool on the bridge between them
    for (const [x, s] of [[12, 1], [58, 2]]) { block(c, x, 82, 26, 18, 56, "567", ROOF); glassWall(c, x + 2, 27, 22, 52, { step: 6, mull: 4, seed: s, lit: 0.35, frame: "K" }); c.hline(x, 26, 26, "K"); roofGarden(c, x + 3, 11, 20, 12, s) }
    c.shade([38, 54, 20, 28], 1); c.rect(36, 38, 24, 9, "@"); c.box(36, 38, 24, 9, "K"); c.rect(36, 47, 24, 6, "7"); c.hline(36, 52, 24, "5"); duck(c, 44, 41); windows(c, 39, 48, 5, 1, { w: 3, h: 3, dx: 4, lit: 1 })
    c.rect(42, 82, 12, 10, "7"); door(c, 22, 82, 6, 8, "J"); door(c, 68, 82, 6, 8, "J"); tree(c, 47, 78, "blossom", 6); tree(c, 8, 92, "bush"); tree(c, 88, 92, "bush")
  },
]
function palm3(c, list) { for (const [x, y] of list) tree(c, x, y, "palm") }
function villa(c, x, yb, w, k) { block(c, x, yb, w, 20, 13, WHITE, ROOF); glassWall(c, x + 12, yb - 11, w - 14, 11, { mull: 5, lit: 0.5, seed: x, frame: k }); skylight(c, x + 5, yb - 27, 8, 6); roofGarden(c, x + 18, yb - 30, w - 22, 13, x); door(c, x + 4, yb, 5, 9, k) }

// ---- the empty lot, hospital and church
function houseSign(c, x, y) { c.poly([x - 11, y, x, y - 11, x + 11, y], "w"); c.rect(x - 8, y - 1, 16, 11, "w"); c.rect(x - 2, y + 3, 5, 7, "j"); c.rect(x - 6, y + 2, 3, 3, "j"); c.rect(x + 4, y + 2, 3, 3, "j"); c.rect(x + 5, y - 10, 3, 5, "w") }
function emptyHome(c) {
  lot(c, 3, "home", 1, 9); board(c, 31, 66, TREE.slice(1), houseSign)
  for (const [x, y] of [[14, 16], [80, 16], [14, 82], [80, 82]]) { c.vline(x, y - 4, 7, "3"); c.rect(x - 1, y - 5, 3, 2, "D") }
  c.dither(16, 14, 64, 1, "f", "w", 0.5); c.dither(16, 80, 64, 1, "f", "w", 0.5); tree(c, 18, 60, "bush"); tree(c, 76, 56, "bush"); for (let i = 0; i < 3; i++) c.rect(66 + i * 2, 74 - i * 2, 14 - i * 4, 2, i % 2 ? "G" : "F")
}
function hospital(c) {
  lot(c, 3, "green"); path(c, 40, 74, 16, 18, "w")
  block(c, 10, 62, 34, 24, 26, WHITE, ROOF); block(c, 52, 62, 34, 24, 26, WHITE, ROOF); block(c, 32, 74, 32, 26, 34, WHITE, ROOF)
  windows(c, 13, 40, 3, 3, { w: 4, h: 4, dx: 6, seed: 3, lit: 0.5 }); windows(c, 67, 40, 3, 3, { w: 4, h: 4, dx: 6, seed: 5, lit: 0.5 })
  for (const x of [10, 52]) c.rect(x, 60, x === 10 ? 22 : 34, 2, "D"); glassWall(c, 35, 60, 26, 8, { lit: 0.7 }); awning(c, 38, 66, 20, "D", "w", 3); door(c, 45, 74, 7, 5, "O")
  // a heart says what the house is for
  heart(c, 47, 48, "D"); helipad(c, 47, 26, 10); ac(c, 14, 18); ac(c, 22, 22); solar(c, 68, 17, 3, 4, 8); tree(c, 14, 88, "round", 6); tree(c, 82, 88, "round", 6); bench(c, 22, 82); flowers(c, 62, 82, 12, 8, "DKw", 3)
}
function heart(c, x, y, k) { c.circ(x - 3, y, 3.5, k); c.circ(x + 4, y, 3.5, k); c.poly([x - 7, y + 1, x + 8, y + 1, x + 0.5, y + 9], k); c.px(x - 4, y - 2, "E"); c.px(x - 5, y - 1, "E") }
function church(c) {
  lot(c, 3, "green"); path(c, 41, 76, 12, 16)
  gableFront(c, 30, 78, 34, 38, 22, CREAM, "NOP", { rise: 13 })
  for (const x of [34, 54]) { c.rect(x, 62, 6, 10, "V"); c.rect(x + 1, 61, 4, 1, "V"); c.rect(x + 1, 63, 2, 4, "K"); c.rect(x + 3, 67, 2, 4, "Z") }
  block(c, 39, 80, 16, 14, 36, CREAM, CREAM, { flat: true }); standing(c, 47, 38, 10, () => { c.poly([37, 38, 47, 8, 57, 38], "O"); c.poly([37, 38, 47, 8, 47, 38], "P"); c.vline(46, 1, 9, "K"); c.vline(47, 1, 9, "J"); c.rect(43, 3, 8, 2, "K") })
  c.circ(46.5, 49, 4, "w"); c.vline(46, 46, 4, "B"); c.hline(46, 49, 3, "B"); c.rect(43, 57, 8, 6, "1"); c.rect(45, 58, 4, 4, "K"); door(c, 43, 80, 8, 11, "2")
  tree(c, 14, 48, "poplar"); tree(c, 82, 48, "poplar"); tree(c, 16, 88, "blossom", 7); tree(c, 80, 88, "blossom", 7); flowers(c, 28, 84, 10, 6, "wZK", 2); flowers(c, 58, 84, 10, 6, "wZK", 3)
}
const VALUES = [POOR, PLAIN, FINE, RICH]
sprite("r_empty", { w: L3, h: L3 }, (c) => emptyHome(c))
VALUES.forEach((list, v) => list.forEach((draw, d) => sprite(`r_${v}${d}`, { w: L3, h: L3 }, (c) => { lot(c, 3, "home", v, 1 + v * 4 + d); draw(c) })))
sprite("r_hospital", { w: L3, h: L3 }, (c) => hospital(c))
sprite("r_church", { w: L3, h: L3 }, (c) => church(c))
sheet("res_zones", ["r_empty", ...VALUES.flatMap((l, v) => l.map((_, d) => `r_${v}${d}`)), "r_hospital", "r_church"], { cols: 1, pad: 0 })

// ---- the single houses of the first settlers: three for each value, on open ground of their own
function house(c, v, n) {
  const g = [["n", "o"], ["f", "g"], ["b", "c"], ["c", "d"]][v]
  c.rect(0, 0, T, T, "f"); c.rect(1, 1, 30, 30, g[0]); for (const [x, y] of [[5, 27], [24, 25], [4, 8]]) c.hline(x, y, 3, g[1])
  if (v === 0) {
    if (n === 0) { block(c, 5, 24, 20, 8, 7, WHITE, ROOF, { flat: true }); c.rect(6, 21, 18, 1, "P"); door(c, 14, 24, 3, 6, "2"); windows(c, 7, 18, 1, 1, { w: 4, h: 3, lit: 1 }); dish(c, 22, 12); laundry(c, 5, 26, 14) }
    if (n === 1) { gable(c, 6, 25, 18, 10, 8, "234", "tuv"); door(c, 13, 25, 4, 6, "1"); windows(c, 8, 19, 1, 1, { w: 3, h: 3, lit: 1 }); c.rect(9, 11, 5, 3, "G"); c.circ(27, 27, 2, "B"); c.px(27, 27, "u") }
    if (n === 2) { gableFront(c, 8, 25, 15, 11, 8, TERRA, "234", { rise: 5 }); door(c, 13, 25, 4, 6, "1"); vegetables(c, 24, 18, 6, 9); c.rect(10, 20, 2, 3, "L") }
  } else if (v === 1) {
    cottageSmall(c, n === 1 ? 7 : 6, 25, 19, [CREAM, RED, "NOP"][n], [TERRA, "123", TERRA][n]); if (n === 0) tree(c, 27, 30, "bush"); if (n === 1) flowers(c, 6, 26, 8, 4, "DKZ", 3, 0.5); if (n === 2) tree(c, 28, 15, "bush")
  } else if (v === 2) {
    block(c, 5, 25, 21, 12, 9, n === 1 ? "FGH" : WHITE, ROOF); c.rect(6, 17, 7, 8, "3"); c.vline(8, 17, 8, "2"); c.vline(11, 17, 8, "2"); windows(c, 15, 18, 1, 1, { w: 9, h: 5, lit: 1 }); door(c, 7, 25, 4, 6, "D")
    if (n === 0) solar(c, 8, 6, 2, 6, 6); if (n === 1) roofGarden(c, 8, 6, 15, 7, 3); if (n === 2) { solar(c, 7, 6, 1, 6, 6); roofGarden(c, 15, 6, 9, 7, 2) } tree(c, 28, 30, "bush")
  } else {
    block(c, 4, 17, 24, 8, 7, WHITE, ROOF); glassWall(c, 6, 11, 14, 6, { mull: 4, lit: 0.6, seed: n + 2 }); door(c, 22, 17, 4, 6, "J")
    pool(c, 5, 21, n === 1 ? 9 : 13, 7); if (n === 0) duck(c, 9, 22); if (n === 1) parasol(c, 19, 24, "Z"); if (n === 2) parasol(c, 23, 25, "K"); if (n !== 2) tree(c, 27, 31, n ? "palm" : "bush")
  }
}
function cottageSmall(c, x, yb, w, wall, roof) { gable(c, x, yb, w, 11, 8, wall, roof); door(c, x + 8, yb, 4, 6, "1"); windows(c, x + 2, yb - 6, 1, 1, { w: 4, h: 4, lit: 1 }); windows(c, x + w - 5, yb - 6, 1, 1, { w: 3, h: 4, lit: 0 }); c.rect(x + w - 5, yb - 22, 3, 5, "2") }
for (let i = 0; i < 12; i++) sprite("r_house" + i, { w: T, h: T }, (c) => house(c, Math.floor(i / 3), i % 3))
sheet("res_houses", Array.from({ length: 12 }, (_, i) => "r_house" + i), { cols: 1, pad: 0 })
