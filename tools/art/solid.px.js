// Things that turn: airplane, ship, bus, monster. Each is one small solid model, seen from the same place as the buildings
// (what is `z` high moves up by `z`) and lit from the upper left, so that every heading has the same projection and light.
//
// A model is a function (f, r, z) => ramp, key or null: f forward, r to the right, z up, in pixels from the middle of the
// thing on the ground. A ramp is shaded (top light, front middle, right side dark), a single key stays as it is.
if (typeof T === "undefined") include("kit.px.js")

const HEADINGS = [0, 45, 90, 135, 180, 225, 270, 315]
/** Draws a model that points to `angle` (degrees clockwise from north) with its middle on the ground at (cx, cy). */
function solid(c, cx, cy, angle, height, model, o = {}) {
  const a = (angle * Math.PI) / 180, sin = Math.sin(a), cos = Math.cos(a), s = o.scale ?? 1, low = o.low ?? 0
  const at = (x, y, z) => model((x * sin - y * cos) / s, (x * cos + y * sin) / s, z / s)
  const reach = o.reach ?? 48, seen = new Map()
  for (let sy = -reach - height; sy <= reach; sy++) for (let sx = -reach; sx <= reach; sx++) {
    const x = sx + 0.5
    for (let z = Math.ceil(height * s); z >= low; z--) {
      const y = sy + z + 0.5, part = at(x, y, z)
      if (!part) continue
      let key = part
      if (part.length > 1) {
        const top = !at(x, y, z + 1), left = !at(x - 1, y, z), right = !at(x + 1, y, z)
        const last = part.length - 1
        const tone = top ? (right && !left ? last - 1 : last) : left ? last - 1 : right ? 0 : Math.max(0, last - 2)
        key = part[Math.max(0, Math.min(last, tone))]
      }
      seen.set(sx + "," + sy, key); c.px(cx + sx, cy + sy, key)
      break
    }
  }
  // a thin dark line keeps the thing apart from any ground
  if (o.line !== false) for (const place of seen.keys()) { const [x, y] = place.split(",").map(Number); for (const [dx, dy] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) if (!seen.has(x + dx + "," + (y + dy))) c.px(cx + x + dx, cy + y + dy, o.line ?? "B") }
  return (x, y) => seen.get(x - cx + "," + (y - cy))
}
/** A veil of light over what `below` tells about the thing under it, or over the open air: a rotor that turns fast. */
function veil(c, x, y, below, strength) {
  const key = below(x, y)
  if (!key) { c.px(x, y, "#f4f8ff" + Math.round(strength * 255).toString(16).padStart(2, "0")); return }
  const part = (i) => Math.round(parseInt(COLORS[key].slice(i, i + 2), 16) * (1 - strength) + 250 * strength).toString(16).padStart(2, "0")
  c.px(x, y, "#" + part(1) + part(3) + part(5))
}
const inBox = (f, r, z, f1, f2, r1, r2, z1, z2) => f >= f1 && f < f2 && r >= r1 && r < r2 && z >= z1 && z < z2
const inBall = (f, r, z, cf, cr, cz, a, b, h) => ((f - cf) / a) ** 2 + ((r - cr) / b) ** 2 + ((z - cz) / h) ** 2 < 1

