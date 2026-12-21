package micropolisj.presentation.compose.motion

/**
 * The glowing outline of the preview of a tool. It draws, for the rectangle `rect` (left, top,
 * right, bottom, in the pixels of the map the shader paints in), an outline `outline` pixels wide
 * on the inside of the edge, with a dark `rim` against the ground and a bright `core` on its outer
 * half, so that one of the two stands out on any ground, and a soft halo that glows outward for
 * `glow` pixels. `opacity` is the strength of the pulse (`PreviewGlow`). With `blocked` set the
 * outline has gaps (`gap` pixels long, one every `gapPeriod`) and the inside is hatched with
 * diagonal stripes, a dark and a bright one of `stripe` pixels every `spacing` pixels, so the spot
 * differs from an open one by its shape and in grayscale too.
 */
internal const val TOOL_PREVIEW_SHADER =
  """
  uniform float4 rect;
  uniform float outline;
  uniform float glow;
  uniform float opacity;
  uniform float blocked;
  uniform float spacing;
  uniform float stripe;
  uniform float gap;
  uniform float gapPeriod;
  uniform half3 core;
  uniform half3 rim;

  const float HALO_STRENGTH = 0.6;
  const float HATCH_STRENGTH = 0.85;

  half4 main(float2 position) {
    float2 middle = (rect.xy + rect.zw) * 0.5;
    float2 half_size = (rect.zw - rect.xy) * 0.5;
    float2 q = abs(position - middle) - half_size;
    float distance_out = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0);

    float inside = 1.0 - smoothstep(-0.5, 0.5, distance_out);
    float beyond_inner = smoothstep(-outline - 0.5, -outline + 0.5, distance_out);
    float band = inside * beyond_inner;
    float near_edge = smoothstep(-outline * 0.5 - 0.5, -outline * 0.5 + 0.5, distance_out);
    half3 band_color = mix(rim, core, half(near_edge));

    float broken = blocked * step(mod(position.x + position.y, gapPeriod), gap);
    float whole = 1.0 - broken;

    float reach = clamp(distance_out / glow, 0.0, 1.0);
    float halo = (1.0 - inside) * (1.0 - reach) * (1.0 - reach) * HALO_STRENGTH * whole;

    float along = mod(position.x - position.y, spacing);
    float dark_stripe = step(along, stripe);
    float bright_stripe = step(stripe, along) * step(along, 2.0 * stripe);
    float hatch = blocked * (1.0 - beyond_inner) * (dark_stripe + bright_stripe) * HATCH_STRENGTH;
    half3 hatch_color = mix(core, rim, half(dark_stripe));

    float band_alpha = band * whole;
    float alpha = clamp(band_alpha + halo + hatch, 0.0, 1.0);
    half3 color_sum =
      band_color * half(band_alpha) + core * half(halo) + hatch_color * half(hatch);
    half3 color = color_sum / half(max(band_alpha + halo + hatch, 0.0001));
    return half4(color * half(alpha * opacity), half(alpha * opacity));
  }
  """
