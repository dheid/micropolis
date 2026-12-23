package micropolisj.presentation.compose.light

import micropolisj.presentation.compose.map.DRAWN_GROUND

/**
 * How a shader reads the light map, to be put in front of the code of a shader that uses it: the
 * child `lights` is the picture of `LightPicture` (one pixel per tile, the premultiplied color of
 * its light, filtered linearly), and `lightAt(here)` is the light at a place in tiles. The light is
 * widened a little: the picture counts `centerShare` once and the rest from eight points `spread`
 * tiles around the place, so that a lamp lights its neighbors softly and the light has no hard
 * edge. Used by the light of the night and by its reflection in the water.
 */
internal const val LIGHT_SAMPLING =
  """
  uniform shader lights;
  uniform float spread;
  uniform float centerShare;

  half3 lightPair(float2 here, float2 step) {
    return lights.eval(here + step).rgb + lights.eval(here - step).rgb;
  }

  half3 lightAt(float2 here) {
    float diagonal = spread * 0.70710678;
    half3 around = lightPair(here, float2(spread, 0.0)) + lightPair(here, float2(0.0, spread))
      + lightPair(here, float2(diagonal, diagonal)) + lightPair(here, float2(diagonal, -diagonal));
    return lights.eval(here).rgb * half(centerShare) + around * half((1.0 - centerShare) / 8.0);
  }
  """

/**
 * The light of lamps and floodlights over the night: for every pixel of the map (16 to a tile) it
 * adds the light of [LIGHT_SAMPLING], `level` of it (0 by day, 1 at night) and `intensity` of what
 * it would be on the full range. The light is added, so it never darkens a pixel.
 */
internal const val NIGHT_LIGHT_SHADER =
  LIGHT_SAMPLING +
    """
  uniform float level;
  uniform float intensity;

  half4 main(float2 position) {
    half3 light = lightAt(position / 16.0) * half(level * intensity);
    return half4(light, max(light.r, max(light.g, light.b)));
  }
  """

/**
 * The lights of the night mirrored in the water: for a pixel of water (the child `water`, one pixel
 * per tile, the alpha 1 on water and half of it on a shore, filtered linearly) it looks up the
 * screen from the pixel at six places over `reach` tiles into the light picture `lights` (the same
 * as [LIGHT_SAMPLING] reads, filtered linearly), each shifted sideways by a wave of `waver` tiles
 * that has come `phase` far, and adds what it finds with the six `weights`, `level` of it and
 * `intensity` of what it would be on the full range. A light so mirrors downward on the screen, and
 * the light is added, so it never darkens a pixel; the mirrored light is as strong as the water of
 * the pixel. Land away from water, and pixels beyond the reach of any light, get nothing.
 */
internal const val WATER_MIRROR_SHADER =
  """
  uniform shader lights;
  uniform shader water;
  uniform float weights[6];
  uniform float reach;
  uniform float waver;
  uniform float phase;
  uniform float level;
  uniform float intensity;

  // the waves bend the look one full turn over about a tile and a quarter
  const float RIPPLES_PER_TILE = 5.0;

  half4 main(float2 position) {
    float2 here = position / 16.0;
    half wet = water.eval(here).a;
    if (wet == 0.0) {
      return half4(0.0);
    }
    half3 mirrored = half3(0.0);
    for (int step = 0; step < 6; step++) {
      float y = here.y - reach * (float(step) + 1.0) / 6.0;
      float x = here.x + waver * sin(phase + y * RIPPLES_PER_TILE);
      mirrored += lights.eval(float2(x, y)).rgb * half(weights[step]);
    }
    half3 light = mirrored * half(level * intensity) * wet;
    return half4(light, max(light.r, max(light.g, light.b)));
  }
  """

/**
 * The shadows that tall buildings throw onto their neighbors: for a pixel of the map (16 to a tile)
 * it walks `STEPS` steps of `stepTiles` toward the sun (the direction `sun`, a unit vector on the
 * screen) over the picture of the heights, one pixel per tile with the height as its alpha. A tile
 * on the way shades the pixel if it is higher than the tile of the pixel itself by more than the
 * distance allows, where a height difference of the full 255 casts a shadow `fullLength` tiles
 * long; the end of a shadow fades over `soft` tiles. The result is black, `shade` strong at most.
 * The child `ground` gives each tile its own height, `raised` blends the heights of neighbors so
 * that a shadow has no stair-stepped edge. The pixels on a roof are not shaded by their own
 * building, as nothing there is higher than the pixel itself.
 */