/** An airliner in the colors of the city; `z` 0 is the belly. */
function airliner(f, r, z) {
  const s = Math.abs(r)
  if (s < 1.4 && f < -20 && f > -32 && z >= 8 && z < 22 && f < -20 - (z - 8) * 0.55) return z > 13 ? "CDE" : "vww"
  if (f > -33 && f < 37) { const nose = f > 26 ? Math.sqrt(Math.max(0, 1 - ((f - 26) / 11) ** 2)) : f < -18 ? 1 - ((-18 - f) / 15) * 0.65 : 1, w = 5.6 * nose; if ((s / w) ** 2 + ((z - 5.5) / (w * 0.95)) ** 2 < 1) return f > 29 && f < 33 && z > 6 ? "N" : s > w * 0.62 && z > 4.5 && z < 7 && f < 26 && f > -22 && Math.floor(f + 40) % 4 < 2 ? "O" : "uvww" }
  if (s < 38 && z >= 4 && z < 6 && f < 11 - s * 0.55 && f > -5 - s * 0.32) return s > 32 ? "CDE" : "uvw"
  if (s < 14 && z >= 7 && z < 9 && f < -22 - s * 0.4 && f > -31 - s * 0.15) return "CDE"
  if (inBall(f, s, z, 6, 15, 1.5, 6, 2.9, 2.9)) return f > 9 ? "x" : "NOP"
  return null
}
function helicopter(f, r, z) {
  const s = Math.abs(r)
  if (inBall(f, r, z, 3, 0, 9, 13, 7, 7)) return f > 7 && z > 7 ? (z > 12 ? "P" : "NOPQ") : z < 5.5 ? "CDE" : "IJKK"
  if (f < -6 && f > -25 && s < 2.6 - (-6 - f) * 0.05 && z > 9 && z < 13) return "IJKK"
  if (f < -21 && f > -27 && s < 1.2 && z > 9 && z < 19) return "CDE"
  if (s > 5 && s < 7 && z >= 0 && z < 1.6 && f > -8 && f < 13) return "xyz"
  if (s > 5 && s < 6.5 && z < 5 && (Math.abs(f - 7) < 1 || Math.abs(f + 3) < 1)) return "xyz"
  if (Math.abs(f - 1) < 1.6 && s < 1.6 && z > 14 && z < 19) return "xyz"
  return null
}
const CARGO = ["CDE", "NOP", "IJK", "UVX", "FGH", "jkl"]
function freighter(f, r, z) {
  const s = Math.abs(r), half = f > 20 ? 10.5 * Math.sqrt(Math.max(0, 1 - ((f - 20) / 23) ** 2)) : f < -34 ? 10.5 - (-34 - f) * 0.5 : 10.5
  if (f > -40 && f < 43 && s < half && z < 8) return z < 3 ? "CDE" : z > 6 && s > half - 1.6 ? "w" : "xyzA"
  if (f > -10 && f < 27 && s < 7.5 && z < 19) { const col = Math.floor((f + 10) / 9.3), gap = (f + 10) % 9.3 > 8.3, lane = r < 0 ? 0 : 1, tall = 13 + ((col * 2 + lane * 3) % 3) * 3; if (!gap && Math.abs(r) > 0.4 && z < tall) return CARGO[(col * 5 + lane * 2 + (z > 13 ? 1 : 0)) % 6] }
  if (inBox(f, r, z, -33, -17, -8, 8, 8, 21)) return z > 16 && z < 19 && f > -31 ? "O" : z > 11 && z < 13 && Math.floor(f + r + 80) % 4 < 2 ? "O" : "uvww"
  if (inBall(f, r, 0, -28, 0, 0, 3.4, 3.4, 9) && z >= 20 && z < 28) return z > 25 ? "x" : "CDE"
  return null
}
function tram(f, r, z) {
  const s = Math.abs(r), end = Math.max(0, Math.abs(f) - 17), half = 7 - end * 0.35
  if (Math.abs(f) > 23 || s >= half) return null
  if (z < 2) return Math.abs(Math.abs(f) - 12) < 6 ? "x" : null
  if (z < 14) { if (Math.abs(f) < 1 && s > 5) return "xyz"; return z > 7 && z < 11 && (Math.abs(f) > 20 || Math.floor(f + 60) % 6 < 5) ? "NOP" : z < 6 ? "CDE" : "vww" }
  if (z < 16 && s < 3 && ((f > 6 && f < 15) || (f < -6 && f > -15))) return "tuv"
  return null
}
function bus(f, r, z) {
  const s = Math.abs(r)
  if (Math.abs(f) > 21 || s >= 6.6) return null
  if (z < 3) return Math.abs(Math.abs(f) - 13) < 4 ? "x" : z > 1 ? "IJK" : null
  if (z < 14) return z > 7 && z < 12 && (Math.abs(f) > 19 || Math.floor(f + 60) % 7 < 6) ? "NOP" : z > 4 && z < 6 ? "O" : "IJKK"
  if (z < 16 && s < 3.4 && f > -13 && f < -3) return "uvw"
  if (z < 15 && s < 2.4 && f > 5 && f < 11) return "NOP"
  return null
}
/** The monster walks on two legs and swings its arms; `step` is -1, 0 or 1. */
const monster = (step) => (f, r, z) => {
  const s = Math.abs(r), side = r < 0 ? -1 : 1, skin = "ijkl"
  // eyes, mouth and nose of the big head
  if (inBall(f, s, z, 15, 5.5, 45, 4, 3.6, 4)) return f > 17.2 && z > 43 && z < 47.5 && s > 4.4 && s < 7 ? "B" : "W"
  if (f > 12 && z > 34 && z < 37 && s < 7 && inBall(f, r, z, 15, 0, 37, 12, 9, 7)) return z < 35.4 ? "D" : Math.floor(r + 20) % 3 ? "W" : "D"
  if (inBall(f, r, z, 15, 0, 38, 11, 9, 7) || inBall(f, r, z, 8, 0, 42, 10, 9.5, 8.5)) return skin
  if (inBall(f, r, z, 0, 0, 21, 13, 12.5, 17)) return f > 5.5 && s < 8 ? (Math.floor(z) % 5 ? "567" : "5") : skin
  // spikes from the head down to the tail
  const back = f < 4 && f > -36 ? (f > -12 ? 34 + f * 0.9 : 17 + (f + 12) * 0.35) : -99
  if (s < 1.7 && z > back - 2 && z < back + 7 - ((Math.abs(f) * 1.0) % 7)) return "FGH"
  if (inBall(f, r - step * ((-8 - f) * 0.22), z, -18, 0, 9 + (f + 18) * 0.2, 21, 7.5 + (f + 18) * 0.2, 8 + (f + 18) * 0.2)) return skin
  const stride = side * step * 6
  if (inBall(f, s, z, stride + 1, 8, 7, 7, 5.5, 10)) return skin
  if (inBall(f, s, z, stride + 6, 8, 2, 7, 5.5, 4)) return f > stride + 10.5 && Math.floor(s) % 3 ? "W" : skin
  if (inBall(f, s, z, 12 - stride * 0.5, 12, 26 - (f - 8) * 0.4, 8, 3.2, 3.4)) return f > 17 - stride * 0.5 ? "W" : skin
  return null
}
