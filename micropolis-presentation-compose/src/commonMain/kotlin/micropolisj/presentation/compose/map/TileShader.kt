package micropolisj.presentation.compose.map

import androidx.compose.runtime.staticCompositionLocalOf
import micropolisj.presentation.compose.effect.GROUND_VARIATION_SHADER
import micropolisj.presentation.compose.effect.WATER_DEPTH_SHADER
import micropolisj.presentation.compose.light.BUILDING_SHADOW_SHADER
import micropolisj.presentation.compose.light.CLOUD_SHADOW_SHADER
import micropolisj.presentation.compose.light.CONTACT_SHADE_SHADER
import micropolisj.presentation.compose.light.HIGH_CLOUD_SHADER
import micropolisj.presentation.compose.light.NIGHT_LIGHT_SHADER
import micropolisj.presentation.compose.light.SHAPED_LIGHT_SHADER
import micropolisj.presentation.compose.light.WATER_MIRROR_SHADER
import micropolisj.presentation.compose.motion.FIRE_GLOW_SHADER
import micropolisj.presentation.compose.motion.HEAT_HAZE_EFFECT
import micropolisj.presentation.compose.motion.RADIATION_SHADER
import micropolisj.presentation.compose.motion.TOOL_PREVIEW_SHADER

/**
 * Whether a GPU draws the window, so that the map may draw its tiles with the tile shader; false
 * until the window knows.
 */
internal val LocalGpuRendering = staticCompositionLocalOf { false }

/**
 * What the tile shader and the contact shade share to know which pixel of the tile pictures the map
 * shows at a place, to be put in front of a shader: the children `numbers`, `loops` and `atlas`,
 * the frame `loopFrame` of the loops and what they need (`MapScaling.bindNumbers` binds the first
 * three), the edge `tileSize` of a tile in the atlas, in whose pixels all places are counted,
 * `wetPixel(p)` (is the pixel `p` water in the atlas), the children and numbers of the soft borders
 * and `bentPlace(p)`, the place natural ground looks up instead of `p` with them, so that a shader
 * that draws over the map can follow the edges as they are drawn and not as the tiles lie.
 * `drawnWet(p)` says whether the map shows water at the pixel `p`.
 */
internal const val DRAWN_GROUND =
  """
  uniform shader numbers;
  uniform shader loops;
  uniform float loopFrame;
  uniform shader atlas;
  uniform float2 mapSize;
  uniform float tileSize;
  uniform float atlasColumns;
  uniform shader soft;
  uniform float softBorders;
  uniform float softShift;
  uniform float softWave;
  uniform float softBlend;

  // the number of the tile in a pixel of numbers or loops
  float numberOf(half4 entry) {
    return floor(entry.r * 255.0 + 0.5) + floor(entry.g * 255.0 + 0.5) * 256.0;
  }

  // the place of the pixel p in sixteenths of a tile, in which the patterns over the map are
  // counted, so that they are as large with every resolution of the tile pictures
  float2 unitsOf(float2 p) {
    return p * (16.0 / tileSize);
  }

  // the phase plus one of the loop at a place, from its pixel of numbers; 0 without a loop
  float phaseOf(half4 code) {
    return floor(floor(code.b * 255.0 + 0.5) / 8.0);
  }

  // the pixel that holds the number of the image a place shows, from its pixel of numbers: that
  // pixel, or for a loop the entry of the frame in the row of its tile
  half4 imageOf(half4 code) {
    float phase = phaseOf(code);
    return phase < 0.5 ? code : loops.eval(float2(loopFrame + phase - 1.0, numberOf(code)) + 0.5);
  }

  // whether the pixel p (a whole pixel of the tile pictures) is water in the atlas: blue clearly
  // stronger than red and green; read unlit, so that the light of the day cannot change the border
  bool wetPixel(float2 p) {
    float2 q = clamp(p, float2(0.0), mapSize - 1.0);
    float2 tile = floor(q / tileSize);
    float number = numberOf(imageOf(numbers.eval(tile + 0.5)));
    float row = floor(number / atlasColumns);
    float2 inAtlas = float2(number - row * atlasColumns, row) * tileSize;
    half4 c = atlas.eval(inAtlas + (q - tile * tileSize) + 0.5);
    return c.b > c.r + 0.1 && c.b > c.g + 0.1;
  }

  float bendHash(float2 p) {
    return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453);
  }

  float bendNoise(float2 p) {
    float2 i = floor(p);
    float2 u = fract(p);
    u = u * u * (3.0 - 2.0 * u);
    return mix(
      mix(bendHash(i), bendHash(i + float2(1.0, 0.0)), u.x),
      mix(bendHash(i + float2(0.0, 1.0)), bendHash(i + float2(1.0, 1.0)), u.x),
      u.y);
  }

  bool natural(float2 pixel) {
    return soft.eval(floor(clamp(pixel, float2(0.0), mapSize - 1.0) / tileSize) + 0.5).a > 0.5;
  }

  // natural ground looks up the place moved by a smooth vector of value noise over the map, at most
  // softShift long and fading out toward the middle of the tile, so that only the borders bend
  float2 bentPlace(float2 p) {
    float2 inside = p + 0.5 - floor(p / tileSize) * tileSize;
    float edge = min(min(inside.x, tileSize - inside.x), min(inside.y, tileSize - inside.y));
    float2 wave = (p + 0.5) / softWave;
    float2 push = float2(bendNoise(wave), bendNoise(wave + 31.7)) * 2.0 - 1.0;
    float fade = 1.0 - smoothstep(softShift, softShift + softBlend, edge);
    return clamp(
      p + 0.5 + push / max(1.0, length(push)) * softShift * fade, float2(0.0), mapSize - 0.01);
  }

  // whether the map shows water at the pixel p: with soft borders the pixel it takes its color from
  bool drawnWet(float2 p) {
    float2 q = clamp(p, float2(0.0), mapSize - 1.0);
    if (softBorders > 0.5) {
      float2 moved = floor(bentPlace(q));
      if (natural(q) && natural(moved)) {
        return wetPixel(moved);
      }
    }
    return wetPixel(q);
  }
  """

