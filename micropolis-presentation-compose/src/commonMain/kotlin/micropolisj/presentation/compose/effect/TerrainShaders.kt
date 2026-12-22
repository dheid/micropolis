package micropolisj.presentation.compose.effect

/**
 * Lets the brightness and the hue of natural ground drift over patches `patch` sixteenths of a tile
 * wide: two octaves of value noise over the position on the map, never over the time or the scroll
 * offset, so the patches stay where they are. `mask` has one pixel per tile, its alpha 1 on mask
 * ground, and the GPU's linear filtering fades the effect out toward roads and buildings. The
 * result is a gray of 0.5 that moves by at most `light` in brightness and `hue` toward yellow or
 * blue, with the alpha of the mask, for the blend mode soft light, which lightens and darkens and
 * leaves 0.5 alone.
 */
internal const val GROUND_VARIATION_SHADER =
  """
  uniform shader mask;
  uniform float patch;
  uniform float light;
  uniform float hue;

  float hash(float2 p) {
    return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453);
  }

  float noise(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    float2 u = f * f * (3.0 - 2.0 * f);
    return mix(
      mix(hash(i), hash(i + float2(1.0, 0.0)), u.x),
      mix(hash(i + float2(0.0, 1.0)), hash(i + float2(1.0, 1.0)), u.x),
      u.y);
  }

  // two octaves, the second finer and weaker; from 0 to 1
  float octaves(float2 p) {
    return 0.65 * noise(p) + 0.35 * noise(p * 2.3 + 11.7);
  }

  half4 main(float2 position) {
    float cover = mask.eval(position / 16.0).a;
    if (cover <= 0.0) {
      return half4(0.0);
    }
    float2 p = position / patch;
    float bright = (octaves(p) - 0.5) * 2.0 * light;
    float yellow = (octaves(p + 31.4) - 0.5) * 2.0 * hue;
    half3 gray = half3(0.5 + bright + yellow, 0.5 + bright + yellow, 0.5 + bright - yellow);
    return half4(gray * half(cover), half(cover));
  }
  """

/**
 * The depth of the water: darkens it toward a deep blue and tints the shallows green, and by day
 * lets small points of sunlight glitter on it. `water` is the mask of the water (one pixel per
 * tile, its alpha 1 on open water, about a half on a shore tile, 0 on land), read with linear
 * filtering. The depth of a pixel is the mean of that alpha at 8 points on a ring of `deepTiles /
 * 2` and 8 on a ring of `deepTiles` around it: 1 in open water, falling smoothly toward any shore.
 * Land and the shore tiles themselves, which also hold land, get nothing (`open` is 0 there).
 * `glitterShare` of the pixels are chosen by a hash of their position, each lights up for the share
 * `glitterLit` of the cycle `glitterPhase` (0 to 1) at a phase of its own, by at most `maxGlitter`,
 * stronger in deeper water and weighted by `glitterLevel` (0 at night). The result is
 * premultiplied, for the normal blend mode.
 */
internal const val WATER_DEPTH_SHADER =
  """
  uniform shader water;
  uniform float deepTiles;
  uniform float maxDepth;
  uniform float shallowStrength;
  uniform float3 deepTint;
  uniform float3 shallowTint;
  uniform float glitterShare;
  uniform float glitterLit;
  uniform float maxGlitter;
  uniform float glitterPhase;
  uniform float glitterLevel;

  // a hash that stays good for large positions, from 0 to 1
  float hash(float2 p) {
    float3 q = fract(float3(p.x, p.y, p.x) * 0.1031);
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
  }

  // the mean of the mask at 8 points around a place, `radius` tiles away
  float ring(float2 here, float radius) {
    float total = 0.0;
    for (int i = 0; i < 8; i++) {
      float angle = float(i) * 0.78539816;
      total += water.eval(here + float2(cos(angle), sin(angle)) * radius).a;
    }
    return total / 8.0;
  }

  half4 main(float2 position) {
    float2 here = position / 16.0;
    // 1 inside a tile of open water, fading to 0 toward a shore tile or land
    float open = clamp((water.eval(here).a - 0.75) * 4.0, 0.0, 1.0);
    if (open <= 0.0) {
      return half4(0.0);
    }
    float depth = 0.5 * (ring(here, deepTiles * 0.5) + ring(here, deepTiles));
    float deepAlpha = depth * maxDepth * open;
    float shallowAlpha = (1.0 - depth) * shallowStrength * open;
    float3 color = deepTint * deepAlpha + shallowTint * shallowAlpha;
    float alpha = deepAlpha + shallowAlpha;
    float2 pixel = floor(position);
    if (glitterLevel > 0.0 && hash(pixel) < glitterShare) {
      float t = fract(glitterPhase + hash(pixel + 17.3));
      if (t < glitterLit) {
        float spark = sin(t / glitterLit * 3.14159265) * maxGlitter * depth * glitterLevel * open;
        // white of the strength `spark` laid over what is there
        color = color * (1.0 - spark) + spark;
        alpha = alpha * (1.0 - spark) + spark;
      }
    }
    return half4(half3(color), half(alpha));
  }
  """