internal const val BUILDING_SHADOW_SHADER =
  """
  uniform shader ground;
  uniform shader raised;
  uniform float2 sun;
  uniform float stepTiles;
  uniform float fullLength;
  uniform float soft;
  uniform float shade;

  // the same as BuildingShadow.STEPS, which a test checks, because a loop needs a constant bound
  const int STEPS = 6;

  half4 main(float2 position) {
    float2 here = position / 16.0;
    float own = ground.eval(here).a;
    float covered = 0.0;
    for (int step = 1; step <= STEPS; step++) {
      // the middle of the step, so that a low house reaches its next tile too
      float distance = (float(step) - 0.5) * stepTiles;
      float length = (raised.eval(here + sun * distance).a - own) * fullLength;
      covered = max(covered, clamp((length - distance) / soft, 0.0, 1.0));
    }
    return half4(0.0, 0.0, 0.0, half(covered * shade));
  }
  """

/**
 * The contact shadows: a narrow soft shade at the foot of everything that stands up and along the
 * water's edge, for a pixel of the tile pictures. The foot of a building is square, so it is
 * decided by tiles: it compares the tile of the pixel with the eight around it, by the heights of
 * the child `ground` (one pixel per tile, the height as alpha), and shades the pixel by how much
 * higher a neighbor is, `fullAt` of the height giving the full `maxShade`, and by how close the
 * border of that neighbor is, fading smoothly over `reach` tiles. Heights up to `flatUpTo` (woods)
 * count as flat, because the edge of woods is ragged and bent, not the border of their tiles. Only
 * the lower side is shaded, so a pixel on a tall building stays as it is.
 *
 * The edge of the water is round and bent as well, so it is decided by pixels (`DRAWN_GROUND`): a
 * pixel that is not water is shaded by `shoreShade`, fading smoothly over `reach` tiles, by how
 * near the nearest pixel of water is, looked for on rings around it where the map draws water. A
 * pixel of water is never shaded.
 *
 * The child `shadow` is the building shadow that is drawn with it (`shadowOn` is 1 if it is), and
 * the result is the greater of the two, so that the two never add up to a black street. The result
 * is black with the shade as alpha.
 */
internal const val CONTACT_SHADE_SHADER =
  DRAWN_GROUND +
    """
  uniform shader ground;
  uniform shader shadow;
  uniform float reach;
  uniform float maxShade;
  uniform float fullAt;
  uniform float flatUpTo;
  uniform float shoreShade;
  uniform float shadowOn;

  // the shade of the foot of the buildings around the tile `cell`, for the place `inside` it
  float footShade(float2 cell, float2 inside) {
    float own = ground.eval(cell + 0.5).a;
    float darkest = 0.0;
    for (int dy = -1; dy <= 1; dy++) {
      for (int dx = -1; dx <= 1; dx++) {
        if (dx == 0 && dy == 0) {
          continue;
        }
        float neighborHeight = ground.eval(cell + float2(float(dx), float(dy)) + 0.5).a;
        float lift = (neighborHeight > flatUpTo ? neighborHeight : 0.0) - own;
        // the distance to the border of that neighbor, which is none along the axis it shares
        float gapX = dx < 0 ? inside.x : (dx > 0 ? 1.0 - inside.x : 0.0);
        float gapY = dy < 0 ? inside.y : (dy > 0 ? 1.0 - inside.y : 0.0);
        float close = 1.0 - clamp(length(float2(gapX, gapY)) / reach, 0.0, 1.0);
        float shade = clamp(lift / fullAt, 0.0, 1.0) * maxShade;
        darkest = max(darkest, shade * smoothstep(0.0, 1.0, close));
      }
    }
    return darkest;
  }

  // whether water or a shore is within a tile of the pixel, so that every other pixel need not look
  bool nearWater(float2 pixel) {
    float2 tile = floor(clamp(pixel, float2(0.0), mapSize - 1.0) / tileSize);
    for (int dy = -1; dy <= 1; dy++) {
      for (int dx = -1; dx <= 1; dx++) {
        float surface = mod(
          floor(numbers.eval(tile + float2(float(dx), float(dy)) + 0.5).b * 255.0 + 0.5), 8.0);
        if (surface == 1.0 || surface == 2.0 || surface == 4.0) {
          return true;
        }
      }
    }
    return false;
  }

  // the shade of the pixel from the water the map draws: the nearest pixel of water found on four
  // rings of eight points within `reach` tiles
  float edgeShade(float2 pixel) {
    if (!nearWater(pixel) || drawnWet(pixel)) {
      return 0.0;
    }
    float far = reach * tileSize;
    for (int ring = 1; ring <= 4; ring++) {
      float radius = far * float(ring) / 5.0;
      for (int point = 0; point < 8; point++) {
        float angle = float(point) * 0.78539816;
        float2 offset = floor(float2(cos(angle), sin(angle)) * radius + 0.5);
        if (drawnWet(pixel + offset)) {
          return shoreShade * smoothstep(0.0, 1.0, 1.0 - radius / far);
        }
      }
    }
    return 0.0;
  }

  half4 main(float2 position) {
    float2 here = position / tileSize;
    float2 cell = floor(here);
    float darkest = max(footShade(cell, here - cell), edgeShade(floor(position)));
    return half4(0.0, 0.0, 0.0, half(max(darkest, shadow.eval(position).a * shadowOn)));
  }
  """