/*
 * The xBR upscaler below is an SkSL port of Hyllian's xBR-lv2 shader (corner C, with blending) of
 * the libretro slang shaders, edge-smoothing/xbr/shaders/xbr-lv2-standalone.slang,
 * https://github.com/libretro/slang-shaders, under this license:
 *
 *   Copyright (C) 2011-2022 Hyllian - sergiogdb@gmail.com
 *
 *   Permission is hereby granted, free of charge, to any person obtaining a copy of this software
 *   and associated documentation files (the "Software"), to deal in the Software without
 *   restriction, including without limitation the rights to use, copy, modify, merge, publish,
 *   distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the
 *   Software is furnished to do so, subject to the following conditions:
 *
 *   The above copyright notice and this permission notice shall be included in all copies or
 *   substantial portions of the Software.
 *
 *   THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING
 *   BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 *   NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 *   DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *   OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 *
 *   Incorporates some of the ideas from SABR shader. Thanks to Joshua Street.
 *
 * Changes of the port: it reads the source through `source(p)` instead of a texture, so that the
 * tile shader can find a neighbor across a tile edge in the neighboring map cell; it counts the
 * alpha in the color distance and blends it, so that transparent pixels of a sprite differ from
 * black ones; colors count as different when a channel differs (the original packs red, green and
 * blue into one number); it uses the default parameters (threshold 0.32, smoothness 0.30,
 * blending on) as constants.
 */

/**
 * The xBR-lv2 upscaler: `upscaled(at, scale)` is the color at the place `at` (in pixels of the
 * source) of a source drawn `scale` screen pixels per pixel. It reads 21 pixels of the source
 * through `half4 source(float2 p)`, the color of the whole pixel `p`, which the shader that uses it
 * defines before this text. A uniform area keeps exactly its color; an edge between two colors is
 * redrawn as a line whose border blends over about one screen pixel, at any scale.
 */
