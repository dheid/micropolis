package micropolisj.presentation.compose.effect

/**
 * Lets the brightness and the hue of natural ground drift over patches `patch` sheet pixels wide:
 * two octaves of value noise over the position on the map, never over the time or the scroll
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
