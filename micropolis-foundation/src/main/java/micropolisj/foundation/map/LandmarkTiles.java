package micropolisj.foundation.map;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * The tiles of the landmarks that a city of the modern mode earns with its classes: decorations of
 * one tile without any effect on the city.
 */
public final class LandmarkTiles {
  public static final char FOUNDERS_STATUE = 1152;
  public static final char GRAND_FOUNTAIN = 1153;
  public static final char CLOCK_TOWER = 1154;
  public static final char TRIUMPHAL_ARCH = 1155;
  public static final char GOLDEN_OBELISK = 1156;

  private LandmarkTiles() {}

  /** Whether the tile, given without its power flag, is one of the landmarks. */
  public static boolean isLandmark(int tile) {
    checkArgument((tile & TileConstants.NUMBER_MASK) == tile);

    return tile >= FOUNDERS_STATUE && tile <= GOLDEN_OBELISK;
  }
}