internal const val XBR_LV2 =
  """
  // the luma weights of the original (BT.2020); the alpha counts fully
  float xbrDistance(half4 a, half4 b) {
    float4 d = abs(float4(a - b));
    return dot(d.rgb, float3(0.2627, 0.6780, 0.0593)) + d.a;
  }

  float4 xbrDistances(half4 a0, half4 a1, half4 a2, half4 a3, half4 b0, half4 b1, half4 b2,
      half4 b3) {
    return float4(xbrDistance(a0, b0), xbrDistance(a1, b1), xbrDistance(a2, b2),
      xbrDistance(a3, b3));
  }

  // 1 where the colors are nearer than the threshold 0.32, else 0
  float4 xbrNear(float4 distances) {
    return step(distances, float4(0.32));
  }

  float xbrDiffers(half4 a, half4 b) {
    float4 d = abs(float4(a - b));
    return step(0.001, d.r + d.g + d.b + d.a);
  }

  float4 xbrDiffer(half4 a0, half4 a1, half4 a2, half4 a3, half4 b0, half4 b1, half4 b2,
      half4 b3) {
    return float4(xbrDiffers(a0, b0), xbrDiffers(a1, b1), xbrDiffers(a2, b2),
      xbrDiffers(a3, b3));
  }

  // first, unless second lies farther from the color e
  half4 xbrFarther(half4 e, half4 first, half4 second) {
    return mix(first, second, half(step(xbrDistance(e, first), xbrDistance(e, second))));
  }

  half4 upscaled(float2 at, float scale) {
    float2 p = floor(at);
    float2 fp = at - p;
    //    A1 B1 C1
    // A0  A  B  C C4
    // D0  D  E  F F4
    // G0  G  H  I I4
    //    G5 H5 I5
    half4 A1 = source(p + float2(-1.0, -2.0));
    half4 B1 = source(p + float2(0.0, -2.0));
    half4 C1 = source(p + float2(1.0, -2.0));
    half4 A = source(p + float2(-1.0, -1.0));
    half4 B = source(p + float2(0.0, -1.0));
    half4 C = source(p + float2(1.0, -1.0));
    half4 D = source(p + float2(-1.0, 0.0));
    half4 E = source(p);
    half4 F = source(p + float2(1.0, 0.0));
    half4 G = source(p + float2(-1.0, 1.0));
    half4 H = source(p + float2(0.0, 1.0));
    half4 I = source(p + float2(1.0, 1.0));
    half4 G5 = source(p + float2(-1.0, 2.0));
    half4 H5 = source(p + float2(0.0, 2.0));
    half4 I5 = source(p + float2(1.0, 2.0));
    half4 A0 = source(p + float2(-2.0, -1.0));
    half4 D0 = source(p + float2(-2.0, 0.0));
    half4 G0 = source(p + float2(-2.0, 1.0));
    half4 C4 = source(p + float2(2.0, -1.0));
    half4 F4 = source(p + float2(2.0, 0.0));
    half4 I4 = source(p + float2(2.0, 1.0));

    // the four corners at once, each a rotation of the neighbors: b = (B, D, H, F),
    // c = (C, A, G, I), d = (D, H, F, B), f = (F, B, D, H), g = (G, I, C, A), h = (H, F, B, D),
    // i = (I, C, A, G), i4 = (I4, C1, A0, G5), i5 = (I5, C4, A1, G0), h5 = (H5, F4, B1, D0),
    // f4 = (F4, B1, D0, H5)
    float4 fx = float4(1.0, -1.0, -1.0, 1.0) * fp.y + float4(1.0, 1.0, -1.0, -1.0) * fp.x;
    float4 fxLeft = float4(1.0, -1.0, -1.0, 1.0) * fp.y + float4(0.5, 2.0, -0.5, -2.0) * fp.x;
    float4 fxUp = float4(1.0, -1.0, -1.0, 1.0) * fp.y + float4(2.0, 0.5, -2.0, -0.5) * fp.x;
    float4 Co = float4(1.5, 0.5, -0.5, 0.5);
    float4 Cx = float4(1.0, 1.0, -0.5, 0.0);
    float4 Cy = float4(2.0, 0.0, -1.0, 0.5);
    float4 Ci = float4(0.25);

    float4 lv0 = xbrDiffer(E, E, E, E, F, B, D, H) * xbrDiffer(E, E, E, E, H, F, B, D);
    float4 eqEI = xbrNear(xbrDistances(E, E, E, E, I, C, A, G));
    float4 eqEG = xbrNear(xbrDistances(E, E, E, E, G, I, C, A));
    float4 eqEC = xbrNear(xbrDistances(E, E, E, E, C, A, G, I));
    float4 nfb = 1.0 - xbrNear(xbrDistances(F, B, D, H, B, D, H, F));
    float4 nfc = 1.0 - xbrNear(xbrDistances(F, B, D, H, C, A, G, I));
    float4 nhd = 1.0 - xbrNear(xbrDistances(H, F, B, D, D, H, F, B));
    float4 nhg = 1.0 - xbrNear(xbrDistances(H, F, B, D, G, I, C, A));
    float4 nff4 = 1.0 - xbrNear(xbrDistances(F, B, D, H, F4, B1, D0, H5));
    float4 nfi4 = 1.0 - xbrNear(xbrDistances(F, B, D, H, I4, C1, A0, G5));
    float4 nhh5 = 1.0 - xbrNear(xbrDistances(H, F, B, D, H5, F4, B1, D0));
    float4 nhi5 = 1.0 - xbrNear(xbrDistances(H, F, B, D, I5, C4, A1, G0));
    // corner C
    float4 lv1 = clamp(
      lv0 * (nfb * nfc + nhd * nhg + eqEI * (nff4 * nfi4 + nhh5 * nhi5) + eqEG + eqEC), 0.0, 1.0);
    float4 lv2Left = xbrDiffer(E, E, E, E, G, I, C, A) * xbrDiffer(D, H, F, B, G, I, C, A);
    float4 lv2Up = xbrDiffer(E, E, E, E, C, A, G, I) * xbrDiffer(B, D, H, F, C, A, G, I);

    // the border of an edge blends over about one screen pixel
    float blending = 2.0 / scale;
    float4 delta = float4(blending);
    float4 deltaLeft = float4(0.5, 1.0, 0.5, 1.0) * blending;
    float4 deltaUp = deltaLeft.yxwz;
    float4 fx45i = clamp(0.5 + (fx - Co - Ci) / delta, 0.0, 1.0);
    float4 fx45 = clamp(0.5 + (fx - Co) / delta, 0.0, 1.0);
    float4 fx30 = clamp(0.5 + (fxLeft - Cx) / deltaLeft, 0.0, 1.0);
    float4 fx60 = clamp(0.5 + (fxUp - Cy) / deltaUp, 0.0, 1.0);

    float4 wd1 = xbrDistances(E, E, E, E, C, A, G, I) + xbrDistances(E, E, E, E, G, I, C, A)
      + xbrDistances(I, C, A, G, H5, F4, B1, D0) + xbrDistances(I, C, A, G, F4, B1, D0, H5)
      + 4.0 * xbrDistances(H, F, B, D, F, B, D, H);
    float4 wd2 = xbrDistances(H, F, B, D, D, H, F, B) + xbrDistances(H, F, B, D, I5, C4, A1, G0)
      + xbrDistances(F, B, D, H, I4, C1, A0, G5) + xbrDistances(F, B, D, H, B, D, H, F)
      + 4.0 * xbrDistances(E, E, E, E, I, C, A, G);
    float4 dfg = xbrDistances(F, B, D, H, G, I, C, A);
    float4 dhc = xbrDistances(H, F, B, D, C, A, G, I);

    // the smoothness threshold 0.30 of the original, plus 2
    float lv2 = 2.3;
    float4 edri = step(wd1, wd2) * lv0;
    float4 edr = (1.0 - step(wd2, wd1)) * lv1 * (1.0 - edri.yzwx * edri.wxyz);
    float4 edrLeft = step(lv2 * dfg, dhc) * lv2Left * edr * (1.0 - edri.yzwx) * eqEC;
    float4 edrUp = step(lv2 * dhc, dfg) * lv2Up * edr * (1.0 - edri.wxyz) * eqEG;

    float4 most = max(max(fx30 * edrLeft, fx60 * edrUp), max(fx45 * edr, fx45i * edri));
    float4 px = step(xbrDistances(E, E, E, E, F, B, D, H), xbrDistances(E, E, E, E, H, F, B, D));

    half4 first = mix(E, mix(H, F, half(px.x)), half(most.x));
    half4 second = mix(E, mix(B, D, half(px.z)), half(most.z));
    half4 one = xbrFarther(E, first, second);
    first = mix(E, mix(F, B, half(px.y)), half(most.y));
    second = mix(E, mix(D, H, half(px.w)), half(most.w));
    half4 other = xbrFarther(E, first, second);
    return xbrFarther(E, one, other);
  }
  """

/**
 * The shader that draws all tiles of the large map in one call. It has three pictures: `numbers`,
 * one pixel per tile, with the number of the tile shown there (low byte in red, high byte in
 * green), and for a loop its phase (`TileNumbers`); `loops`, the images of each loop, which it
 * reads at `loopFrame` plus that phase (the table of the loops); and `atlas`, all tiles of the
 * game, `tileSize` pixels each, `atlasColumns` of them in a row. For every pixel of the screen it
 * finds the tile that lies there and takes the color from the atlas; with `lightMix` above 0 it
 * mixes in that part of the color from `atlasTo`, the same tiles in the light of another phase of
 * the day, for every read of the atlas. With `water` 1 it lets the pixels of open water (blue
 * byte 1) glint and swell, moved by `waterPhase` (0 to 2 pi) and computed from the place on the
 * map, so the pattern runs across tiles. With `flood` 1 the pixels of flood water (blue byte 2)
 * churn by the same phase. With `softBorders` 1 natural ground (alpha of `soft`, one pixel per
 * tile) looks up a place moved by up to `softShift` pixels, waves `softWave` long, and the two
 * sides of a border blend over `softBlend` pixels; the middle of a tile and everything that is not
 * natural stay as they are. With `sway` 1 the pixels of woods (blue byte 3) shift sideways by up to
 * `swayShift` sixteenths of a tile, the most in the middle of its height, in a wave `swayWave`
 * tiles long moved by `waterPhase`; `swayLean` is 1 in a wind to the east, which the crowns then
 * lean to, -1 in a wind to the west and else 0. With `blend` above 0 the tiles of the loops that
 * flow (smoke, fire) are mixed, by that part, with the image that follows them in `loops`. `scale`
 * is the size of a pixel of the tile pictures in screen pixels, `mapSize` the size of the map in
 * pixels of the tile pictures, and `sharp` is 1 for smooth scaling (the "sharp bilinear" formula of
 * `MapScaling`, with the four neighbors mixed here, because a neighbor on the edge of a tile lies
 * elsewhere in the atlas) and 0 for the nearest pixel. With `smooth` 1 the tiles that `upscale`
 * marks (alpha, one pixel per tile) are redrawn with smooth edges by the xBR upscaler ([XBR_LV2]),
 * the others by sharp bilinear. The text lies in `commonMain` because every front end shares it; it
 * uses nothing of the desktop.
 */
