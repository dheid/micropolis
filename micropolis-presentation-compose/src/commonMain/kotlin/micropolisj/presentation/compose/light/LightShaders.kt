package micropolisj.presentation.compose.light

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
 * per tile, the alpha 1 on water) it looks up the screen from the pixel at six places over `reach`
 * tiles into the light picture `lights` (the same as [LIGHT_SAMPLING] reads, filtered linearly),
 * each shifted sideways by a wave of `waver` tiles that has come `phase` far, and adds what it
 * finds with the six `weights`, `level` of it and `intensity` of what it would be on the full
 * range. A light so mirrors downward on the screen, and the light is added, so it never darkens a
 * pixel. Land, and pixels beyond the reach of any light, get nothing.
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
    if (water.eval(here).a < 0.5) {
      return half4(0.0);
    }
    half3 mirrored = half3(0.0);
    for (int step = 0; step < 6; step++) {
      float y = here.y - reach * (float(step) + 1.0) / 6.0;
      float x = here.x + waver * sin(phase + y * RIPPLES_PER_TILE);
      mirrored += lights.eval(float2(x, y)).rgb * half(weights[step]);
    }
    half3 light = mirrored * half(level * intensity);
    return half4(light, max(light.r, max(light.g, light.b)));
  }
  """
