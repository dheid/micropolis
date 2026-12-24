package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * How light and shadow follow the shapes that the height pictures of a graphics set tell (#1234).
 * The pictures are painted in the light of noon, so the day adds shadows only. At dusk and dawn the
 * low sun lights what looks to the upper left more than the painted light does and leaves the rest
 * darker; just that difference is added, so that no light is there twice. All decisions live here
 * and the compose module only draws.
 *
 * <p>The sun stands where {@link BuildingShadow#SUN_X} and {@link BuildingShadow#SUN_Y} say.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ShapedLight {
  /** The most that the light makes a pixel lighter or darker, as the share of the mixed color. */
  public static final float MAX_LIGHT = 0.25f;

  /** The most that a shadow darkens a pixel, as the alpha of black. */
  public static final float MAX_SHADE = 0.3f;

  /** How many steps the shader walks toward the sun, which bounds the reach of a shadow. */
  public static final int STEPS = 16;

  /** How far one step goes over the ground, in tiles. */
  public static final float STEP_TILES = 3f / 32f;

  /** The height of the sun by day, in degrees; the pictures are painted in this light. */
  public static final float NOON_DEGREES = 38f;

  /** The height of the sun at dusk and dawn, in degrees. */
  public static final float LOW_DEGREES = 14f;

  /** How strong the light of the low sun is. */
  public static final float LOW_GAIN = 0.8f;

  /** How much of the light of noon the pictures already show, which is taken off again. */
  public static final float PAINTED_GAIN = 0.27f;

  /** How bright a pixel of a building is at least that shines itself, as a lit window. */
  public static final float LAMP_LUMA = 0.782f;

  private static final SunLight DAY = new SunLight(/* slope= */ 0.9f, /* light= */ 0f, 1f);
  private static final SunLight LOW_SUN = new SunLight(/* slope= */ 0.5f, /* light= */ 1f, 0.85f);
  private static final SunLight NIGHT = new SunLight(LOW_SUN.slope(), /* light= */ 0f, 0f);

  /** The highest tile, a control tower, in the pictures of a set, in tiles. */
  private static final float HIGHEST_TILES = 2.5f;

  private static final float WHOLE = 1000f;

  /** The light where the time of the day does not change it. */
  public static SunLight byDay() {
    return DAY;
  }

  /** The light at {@code mix}. */
  public static SunLight forMix(LightMix mix) {
    SunLight from = forPhase(mix.from());
    SunLight to = forPhase(mix.to());
    float share = mix.toPermille() / WHOLE;
    return new SunLight(
        between(from.slope(), to.slope(), share),
        between(from.light(), to.light(), share),
        between(from.shade(), to.shade(), share));
  }

  /**
   * The height of a tile in pixels of a picture whose tiles are {@code tileSize} pixels large, for
   * a sheet that has no height picture; {@code height} is the one of {@link TileHeights}.
   */
  public static int pixelsOf(int height, int tileSize) {
    return Math.round(height * HIGHEST_TILES * tileSize / TileHeights.MAX_HEIGHT);
  }

  private static SunLight forPhase(DayPhase phase) {
    return switch (phase) {
      case DAY -> DAY;
      case DUSK, DAWN -> LOW_SUN;
      case NIGHT -> NIGHT;
    };
  }

  private static float between(float from, float to, float share) {
    return from + (to - from) * share;
  }
}
