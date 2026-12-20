package micropolisj.presentation.compose.map

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Whether a GPU draws the window, so that the map may draw its tiles with the tile shader; false
 * until the window knows.
 */
internal val LocalGpuRendering = staticCompositionLocalOf { false }

/**
 * The shader that draws all tiles of the large map in one call. It has two pictures: `numbers`, one
 * pixel per tile, with the number of the tile shown there (low byte in red, high byte in green),
 * and `atlas`, all tiles of the game, 16 pixels each, `atlasColumns` of them in a row. For every
 * pixel of the screen it finds the tile that lies there and takes the color from the atlas; `scale`
 * is the size of a pixel of the tile pictures in screen pixels, `mapSize` the size of the map in
 * pixels of the tile pictures, and `sharp` is 1 for smooth scaling (the "sharp bilinear" formula of
 * `MapScaling`, with the four neighbors mixed here, because a neighbor on the edge of a tile lies
 * elsewhere in the atlas) and 0 for the nearest pixel. The text lies in `commonMain` because every
 * front end shares it; it uses nothing of the desktop.
 */
internal const val TILE_MAP_SHADER =
  """
  uniform shader numbers;
  uniform shader atlas;
  uniform float2 scale;
  uniform float2 mapSize;
  uniform float atlasColumns;
  uniform float sharp;

  half4 pixelAt(float2 pixel) {
    float2 p = clamp(pixel, float2(0.0), mapSize - 1.0);
    float2 tile = floor(p / 16.0);
    half4 code = numbers.eval(tile + 0.5);
    float number = floor(code.r * 255.0 + 0.5) + floor(code.g * 255.0 + 0.5) * 256.0;
    float row = floor(number / atlasColumns);
    float2 inAtlas = float2(number - row * atlasColumns, row) * 16.0;
    return atlas.eval(inAtlas + (p - tile * 16.0) + 0.5);
  }

  half4 main(float2 position) {
    if (sharp < 0.5) {
      return pixelAt(floor(position - 0.0001));
    }
    float2 factor = max(scale, float2(1.0));
    float2 inside = 0.5 - 0.5 / factor;
    float2 pixel = floor(position);
    float2 fromMiddle = position - pixel - 0.5;
    float2 blend = (fromMiddle - clamp(fromMiddle, -inside, inside)) * factor + 0.5;
    float2 spot = pixel + blend;
    float2 base = floor(spot - 0.5);
    float2 part = spot - 0.5 - base;
    half4 top = mix(pixelAt(base), pixelAt(base + float2(1.0, 0.0)), half(part.x));
    half4 bottom =
      mix(pixelAt(base + float2(0.0, 1.0)), pixelAt(base + float2(1.0, 1.0)), half(part.x));
    return mix(top, bottom, half(part.y));
  }
  """
