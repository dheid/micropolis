package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The numbers of the shadows that tall buildings throw in the modern mode: where the sun stands,
 * how far a shadow reaches, how dark it is and how it weakens with the light of the day. The shader
 * walks from a pixel toward the sun over the heights of the tiles ({@link TileHeights}); the
 * decisions live here and the compose module only draws.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BuildingShadow {
  /** How many steps the shader walks toward the sun, which bounds the reach of a shadow. */
  public static final int STEPS = 6;

  /** How far one step goes, in tiles. */
  public static final float STEP_TILES = 0.4f;

  /** How long the shadow of the highest tile (255) would be over the ground, in tiles. */
  public static final float FULL_HEIGHT_LENGTH_TILES = 3f;

  /** How far the end of a shadow fades, in tiles, so that it has no hard edge. */
  public static final float SOFT_TILES = 0.25f;

  /** The most that a shadow darkens a pixel, as the alpha of black. */
  public static final float MAX_SHADE = 0.3f;

  /**
   * Where the sun stands on the screen, as the direction from a place toward it (a unit vector, x
   * to the right and y down): at the upper left, as the classic tiles are lit, so the shadows fall
   * to the lower right.
   */
  public static final float SUN_X = -0.707_106_77f;

  /** See {@link #SUN_X}. */
  public static final float SUN_Y = -0.707_106_77f;

  private static final float WHOLE = 1000f;
  private static final float LOW_SUN = 0.6f;

  /** How strong the shadows are at {@code mix}, from 0 at night to 1 by day. */
  public static float forMix(LightMix mix) {
    float from = forPhase(mix.from());
    float to = forPhase(mix.to());
    return from + (to - from) * mix.toPermille() / WHOLE;
  }

  /** How strong the shadows are in the middle of {@code phase}. */
  public static float forPhase(DayPhase phase) {
    return switch (phase) {
      case DAY -> 1f;
      case DUSK, DAWN -> LOW_SUN;
      case NIGHT -> 0f;
    };
  }
}
