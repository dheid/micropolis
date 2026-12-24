package micropolisj.presentation.compose.light

import micropolisj.presentation.compose.map.DRAWN_GROUND

/**
 * Light and shadow that follow the shapes of the buildings, for a pixel of the tile pictures. The
 * child `shapes` is an atlas like the one of the tiles (docs/ART_DIRECTION.md, "The height
 * pictures"): red is the height of the shown point in pixels, green how far its body goes on behind
 * it as the player looks, and blue a shade that the picture already shows.
 *
 * A place on the ground is shown as many pixels higher as it is high, so the pixel (x, y) of the
 * height z stands on the ground at (x, y + z). A ray from there toward the sun (`sun`, a unit
 * vector on the ground) that rises by `slope` a pixel is therefore a straight line in the picture
 * too. The pixel is in the shade where the ray is lower than the shown point it passes and still
 * within the body behind that point. A side that looks away from the sun is painted dark, so no
 * shadow falls on it.
 *
 * The light is the difference between the low sun and the painted light of noon, both as vectors
 * toward the sun with the third axis up: at most `maxLight`, none on level ground. Lit windows keep
 * their color. The result lightens toward a warm white and darkens with black; `ground` tells by
 * tile whether anything stands there, so that open land is passed over with one read.
 */
internal const val SHAPED_LIGHT_SHADER =
  DRAWN_GROUND +
    """
  uniform shader shapes;
  uniform shader ground;
  uniform float2 sun;
  uniform float slope;
  uniform float stepTiles;
  uniform float shade;
  uniform float light;
  uniform float maxLight;
  uniform float3 lowSun;
  uniform float lowGain;
  uniform float3 noonSun;
  uniform float paintedGain;
  uniform float lampLuma;

  // the same as ShapedLight.STEPS, which a test checks, because a loop needs a constant bound
  const int STEPS = 16;

  // an edge falls by at most this many pixels, so that a tall wall is not lit more than a low one
  const float EDGE = 3.0;

  const half3 WARM = half3(1.0, 0.86, 0.6);

  bool standsAt(float2 p) {
    return ground.eval(floor(p / tileSize) + 0.5).a > 0.0;
  }

  // the place of the whole pixel p in the atlases
  float2 placeOf(float2 p) {
    float2 tile = floor(p / tileSize);
    float number = numberOf(imageOf(numbers.eval(tile + 0.5)));
    float row = floor(number / atlasColumns);
    return float2(number - row * atlasColumns, row) * tileSize + (p - tile * tileSize) + 0.5;
  }

  // the height, the depth and the painted shade (0 to 1) of the whole pixel p
  float3 shapeAt(float2 p) {
    if (!standsAt(p)) {
      return float3(0.0);
    }
    half4 c = shapes.eval(placeOf(p));
    return float3(floor(c.rg * 255.0 + 0.5), c.b);
  }

  // how far the surface at p with the height z falls toward the neighbor on the side; a higher
  // neighbor counts as level, so that the ground beside a wall gets no edge of light. A slope falls
  // by whole pixels, 0 and 1 in turn, so its fall is the mean over two pixels; an edge falls more
  float fallTo(float2 p, float z, float2 side) {
    float fall = z - shapeAt(p + side).x;
    float twice = z - shapeAt(p + side * 2.0).x;
    return twice >= 0.0 && twice <= 2.0 ? 0.5 * twice : clamp(fall, 0.0, EDGE);
  }

  // where the surface of the pixel p looks: up for a roof, to the player for a front wall
  float3 normalOf(float2 p, float z) {
    float right = fallTo(p, z, float2(-1.0, 0.0)) - fallTo(p, z, float2(1.0, 0.0));
    float down = fallTo(p, z, float2(0.0, -1.0)) - fallTo(p, z, float2(0.0, 1.0));
    // the picture shows a step to the south as one down, so that a fall of one is an upright wall
    return normalize(float3(-right, -down, max(0.0, 1.0 + down) + 0.001));
  }

  float lit(float3 normal, float3 toSun, float gain) {
    return gain * (max(dot(normal, toSun), 0.0) - toSun.z);
  }

  float shadeAt(float2 p, float z) {
    float rise = stepTiles * tileSize;
    for (int step = 1; step <= STEPS; step++) {
      float way = float(step) * rise;
      float2 seen = floor(p + sun * way - float2(0.0, way * slope) + 0.5);
      if (seen.x < 0.0 || seen.y < 0.0) {
        return 0.0;
      }
      if (!standsAt(seen)) {
        continue;
      }
      float3 there = shapeAt(seen);
      float over = there.x - z - way * slope;
      // half a step more than the body is deep, or the ray would step over a narrow chimney
      if (over > 1.0 && over < max(there.y, rise) + 0.5 * rise) {
        return 1.0;
      }
    }
    return 0.0;
  }

  half4 main(float2 position) {
    float2 p = floor(position);
    float3 here = shapeAt(p);
    float3 normal = here.x > 0.0 ? normalOf(p, here.x) : float3(0.0, 0.0, 1.0);
    if (here.x > 0.0 && dot(atlas.eval(placeOf(p)).rgb, half3(0.299, 0.587, 0.114)) > lampLuma) {
      return half4(0.0);
    }
    float shaded = 0.0;
    if (shade > 0.0 && dot(normal.xy, sun) > -0.1) {
      shaded = max(0.0, shadeAt(p, here.x) - here.z) * shade;
    }
    float added = 0.0;
    if (light > 0.0 && here.x > 0.0) {
      added = lit(normal, lowSun, lowGain) - lit(normal, noonSun, paintedGain);
      added = clamp(added, -maxLight, maxLight) * light;
    }
    float lighter = max(added, 0.0);
    float dark = 1.0 - (1.0 - shaded) * (1.0 - max(-added, 0.0));
    return half4(WARM * half(lighter * (1.0 - dark)), half(1.0 - (1.0 - lighter) * (1.0 - dark)));
  }
  """
