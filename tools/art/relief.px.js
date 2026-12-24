// Tells tools/relief.py what stands up in a picture, from which it computes the height pictures (docs/ART_DIRECTION.md,
// "The height pictures"). Each sprite prints one line of JSON: the bodies in it, each with its shape and the numbers it was
// drawn with, and for every pixel the body it belongs to. Nothing here changes a picture.
//
// A pixel belongs to the last body that painted it. What is painted outside of any body (windows, gates, a sign on a wall)
// lies flat on what is there already, so it leaves the body of the pixel as it is.
const paintSprite = sprite
sprite = (name, size, draw) => {
  if (typeof draw === "function") { paintSprite(name, size, (c) => recorded(name, size, c, draw)); return }
  // a part of another sprite: its heights are cut from the heights of that one
  const [whole, x, y] = draw.args
  console.log("relief " + JSON.stringify({ sprite: name, w: size.w, h: size.h, part: [whole, x, y] }))
  paintSprite(name, size, draw)
}
const paintSheet = sheet
sheet = (name, cells, o) => { console.log("relief " + JSON.stringify({ sheet: name, cells })); paintSheet(name, cells, o) }

function recorded(name, { w, h }, c, draw) {
  const plot = c.plot.bind(c), shade = c.shade.bind(c)
  // 0 for the ground, else the number of the body, counted from 1; the shade that is painted has its own layer
  const r = { bodies: [], owner: new Array(w * h).fill(0), shade: new Array(w * h).fill(0), body: 0, shading: false }
  r.ownerAt = (x, y) => { x = Math.floor(x); y = Math.floor(y); return x >= 0 && y >= 0 && x < w && y < h ? r.owner[y * w + x] : 0 }
  c.relief = r
  c.plot = (x, y, k) => {
    const done = plot(x, y, k), at = Math.floor(y) * w + Math.floor(x)
    if (done) { r.shade[at] = r.shading ? 1 : 0; if (!r.shading && r.body) r.owner[at] = r.body }
    return done
  }
  c.shade = (...a) => { r.shading = true; shade(...a); r.shading = false }
  draw(c)
  console.log("relief " + JSON.stringify({ sprite: name, w, h, bodies: r.bodies, owner: runs(r.owner), shade: runs(r.shade) }))
}
/** A list as pairs of a value and how often it follows. */
function runs(list) { const out = []; for (const v of list) { if (out.length && out[out.length - 2] === v) out[out.length - 1]++; else out.push(v, 1) } return out }

/**
 * Draws a body of a `shape` of tools/relief.py with its `numbers`; it stands where `foot` lies, on the ground or on the
 * body already painted there. What a body draws within itself is a part of it.
 */
function raised(c, shape, numbers, [x, y], draw) {
  const r = c.relief
  if (!r || r.body) return draw()
  r.bodies.push({ shape, numbers, foot: [Math.floor(x), Math.floor(y)], on: r.ownerAt(x, y) })
  r.body = r.bodies.length
  try { return draw() } finally { r.body = 0 }
}
/** What `draw` paints lies flat, as the woods do, which sway in the wind, even within a body. */
function flat(c, draw) {
  const r = c.relief
  if (!r) return draw()
  const body = r.body
  c.relief = null
  r.body = 0
  try { draw() } finally { c.relief = r; r.body = body }
}
/** An upright thing with its foot on the line yb, as deep as `depth`. */
function standing(c, cx, yb, depth, draw) { raised(c, "upright", [yb, depth], [cx, yb - 1], draw) }

/** The function `draw` as one that also tells its body; `bodyOf` gives [shape, numbers, foot] for the same arguments. */
function body(draw, bodyOf) { return (c, ...a) => { const [shape, numbers, foot] = bodyOf(...a); return raised(c, shape, numbers, foot, () => draw(c, ...a)) } }
/** The same for a thing drawn as (c, cx, yb, …) that stands upright. */
function upright(draw, depth) { return body(draw, (cx, yb) => ["upright", [yb, depth], [cx, yb - 1]]) }
