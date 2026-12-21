package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The numbers of the shadows of clouds that drift slowly over the map in the modern mode, as on a
 * summer day seen from a plane. The shader makes the patches from two octaves of value noise over
 * the position on the map plus the offset of the field; the decisions live here and the compose
 * module only draws.
 *
 * <p>The field moves in one fixed direction ({@link #WIND_X}, {@link #WIND_Y}) at {@link
 * #TILES_PER_MINUTE}. The noise repeats every {@link #PATTERN_TILES} tiles, and {@link
 * #PERIOD_MILLIS} is the time the field needs to move by a whole number of patterns along both
 * axes, so that a clock that comes round at the period shows no jump.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CloudDrift {
  /** How fast the field of clouds moves. */
  public static final int TILES_PER_MINUTE = 6;

  /** The darkest shade of a cloud, as the alpha of black. */
  public static final float MAX_SHADE = 0.18f;

  /** How many frames a second the drift asks for; so slow a motion needs no more. */
  public static final int CLOUD_FRAMES_PER_SECOND = 4;

  /** The size of a cell of the coarse octave of the noise, in tiles. */
  public static final int CELL_TILES = 16;

  /** How many cells of the coarse octave the noise has before it repeats. */
  public static final int CELLS_PER_PATTERN = 8;

  /** How many tiles the noise has before it repeats, in each direction. */
  public static final int PATTERN_TILES = CELL_TILES * CELLS_PER_PATTERN;

  /** The direction of the wind, a unit vector (x to the right, y down): to the lower right. */
  public static final float WIND_X = 0.8f;

  /** See {@link #WIND_X}. */
  public static final float WIND_Y = 0.6f;

  /**
   * The density of the noise below which there is no cloud; about a third of the map lies above it.
   */
  public static final float COVER_FROM = 0.55f;

  /** The density of the noise from which a cloud is at its darkest; the edge between is soft. */
  public static final float COVER_TO = 0.67f;

  /**
   * After this time the field has moved by a whole number of patterns along both axes: 640 tiles,
   * which is 5 patterns along x (512 tiles) and 3 along y (384 tiles).
   */
  public static final int PERIOD_MILLIS = 6_400_000;

  private static final float MILLIS_PER_MINUTE = 60_000f;

  /** How far the field has moved along the wind after {@code millis}, in tiles. */
  public static float offsetTiles(int millis) {
    return millis * TILES_PER_MINUTE / MILLIS_PER_MINUTE;
  }

  /** How far the field has moved to the right after {@code millis}, in tiles. */
  public static float offsetX(int millis) {
    return offsetTiles(millis) * WIND_X;
  }

  /** How far the field has moved down after {@code millis}, in tiles. */
  public static float offsetY(int millis) {
    return offsetTiles(millis) * WIND_Y;
  }

  /** How dark the shade is, as the alpha of black, where a cloud has {@code density} (0 to 1). */
  public static float shadeOf(float density) {
    return MAX_SHADE * Math.clamp(density, 0f, 1f);
  }
}