/**
 * The noise of the clouds, to be put in front of a shader that makes clouds: `valueNoise(at,
 * period)` is value noise that repeats after `period` cells, so that the field comes round without
 * a jump. The cloud shadows and the clouds high up share it, so that both show the same field.
 */
internal const val CLOUD_NOISE =
  """
  // the lattice repeats after `cells` cells, so that the field comes round without a jump
  float lattice(float2 corner, float period) {
    float2 wrapped = mod(corner, period);
    return fract(sin(dot(wrapped, float2(127.1, 311.7))) * 43758.5453);
  }

  float valueNoise(float2 at, float period) {
    float2 corner = floor(at);
    float2 inside = fract(at);
    float2 eased = inside * inside * (3.0 - 2.0 * inside);
    float lower = mix(lattice(corner, period), lattice(corner + float2(1.0, 0.0), period), eased.x);
    float upper = mix(lattice(corner + float2(0.0, 1.0), period),
      lattice(corner + float2(1.0, 1.0), period), eased.x);
    return mix(lower, upper, eased.y);
  }
  """

/**
 * The shadows of clouds that drift over the map: for every pixel of the map (16 to a tile) it makes
 * the density of the clouds from two octaves of value noise over the place in tiles minus `offset`
 * (so the field moves with the wind), `cell` tiles for a cell of the coarse octave and half that
 * for the fine one, repeating after `cells` cells of the coarse octave. The density is smoothed
 * from `coverFrom` to `coverTo` into soft-edged patches and returned as black with the alpha
 * `maxShade * level`, so it only darkens. The pattern depends on the place on the map and `offset`
 * only, so it does not swim when the map scrolls.
 */
internal const val CLOUD_SHADOW_SHADER =
  CLOUD_NOISE +
    """
  uniform float2 offset;
  uniform float cell;
  uniform float cells;
  uniform float coverFrom;
  uniform float coverTo;
  uniform float maxShade;
  uniform float level;

  half4 main(float2 position) {
    float2 tiles = position / 16.0 - offset;
    float coarse = valueNoise(tiles / cell, cells);
    float fine = valueNoise(tiles / (cell * 0.5), cells * 2.0);
    float density = smoothstep(coverFrom, coverTo, 0.65 * coarse + 0.35 * fine);
    return half4(0.0, 0.0, 0.0, half(maxShade * level * density));
  }
  """

/**
 * The haze and the clouds high above the city, seen when the map is zoomed far out: for every pixel
 * of the map (16 to a tile) an even haze of `haze` plus clouds of [CLOUD_NOISE] over the place in
 * tiles minus `offset` (the wind and the parallax of the scroll), the same field as the cloud
 * shadows. The density is smoothed from `coverFrom` to `coverTo` into soft-edged clouds of at most
 * `cloudOpacity`; around `pointer` (when `hasPointer` is 1) haze and clouds are gone within `core`
 * tiles and in full from `radius` tiles, so that nothing the player works on is hidden. `shade` is
 * the gray of the layer, `opacity` the share of it that the sun leaves and `strength` its strength
 * for the zoom. The result is premultiplied.
 */
internal const val HIGH_CLOUD_SHADER =
  CLOUD_NOISE +
    """
  uniform float2 offset;
  uniform float cell;
  uniform float cells;
  uniform float coverFrom;
  uniform float coverTo;
  uniform float haze;
  uniform float cloudOpacity;
  uniform float shade;
  uniform float opacity;
  uniform float strength;
  uniform float2 pointer;
  uniform float hasPointer;
  uniform float core;
  uniform float radius;

  half4 main(float2 position) {
    float2 here = position / 16.0;
    float2 tiles = here - offset;
    float coarse = valueNoise(tiles / cell, cells);
    float fine = valueNoise(tiles / (cell * 0.5), cells * 2.0);
    float density = smoothstep(coverFrom, coverTo, 0.65 * coarse + 0.35 * fine);
    float away = clamp((distance(here, pointer) - core) / (radius - core), 0.0, 1.0);
    float clearance = hasPointer > 0.5 ? away : 1.0;
    float whiteness = clamp(haze + cloudOpacity * density, 0.0, 1.0);
    float alpha = strength * opacity * whiteness * clearance;
    return half4(half3(half(shade * alpha)), half(alpha));
  }
  """
