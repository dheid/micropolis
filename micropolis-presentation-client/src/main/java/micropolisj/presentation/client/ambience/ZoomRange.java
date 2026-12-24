package micropolisj.presentation.client.ambience;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * How close the player looks at the city. It decides which sounds are heard, not only how loud:
 * from afar everything melts into one hum, in between each district has its loops, and close up few
 * loops leave room for the small sounds of single places.
 */
@Getter
@RequiredArgsConstructor
enum ZoomRange {
  FAR(0, 0, 0, 2),
  MIDDLE(1, 0.6f, 2, 5),
  NEAR(0.7f, 1, 1, 3);

  /** The largest tiles, in pixels, of the two smallest zoom levels. */
  private static final int LARGEST_FAR_TILE = 12;

  /** The smallest tiles, in pixels, of the three largest zoom levels. */
  private static final int SMALLEST_NEAR_TILE = 48;

  /** The level of the loops of the districts. */
  private final float districts;

  /** The level of single sounds. */
  private final float singles;

  /** How many times longer than close up the gaps between the same single sounds are. */
  private final int gapFactor;

  /** How many loops are heard at most. */
  private final int maxLoops;

  /** The range of a zoom, also of one that a glide passes through. */
  static ZoomRange fromTileSize(int tileSize) {
    if (tileSize <= LARGEST_FAR_TILE) {
      return FAR;
    }
    return tileSize < SMALLEST_NEAR_TILE ? MIDDLE : NEAR;
  }
}
