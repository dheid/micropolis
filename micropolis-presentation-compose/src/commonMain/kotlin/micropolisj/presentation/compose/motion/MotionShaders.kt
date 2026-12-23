package micropolisj.presentation.compose.motion

/**
 * The warm glow of fires: `fires` is a picture of one pixel per tile with the alpha 255 where a
 * fire burns. For every pixel of the map (in pixels of the tile pictures, 16 to a tile) the shader
 * adds up the light of the fires around it, each fading to nothing at `radius` tiles and flickering
 * as `FireLight.flicker` of the client does, which gives its numbers: `low`, `high`, the two
 * periods and the phase of a tile. The sum, at most 1, scales orange light of the strength
 * `strength` that the map adds to its pixels, so the glow never darkens and adds up with the bloom.
 * `time` is in milliseconds. A tile out of the map has no fire (the picture is transparent there).
 */
internal const val FIRE_GLOW_SHADER =
  """
  uniform shader fires;
  uniform float time;
  uniform float radius;
  uniform float strength;
  uniform float low;
  uniform float high;
  uniform float slowPeriod;
  uniform float fastPeriod;
  uniform float phasePerColumn;
  uniform float phasePerRow;
  uniform float phases;

  const float TURN = 6.2831853;

  float flicker(float2 tile) {
    float phase = TURN * mod(tile.x * phasePerColumn + tile.y * phasePerRow, phases) / phases;
    float slow = sin(TURN * time / slowPeriod + phase);
    float fast = sin(TURN * time / fastPeriod + 2.0 * phase);
    return mix(low, high, 0.5 + 0.25 * slow + 0.25 * fast);
  }

  half4 main(float2 position) {
    float2 here = position / 16.0;
    float2 tile = floor(here);
    float light = 0.0;
    for (int dy = -3; dy <= 3; dy++) {
      for (int dx = -3; dx <= 3; dx++) {
        float2 other = tile + float2(float(dx), float(dy));
        float reach = max(0.0, 1.0 - distance(here, other + 0.5) / radius);
        if (reach > 0.0 && fires.eval(other + 0.5).a > 0.5) {
          light += reach * reach * flicker(other);
        }
      }
    }
    float amount = min(light, 1.0) * strength;
    return half4(half3(1.0, 0.45, 0.1) * half(amount), half(amount));
  }
  """

/**
 * The sickly green glow of radioactive tiles: `tiles` is a picture of one pixel per tile with the
 * alpha 255 where waste lies. For every pixel of the map (in pixels of the tile pictures, 16 to a
 * tile) the shader adds up the light of the tiles around it, each fading to nothing at `radius`
 * tiles; the radius is less than 1.5, so only the 3 by 3 tiles around the pixel can reach it. The
 * sum, at most 1, scales green light of the strength `strength` that the map adds to its pixels, so
 * the glow never darkens and the radiation sign of the tile stays visible. The light pulses with
 * one sine of the period `period` between the shares `low` and `high` of it, as
 * `RadiationGlow.strengthAt` of the client does; `time` is in milliseconds. A tile out of the map
 * has no waste (the picture is transparent there).
 */
internal const val RADIATION_SHADER =
  """
  uniform shader tiles;
  uniform float time;
  uniform float radius;
  uniform float strength;
  uniform float low;
  uniform float high;
  uniform float period;

  const float TURN = 6.2831853;

  half4 main(float2 position) {
    float2 here = position / 16.0;
    float2 tile = floor(here);
    float light = 0.0;
    for (int dy = -1; dy <= 1; dy++) {
      for (int dx = -1; dx <= 1; dx++) {
        float2 other = tile + float2(float(dx), float(dy));
        float reach = max(0.0, 1.0 - distance(here, other + 0.5) / radius);
        if (reach > 0.0 && tiles.eval(other + 0.5).a > 0.5) {
          light += reach;
        }
      }
    }
    float pulse = mix(low, high, 0.5 + 0.5 * sin(TURN * time / period));
    float amount = min(light, 1.0) * pulse * strength;
    return half4(half3(0.35, 1.0, 0.25) * half(amount), half(amount));
  }
  """

/**
 * The hot air above fires and power plants, as a post effect over the finished picture of the map:
 * `content` is that picture and `heat` the picture of one pixel per tile whose alpha is the heat of
 * the tile, laid over the screen by its local matrix. Heat rises, so a pixel reads the heat at its
 * own place and at four places down to `rise` tiles below it, weakening with the distance, and
 * takes the largest. It then reads the picture from a place shifted sideways by a sine of its
 * height and of `time` (a ripple lasts `period` milliseconds, a wave is `wave` tiles high), by at
 * most `shift` of a tile `tile` pixels large at full heat. A tile that is warm but no fire is a
 * building and stays as it is; only the air above it bends. It only moves pixels and never changes
 * a color. Numbers: `HeatHaze` of the client.
 */
internal const val HEAT_HAZE_EFFECT =
  """
  uniform shader content;
  uniform shader heat;
  uniform float tile;
  uniform float time;
  uniform float period;
  uniform float wave;
  uniform float shift;
  uniform float rise;

  const float TURN = 6.2831853;

  half4 main(float2 position) {
    float own = heat.eval(position).a;
    if (own > 0.0 && own < 1.0) {
      return content.eval(position);
    }
    float warmth = 0.0;
    for (int step = 0; step < 4; step++) {
      float share = float(step) / 3.0;
      float below = heat.eval(position + float2(0.0, share * rise * tile)).a;
      warmth = max(warmth, below * (1.0 - 0.75 * share));
    }
    float ripple = sin(TURN * (position.y / (wave * tile) - time / period));
    return content.eval(position + float2(ripple * warmth * shift * tile, 0.0));
  }
  """
