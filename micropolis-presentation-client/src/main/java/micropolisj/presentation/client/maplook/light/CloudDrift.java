package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The numbers of the shadows of clouds that drift slowly over the map in the modern mode, as on a
 * summer day seen from a plane. The shader makes the patches from two octaves of value noise over
 * the position on the map plus the offset of the field; the decisions live here and the compose
 * module only draws.
 *
 * <p>The field moves with the wind of the simulation ({@link CloudCourse}) at {@link
 * #TILES_PER_MINUTE}. The noise repeats every {@link #PATTERN_TILES} tiles.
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

  /**
   * The density of the noise below which there is no cloud; about a third of the map lies above it.
   */
  public static final float COVER_FROM = 0.55f;

  /** The density of the noise from which a cloud is at its darkest; the edge between is soft. */
  public static final float COVER_TO = 0.67f;

  /** After this time the clock of the clouds starts again at 0; {@link CloudCourse} goes on. */
  public static final int PERIOD_MILLIS = 6_400_000;

  private static final float MILLIS_PER_MINUTE = 60_000f;

  /** How far the field moves in {@code millis}, in tiles. */
  public static float offsetTiles(int millis) {
    return millis * TILES_PER_MINUTE / MILLIS_PER_MINUTE;
  }

  /** How dark the shade is, as the alpha of black, where a cloud has {@code density} (0 to 1). */
  public static float shadeOf(float density) {
    return MAX_SHADE * Math.clamp(density, 0f, 1f);
  }
}
