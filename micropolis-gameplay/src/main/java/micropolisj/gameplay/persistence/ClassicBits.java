package micropolisj.gameplay.persistence;

import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.isAnimated;
import static micropolisj.foundation.map.TileConstants.isCombustible;
import static micropolisj.foundation.map.TileConstants.isConductive;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

/** The flags that the classic game keeps next to a tile number in a cell of its map. */
final class ClassicBits {

  private static final int ZONE_BIT = 1024;
  private static final int ANIMATION_BIT = 2048;
  private static final int BULLDOZABLE_BIT = 4096;
  private static final int BURNABLE_BIT = 8192;
  private static final int CONDUCTIVE_BIT = 16_384;

  /** All flags that are derived from the tile number and therefore not read back. */
  static final int ALL = ZONE_BIT | ANIMATION_BIT | BULLDOZABLE_BIT | BURNABLE_BIT | CONDUCTIVE_BIT;

  private ClassicBits() {}

  /** The cell with the flags of its tile; its number must be one of the classic game. */
  static int add(int tile, boolean dozeable) {
    int number = tile & LOMASK;
    return tile
        | (isConductive(number) ? CONDUCTIVE_BIT : 0)
        | (isCombustible(number) ? BURNABLE_BIT : 0)
        | (dozeable ? BULLDOZABLE_BIT : 0)
        | (isAnimated(number) ? ANIMATION_BIT : 0)
        | (isZoneCenter(number) ? ZONE_BIT : 0);
  }
}
