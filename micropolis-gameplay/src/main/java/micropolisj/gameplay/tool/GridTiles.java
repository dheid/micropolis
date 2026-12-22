package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.isConductive;

/** Tells whether replacing a tile can change what carries power. */
final class GridTiles {
  private GridTiles() {}

  /** Whether the tile before or the tile after conducts, so that the power lines may differ. */
  static boolean touchesGrid(int before, int after) {
    return isConductive(before) || isConductive(after);
  }
}