internal const val TILE_MAP_SHADER =
  DRAWN_GROUND +
    """
  uniform shader atlasTo;
  uniform float lightMix;
  uniform float2 scale;
  uniform float sharp;
  uniform float water;
  uniform float waterPhase;
  uniform float flood;
  uniform float sway;
  uniform float swayShift;
  uniform float swayLean;
  uniform float swayWave;
  uniform float surf;
  uniform float surfWidth;
  uniform float surfMax;
  uniform float surfStill;
  uniform float area;
  uniform float blend;
  uniform shader windows;
  uniform float windowDark;
  uniform float windowLuma;
  uniform float3 windowUnlit;
  uniform shader upscale;
  uniform float smooth;

  // two waves at a slant make the glints, a long third one swells the surface; the phase is
  // multiplied by whole numbers only, so the picture at 2 pi is the one at 0
  half4 shimmer(half4 color, float2 p, float phase) {
    float first = sin((p.x + 2.0 * p.y) * 0.39 + phase * 2.0);
    float second = sin((p.x - 1.5 * p.y) * 0.23 - phase * 3.0);
    float glint = smoothstep(1.3, 1.9, first + second);
    float swell = 0.03 * sin((p.x + p.y) * 0.11 + phase);
    return half4(mix(color.rgb * half(1.0 + swell), half3(1.0), half(0.22 * glint)), color.a);
  }

  // the flood is the shimmer made rough: the waves run 4 and 5 times a cycle (instead of 2 and 3),
  // the swell is 0.10 strong (0.03) and pale sand-colored foam, mixed in by up to 0.35, takes the
  // place of the white glints
  half4 churn(half4 color, float2 p, float phase) {
    float first = sin((p.x + 2.0 * p.y) * 0.39 + phase * 4.0);
    float second = sin((p.x - 1.5 * p.y) * 0.23 - phase * 5.0);
    float foam = smoothstep(0.9, 1.7, first + second);
    float swell = 0.10 * sin((p.x + p.y) * 0.11 + phase);
    half3 swollen = color.rgb * half(1.0 + swell);
    return half4(mix(swollen, half3(0.91, 0.88, 0.78), half(0.35 * foam)), color.a);
  }

  // the color at the place `at` of the atlas, in the light of the moment of the day: with lightMix
  // above 0 mixed with the same place of atlasTo; every read of the atlas goes through it
  half4 lit(float2 at) {
    half4 color = atlas.eval(at);
    return lightMix > 0.0 ? mix(color, atlasTo.eval(at), half(lightMix)) : color;
  }

  // what a tile shows, from its pixel of numbers: 3 for woods
  float surfaceOf(half4 code) {
    return mod(floor(code.b * 255.0 + 0.5), 8.0);
  }

  // the whole pixel p of the woods, read for the tile `tile`: beyond its side the pixel of the tile
  // there if that is a wood too, else the last one before the side
  half4 treePixel(float2 p, float2 tile) {
    float2 beside = floor(p / tileSize);
    float2 from = tile;
    if (beside.x != tile.x && p.x >= 0.0 && p.x < mapSize.x
        && surfaceOf(numbers.eval(beside + 0.5)) == 3.0) {
      from = beside;
    }
    float2 local = float2(clamp(p.x - from.x * tileSize, 0.0, tileSize - 1.0), p.y - from.y * tileSize);
    float number = numberOf(imageOf(numbers.eval(from + 0.5)));
    float row = floor(number / atlasColumns);
    return lit(float2(number - row * atlasColumns, row) * tileSize + local + 0.5);
  }

  // the pixel p of the woods moved sideways by up to swayShift units, the most in the middle of the
  // height of a tile and none at its top and bottom row, in a wave over the map swayWave tiles long;
  // so a crown that reaches into the tile above or beside moves in one piece with its other part
  half4 swayed(float2 p, float2 tile) {
    float height = (p.y - tile.y * tileSize) / (tileSize - 1.0);
    float crown = 4.0 * height * (1.0 - height);
    float wave = sin(waterPhase + dot(p / tileSize, float2(1.0, 0.5)) * 6.2831853 / swayWave);
    // a sample from the left moves the picture to the right: with a lean the crowns swing between
    // upright and fully bent downwind, without one to both sides
    float bend = wave * (1.0 - 0.5 * abs(swayLean)) - 0.5 * swayLean;
    float x = p.x + bend * swayShift * (tileSize / 16.0) * crown;
    float left = floor(x);
    return mix(
      treePixel(float2(left, p.y), tile), treePixel(float2(left + 1.0, p.y), tile), half(x - left));
  }

  // the surf on a pixel of a shore tile: a water pixel within surfWidth units of land is mixed toward
  // white, the more the nearer the land, by at most surfMax, swelling and ebbing with waterPhase
  // and a phase from the place on the map (the foam does not pulse in step along the coast); with
  // surfStill the wave is at its middle. The color comes in already lit
  half4 foamed(half4 color, float2 p) {
    if (!wetPixel(p)) {
      return color;
    }
    float nearest = surfWidth + 1.0;
    for (int dy = -2; dy <= 2; dy++) {
      for (int dx = -2; dx <= 2; dx++) {
        float2 offset = float2(float(dx), float(dy));
        float distance = length(offset);
        if (distance <= surfWidth && !wetPixel(p + offset * (tileSize / 16.0))) {
          nearest = min(nearest, distance);
        }
      }
    }
    float reach = 1.0 - nearest / (surfWidth + 1.0);
    float wave = surfStill > 0.5 ? 0.5 : 0.5 + 0.5 * sin(waterPhase + dot(p / tileSize, float2(0.9, 0.6)));
    return half4(mix(color.rgb, half3(1.0), half(surfMax * wave * reach)), color.a);
  }

  // the color of a pixel of a tile that loops, mixed with the same pixel of the image that follows
  // it in its loop, blend of it; only the images of the loops that flow blend (blue of their entry
  // is 1), so that every other place reads the atlas once
  half4 blended(half4 color, half4 code, half4 image, float2 local) {
    float phase = phaseOf(code);
    if (blend <= 0.0 || phase < 0.5 || floor(image.b * 255.0 + 0.5) < 1.0) {
      return color;
    }
    float number = numberOf(loops.eval(float2(loopFrame + phase, numberOf(code)) + 0.5));
    float row = floor(number / atlasColumns);
    float2 inAtlas = float2(number - row * atlasColumns, row) * tileSize;
    return mix(color, lit(inAtlas + local + 0.5), half(blend));
  }

  // a bright pixel (a lit window) of a tile that `windows` marks falls back, by windowDark (0 by
  // day, 1 at night), to the color the walls have at night, windowUnlit of each channel
  half4 unlit(half4 color, float2 tile) {
    if (windowDark <= 0.0 || windows.eval(tile + 0.5).a < 0.5) {
      return color;
    }
    float luma = dot(float3(color.rgb), float3(0.299, 0.587, 0.114));
    if (luma < windowLuma) {
      return color;
    }
    return half4(mix(color.rgb, color.rgb * half3(windowUnlit), half(windowDark)), color.a);
  }

  // the color of the pixel p (a whole, clamped pixel of the tile pictures) in its own tile
  half4 tileAt(float2 p) {
    float2 tile = floor(p / tileSize);
    half4 code = numbers.eval(tile + 0.5);
    half4 image = imageOf(code);
    float number = numberOf(image);
    float row = floor(number / atlasColumns);
    float2 inAtlas = float2(number - row * atlasColumns, row) * tileSize;
    float surface = surfaceOf(code);
    if (sway > 0.5 && surface == 3.0) {
      return swayed(p, tile);
    }
    float2 local = p - tile * tileSize;
    half4 color = unlit(blended(lit(inAtlas + local + 0.5), code, image, local), tile);
    if (surf > 0.5 && surface == 4.0) {
      return foamed(color, p);
    }
    if (water > 0.5 && surface == 1.0) {
      return shimmer(color, unitsOf(p), waterPhase);
    }
    if (flood > 0.5 && surface == 2.0) {
      return churn(color, unitsOf(p), waterPhase);
    }
    return color;
  }

  // within softBlend of a tile edge along axis, mixes in half of the pixel on the other side of the
  // edge, at the same distance, when that is natural ground too; the two sides melt into each other
  half4 across(half4 color, float2 at, float2 axis) {
    float along = dot(at, axis);
    float inTile = along - floor(along / tileSize) * tileSize;
    float toEdge = min(inTile, tileSize - inTile);
    float2 other = floor(at + axis * (inTile < tileSize * 0.5 ? -2.0 : 2.0) * toEdge);
    if (toEdge >= softBlend || !natural(other)) {
      return color;
    }
    float2 clamped = clamp(other, float2(0.0), mapSize - 1.0);
    return mix(color, tileAt(clamped), half(0.5 * (1.0 - smoothstep(0.0, softBlend, toEdge))));
  }

  // natural ground looks up the place moved by a smooth vector of value noise over the map (see
  // bentPlace); it only moves within natural ground, so roads and buildings keep their edges
  half4 bent(float2 p) {
    float2 at = bentPlace(p);
    float2 moved = floor(at);
    if (!natural(p) || !natural(moved)) {
      return tileAt(p);
    }
    half4 color = across(tileAt(moved), at, float2(1.0, 0.0));
    return across(color, at, float2(0.0, 1.0));
  }

  half4 pixelAt(float2 pixel) {
    float2 p = clamp(pixel, float2(0.0), mapSize - 1.0);
    return softBorders > 0.5 ? bent(p) : tileAt(p);
  }

  // the pixels of the tile pictures inside the footprint of the screen pixel at position (1 / scale
  // pixels wide), averaged: a grid of area by area points, each looked up by its own pixel, so a
  // footprint that covers two tiles blends exactly those two and no neighbor in the atlas; the
  // mean is taken in linear light (power 2.2), so thin dark lines on light ground do not turn too
  // dark; the loops have constant bounds of 4, the most samples per axis
  half4 averaged(float2 position) {
    float2 footprint = 1.0 / max(scale, float2(0.0001));
    float3 sum = float3(0.0);
    float opacity = 0.0;
    for (int j = 0; j < 4; j++) {
      for (int i = 0; i < 4; i++) {
        if (float(i) < area && float(j) < area) {
          float2 offset = ((float2(float(i), float(j)) + 0.5) / area - 0.5) * footprint;
          half4 color = pixelAt(floor(position + offset));
          sum += pow(float3(color.rgb), float3(2.2));
          opacity += float(color.a);
        }
      }
    }
    float taps = area * area;
    return half4(half3(pow(sum / taps, float3(1.0 / 2.2))), half(opacity / taps));
  }

  // the source of the upscaler: a neighbor across a tile edge is the pixel of the neighboring map
  // cell, as the map shows it
  half4 source(float2 p) {
    return pixelAt(p);
  }
  """ +
    XBR_LV2 +
    """
  // whether the tile at the place `at` of the map is upscaled: the alpha of `upscale`
  bool isUpscaled(float2 at) {
    return upscale.eval(floor(clamp(at, float2(0.0), mapSize - 1.0) / tileSize) + 0.5).a > 0.5;
  }

  half4 main(float2 position) {
    if (area > 1.5) {
      return averaged(position);
    }
    if (smooth > 0.5 && isUpscaled(position)) {
      return upscaled(position, max(min(scale.x, scale.y), 1.0));
    }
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

/**
 * "Sharp bilinear": a pixel of the screen inside a pixel of the picture takes its color unmixed,
 * only one on the border between two mixes them, as much as it covers of each. This is the same as
 * scaling by the next whole factor without smoothing and then down with it, but needs no larger
 * picture; at whole factors it is the nearest neighbor. [scale] is the size of a pixel of the
 * picture in pixels of the screen; below 1 it smooths as plain bilinear scaling does.
 */
internal const val SHARP_BILINEAR =
  """
  uniform shader image;
  uniform float2 scale;
  uniform float2 origin;

  half4 main(float2 position) {
    float2 factor = max(scale, float2(1.0));
    float2 inside = 0.5 - 0.5 / factor;
    float2 pixel = floor(position);
    float2 fromMiddle = position - pixel - 0.5;
    float2 blend = (fromMiddle - clamp(fromMiddle, -inside, inside)) * factor + 0.5;
    return image.eval(pixel + blend - origin);
  }
  """

/**
 * The pixel of the picture that holds [position], counted in the pixels of a larger picture that
 * starts at [origin] of it: the nearest neighbor of the screen pixel, as an image drawn without
 * smoothing gives it.
 */
internal const val NEAREST_PIXEL =
  """
  uniform shader image;
  uniform float2 origin;

  half4 main(float2 position) {
    // a screen pixel exactly on the border of two takes the one above and left, as Skia does
    return image.eval(floor(position - 0.0001) + 0.5 - origin);
  }
  """

/** Keeps the finished picture of the map as it is: the post effect that changes nothing. */
internal const val IDENTITY_EFFECT =
  """
  uniform shader content;

  half4 main(float2 position) {
    return content.eval(position);
  }
  """

/**
 * The soft shadow of a flying sprite: it reads only the alpha of the picture of the sprite, blurs
 * it with a Gaussian of 5 x 5 taps that reach [radius] pixels of the picture and returns the shadow
 * [color], premultiplied, times that coverage. The picture must be transparent outside its borders.
 */
internal const val SPRITE_SHADOW =
  """
  uniform shader image;
  uniform float radius;
  uniform half4 color;

  half4 main(float2 position) {
    float covered = 0.0;
    float total = 0.0;
    for (int y = -2; y <= 2; y++) {
      for (int x = -2; x <= 2; x++) {
        float2 tap = float2(float(x), float(y));
        float weight = exp(-0.5 * dot(tap, tap));
        covered += weight * image.eval(position + tap * radius * 0.5).a;
        total += weight;
      }
    }
    return color * half(covered / total);
  }
  """

/**
 * The haze over polluted places: the picture `haze`, one pixel per `cell` sixteenths of a tile,
 * thinned by clouds `grain` sixteenths of a tile large that are fixed to the map. The thinnest
 * place keeps the share `thinnest` of the haze, and no place gets denser than the picture.
 */
internal const val SMOG_SHADER =
  """
  uniform shader haze;
  uniform float2 cell;
  uniform float grain;
  uniform float thinnest;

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

  half4 main(float2 position) {
    float clouds = 0.65 * noise(position / grain) + 0.35 * noise(position / grain * 2.7);
    return haze.eval(position / cell) * half(mix(thinnest, 1.0, clouds));
  }
  """

/**
 * The miniature look of a tilt-shift lens: the `band` of the height at the top and the bottom of
 * the map of `size` screen pixels melts into a lens blur of at most `radius` pixels, the middle
 * stays sharp, and `vivid` strengthens the colors (1 keeps them).
 */
internal const val TILT_SHIFT_EFFECT =
  """
  uniform shader content;
  uniform float2 size;
  uniform float band;
  uniform float radius;
  uniform float vivid;

  half4 main(float2 position) {
    float edge = min(position.y, size.y - position.y) / (size.y * band);
    float strength = clamp(1.0 - edge, 0.0, 1.0);
    strength = strength * strength;
    half4 color = content.eval(position);
    if (strength > 0.0) {
      half4 sum = color;
      for (int i = 0; i < 12; i++) {
        float angle = float(i) * 2.39996;
        float reach = sqrt((float(i) + 0.5) / 12.0) * radius * strength;
        float2 tap = position + float2(cos(angle), sin(angle)) * reach;
        // beyond the edge of the view lies nothing, which would darken the border
        sum += content.eval(clamp(tap, float2(0.5), size - 0.5));
      }
      color = sum / 13.0;
    }
    half grey = dot(color.rgb, half3(0.299, 0.587, 0.114));
    color.rgb = clamp(mix(half3(grey), color.rgb, half(vivid)), half3(0.0), half3(color.a));
    return color;
  }
  """

/**
 * A shock wave around an explosion at `center` in the map of `size` screen pixels: along a ring of
 * `radius` pixels, `width` to both sides, it pushes the picture outward by at most `reach` pixels,
 * times `strength` from 1 to 0. It pushes red further than blue, which gives the edge its fringe of
 * color, and only moves pixels, so that it cannot flash.
 */
internal const val SHOCK_WAVE_EFFECT =
  """
  uniform shader content;
  uniform float2 size;
  uniform float2 center;
  uniform float radius;
  uniform float width;
  uniform float reach;
  uniform float strength;

  // beyond the edge of the view lies nothing, which would tear a hole into the border
  half4 at(float2 position) {
    return content.eval(clamp(position, float2(0.5), size - 0.5));
  }

  half4 main(float2 position) {
    float2 away = position - center;
    float ring = 1.0 - clamp(abs(length(away) - radius) / width, 0.0, 1.0);
    ring = ring * ring * (3.0 - 2.0 * ring);
    float2 push = normalize(away + 0.0001) * ring * strength * reach;
    half4 color = at(position - push);
    color.r = at(position - push * 1.35).r;
    color.b = at(position - push * 0.65).b;
    return color;
  }
  """

/**
 * The first step of the glow: keeps what is bright, from `threshold` on the luminance with a soft
 * edge of `knee` to both sides, so that nothing pops in and out, and tints it with `warmth`.
 */
internal const val GLOW_BRIGHT_EFFECT =
  """
  uniform shader content;
  uniform float threshold;
  uniform float knee;
  uniform half3 warmth;

  half4 main(float2 position) {
    half4 color = content.eval(position);
    half luminance = dot(color.rgb, half3(0.299, 0.587, 0.114));
    half kept = smoothstep(half(threshold - knee), half(threshold + knee), luminance);
    return half4(color.rgb * warmth * kept, color.a * kept);
  }
  """

/**
 * One burst of fireworks around `center`: 32 sparks fly apart to `radius` pixels, fast at first,
 * then slower, and sink; each is a point of light that falls off to nothing, and all fade toward
 * the end of its life (`age` 0 to 1). `seed` makes the sparks of one burst differ from those of
 * another. It is drawn on the square around the burst and added to the map as light.
 */
internal const val FIREWORK_BURST =
  """
  uniform float2 center;
  uniform float radius;
  uniform float age;
  uniform half4 color;
  uniform float seed;

  float hash(float n) {
    return fract(sin(n * 12.9898) * 43758.5453);
  }

  half4 main(float2 position) {
    float2 p = (position - center) / radius;
    float flown = 1.0 - exp(-4.0 * age);
    float sunk = 0.35 * age * age;
    float glow = 0.0;
    for (int i = 0; i < 32; i++) {
      float n = float(i);
      float angle = 6.2831853 * (n + hash(seed + n)) / 32.0;
      float speed = 0.5 + 0.5 * hash(seed * 1.7 + n);
      float2 spark = float2(cos(angle), sin(angle)) * speed * flown + float2(0.0, sunk);
      float2 d = p - spark;
      float square = dot(d, d);
      // the light ends a little way from the spark, so that the edge of the square stays dark
      glow += 0.0005 / (square + 0.0004) * max(0.0, 1.0 - square / 0.09);
    }
    float fade = (1.0 - age) * (1.0 - age);
    return color * half(min(glow, 1.0) * fade);
  }
  """

/**
 * The small map (#1235): the picture sampled as [SHARP_BILINEAR] samples it, so that it stays sharp
 * at every scale, with its colors multiplied by [tint] (the light of the large map in a weaker
 * version). Where a pixel is blue (water), [shimmer] varies the brightness by at most that share
 * with a slow wave over the position and the [phase]. The coordinates are those of the picture,
 * [scale] is the size of one of its pixels on the screen.
 */
internal const val MINI_MAP_SHADER =
  """
  uniform shader content;
  uniform float2 scale;
  uniform half3 tint;
  uniform float shimmer;
  uniform float phase;

  half4 main(float2 position) {
    float2 factor = max(scale, float2(1.0));
    float2 inside = 0.5 - 0.5 / factor;
    float2 pixel = floor(position);
    float2 fromMiddle = position - pixel - 0.5;
    float2 blend = (fromMiddle - clamp(fromMiddle, -inside, inside)) * factor + 0.5;
    half4 color = content.eval(pixel + blend);
    float isWater = step(0.15, color.b - color.r) * step(0.0, color.b - color.g);
    float wave = sin(pixel.x * 0.9 + phase) * sin(pixel.y * 1.3 - phase);
    half brightness = half(1.0 + shimmer * isWater * wave);
    return half4(color.rgb * tint * brightness, color.a);
  }
  """

/**
 * The flow lines of the traffic map (#1230): bright dashes that run along busy roads. `flow` is the
 * picture of `FlowMap`, two pixels for each tile (the look of the dashes, then the axes they run
 * along), `tilePixels` the size of a tile in the pixels of the shader and `edge` the size of a
 * screen pixel in tiles, which softens the edges of the dashes. A dash of a cycle covers its first
 * 45 %. The green channel of the look holds the cycles a road passes in a period, which `phase` (0
 * to 1) runs through, so that the dashes at 1 are where they were at 0.
 */
internal const val FLOW_LINE_SHADER =
  """
  uniform shader flow;
  uniform float tilePixels;
  uniform float edge;
  uniform float phase;
  uniform float maxSpacing;

  // how much of the pixel a dash covers; `along` runs with the road, `across` is the distance
  // from the middle of the road, both in tiles
  float dashAt(float along, float across, float spacing, float cycles) {
    float cycle = fract(along / spacing - cycles * phase);
    float soft = max(edge / spacing, 0.0001);
    float lengthwise = smoothstep(0.0, soft, cycle) * (1.0 - smoothstep(0.45 - soft, 0.45, cycle));
    float half_width = max(0.08, 0.75 * edge);
    float crosswise = 1.0 - smoothstep(half_width - edge * 0.5, half_width + edge * 0.5, abs(across));
    return lengthwise * crosswise;
  }

  half4 main(float2 position) {
    float2 at = position / tilePixels;
    float2 tile = floor(at);
    float2 fromMiddle = at - tile - 0.5;
    float2 look_at = float2(tile.x * 2.0 + 0.5, tile.y + 0.5);
    half4 look = flow.eval(look_at);
    if (look.a < 0.5) {
      return half4(0.0);
    }
    half4 axes = flow.eval(look_at + float2(1.0, 0.0));
    float spacing = max(look.r * maxSpacing, 0.25);
    float cycles = floor(float(look.g) * 255.0 + 0.5);
    float dash = 0.0;
    if (axes.r > 0.5) {
      dash = max(dash, dashAt(at.x, fromMiddle.y, spacing, cycles));
    }
    if (axes.g > 0.5) {
      dash = max(dash, dashAt(at.y, fromMiddle.x, spacing, cycles));
    }
    half strength = half(dash) * look.b;
    return half4(half3(1.0, 0.97, 0.78) * strength, strength);
  }
  """

/**
 * A glint of the sun on the panels of a solar power plant, added to the map: a diagonal band whose
 * middle lies where the column and the row of a pixel of the `picture` of the plant add up to
 * `center`, fading out over `band` pixels to each side and `strength` bright. Only the pixels that
 * are much bluer than red are lit, which are the panels.
 */
internal const val PANEL_GLINT_SHADER =
  """
  uniform shader picture;
  uniform float center;
  uniform float band;
  uniform float strength;

  half4 main(float2 position) {
    half4 color = picture.eval(position);
    float panel = step(0.35, color.b - color.r);
    float distance = abs(floor(position.x) + floor(position.y) + 1.0 - center);
    half light = half(strength * panel * (1.0 - smoothstep(0.0, band, distance)));
    return half4(light);
  }
  """

/**
 * The beams of the stage lights, added to the map: three soft cones that start at `origin`, lean
 * `angle0` to `angle2` radians from straight up, reach `reach` pixels and widen on the way. Each
 * adds its color, all together at most `strength` of each channel, so they never darken.
 */
internal const val STAGE_LIGHT_SHADER =
  """
  uniform float2 origin;
  uniform float reach;
  uniform float angle0;
  uniform float angle1;
  uniform float angle2;
  uniform float3 color0;
  uniform float3 color1;
  uniform float3 color2;
  uniform float strength;

  float cone(float2 point, float angle) {
    float2 axis = float2(sin(angle), -cos(angle));
    float along = dot(point, axis);
    float across = abs(point.x * axis.y - point.y * axis.x);
    float width = 0.04 * reach + 0.18 * max(along, 0.0);
    float side = 1.0 - smoothstep(0.0, width, across);
    float ends = smoothstep(0.0, 0.15 * reach, along) * (1.0 - smoothstep(0.55 * reach, reach, along));
    return side * ends;
  }

  half4 main(float2 position) {
    float2 point = position - origin;
    float3 sum = color0 * cone(point, angle0) + color1 * cone(point, angle1)
        + color2 * cone(point, angle2);
    float3 light = min(sum * 1.6, float3(1.0)) * strength;
    return half4(half3(light), half(max(light.r, max(light.g, light.b))));
  }
  """

/** Every shader text of the map by name, so that a test compiles each of them. */
internal val MAP_SHADERS: Map<String, String> =
  mapOf(
    "tileMap" to TILE_MAP_SHADER,
    "sharpBilinear" to SHARP_BILINEAR,
    "nearestPixel" to NEAREST_PIXEL,
    "identity" to IDENTITY_EFFECT,
    "spriteShadow" to SPRITE_SHADOW,
    "smog" to SMOG_SHADER,
    "panelGlint" to PANEL_GLINT_SHADER,
    "stageLight" to STAGE_LIGHT_SHADER,
    "tiltShift" to TILT_SHIFT_EFFECT,
    "shockWave" to SHOCK_WAVE_EFFECT,
    "fireworkBurst" to FIREWORK_BURST,
    "glowBright" to GLOW_BRIGHT_EFFECT,
    "groundVariation" to GROUND_VARIATION_SHADER,
    "fireGlow" to FIRE_GLOW_SHADER,
    "nightLight" to NIGHT_LIGHT_SHADER,
    "waterMirror" to WATER_MIRROR_SHADER,
    "buildingShadow" to BUILDING_SHADOW_SHADER,
    "radiation" to RADIATION_SHADER,
    "contactShade" to CONTACT_SHADE_SHADER,
    "shapedLight" to SHAPED_LIGHT_SHADER,
    "toolPreview" to TOOL_PREVIEW_SHADER,
    "waterDepth" to WATER_DEPTH_SHADER,
    "cloudShadow" to CLOUD_SHADOW_SHADER,
    "miniMap" to MINI_MAP_SHADER,
    "heatHaze" to HEAT_HAZE_EFFECT,
    "colorGrade" to COLOR_GRADE_EFFECT,
    "highCloud" to HIGH_CLOUD_SHADER,
    "spriteUpscale" to SPRITE_UPSCALE,
    "flowLines" to FLOW_LINE_SHADER,
  )

/**
 * The mood of the city over the map of `size` screen pixels: `saturation` strengthens (above 1) or
 * weakens (below 1) the colors around their gray, `warmth` raises red and lowers blue by that share
 * (a negative one cools), and `vignette` darkens the corners by at most that share. The middle
 * stays as it is, and a gray only takes the warmth, never a new hue from the saturation.
 */
internal const val COLOR_GRADE_EFFECT =
  """
  uniform shader content;
  uniform float2 size;
  uniform float saturation;
  uniform float warmth;
  uniform float vignette;

  half4 main(float2 position) {
    half4 color = content.eval(position);
    half grey = dot(color.rgb, half3(0.299, 0.587, 0.114));
    half3 rgb = mix(half3(grey), color.rgb, half(saturation));
    rgb *= half3(1.0 + warmth, 1.0, 1.0 - warmth);
    // 0 in the middle, 1 in the corners
    float2 offset = position / size - 0.5;
    float edge = clamp(dot(offset, offset) * 2.0, 0.0, 1.0);
    rgb *= half(1.0 - vignette * edge);
    color.rgb = clamp(rgb, half3(0.0), half3(color.a));
    return color;
  }
  """

/**
 * The upscaler for a sprite: the picture `image` (`imageSize` pixels, placed so that a pixel of the
 * shader is a pixel of the picture) drawn `scale` screen pixels per pixel of it by [XBR_LV2];
 * outside the picture it is transparent, so that the outline of the sprite is smoothed too.
 */
internal const val SPRITE_UPSCALE =
  """
  uniform shader image;
  uniform float2 origin;
  uniform float2 imageSize;
  uniform float2 scale;

  half4 source(float2 p) {
    float2 q = p - origin;
    if (q.x < 0.0 || q.y < 0.0 || q.x >= imageSize.x || q.y >= imageSize.y) {
      return half4(0.0);
    }
    return image.eval(q + 0.5);
  }
  """ +
    XBR_LV2 +
    """
  half4 main(float2 position) {
    return upscaled(position, max(min(scale.x, scale.y), 1.0));
  }
  """
