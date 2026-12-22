// The palette of the modern set by role. No other art file states a color (docs/ART_DIRECTION.md).
// Every string is a ramp from dark to light; `shade` and `light` step along it.
const COLORS = {
  // lush lawn of parks and rich lots, the meadow of open land, trees
  a: "#4f9440", b: "#68b04a", c: "#83c757", d: "#a5dc74",
  e: "#8fb35a", f: "#aacb6c", g: "#bbd77e", h: "#d3e79c",
  i: "#1d5438", j: "#2c7a45", k: "#43a04f", l: "#74c763",
  // sand and trodden ground
  m: "#a98a5c", n: "#c9a874", o: "#dcc18d",
  // water: the only thing that is blue, because the shaders find water by its color
  p: "#2a6fba", q: "#3b92dc", r: "#62b2ee", s: "#a6d6fa",
  // stone and paving, asphalt, the deepest tone
  t: "#6c6876", u: "#928d98", v: "#b3aeb0", w: "#c9c5bf",
  x: "#33364a", y: "#484d61", z: "#626880", A: "#868da2",
  B: "#22223a",
  // only these shine at night: white marks, lamp light, warm lamp light
  W: "#fffaf0", L: "#ffe88f", M: "#ffd05a",
  // accents: red, terracotta, yellow, teal glass, blue, violet, pink
  C: "#98304a", D: "#d8484c", E: "#f47a62",
  F: "#a34e36", G: "#d6733f", H: "#f0a05e",
  I: "#a87322", J: "#dca032", K: "#f0bf48",
  N: "#1d5560", O: "#2e8890", P: "#54b8b2", Q: "#92dacb",
  R: "#2a4490", S: "#4870c4", T: "#7ea6e0",
  U: "#583c80", V: "#8a62b6", X: "#b994dc",
  Y: "#b5487e", Z: "#e67aa2", 0: "#f5aac0",
  // brick and wood, plaster
  1: "#5c3a40", 2: "#8a5348", 3: "#b17858", 4: "#cf9f76",
  5: "#a98f78", 6: "#c8b094", 7: "#d8c5a6",
  // swimming pools (greener than the sea, so that no shader takes them for it), toxic green
  "!": "#38a89c", "@": "#6cdcc6", "+": "#6f9a1e", "*": "#b4dc28",
  // flames, read as burning by the night tint: full red, hardly any blue
  8: "#f0401c", 9: "#ff961e", "$": "#ffdc20",
}
pal(COLORS)
ramps(
  "abcd", "efgh", "ijkl", "mno", "pqrs", "tuvw", "xyzA", "CDE", "FGH", "IJK", "NOPQ", "RST", "UVX", "YZ0",
  "1234", "567", "!@", "+*", "89$",
)
const LAWN = "abcd", LAND = "efgh", TREE = "ijkl", SAND = "mno", WATER = "pqrs", STONE = "tuvw", ASPHALT = "xyzA"
const RED = "CDE", TERRA = "FGH", YELLOW = "IJK", GLASS = "NOPQ", BLUE = "RST", VIOLET = "UVX", PINK = "YZ0"
const BRICK = "123", WOOD = "234", CREAM = "567", CONCRETE = "tuv", WHITE = "vww", ROOF = "uvw", DARK = "xyz"
