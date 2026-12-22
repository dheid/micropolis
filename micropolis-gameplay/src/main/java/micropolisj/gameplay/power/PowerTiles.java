package micropolisj.gameplay.power;

import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.isConductive;

import micropolisj.foundation.map.Tiles;

/**
 * What each tile is to the distribution of the power: a conductor or not, and a plant of which
 * capacity. A table by tile number, because every change of a tile is checked.
 */
public final class PowerTiles {

  private static final int[] KINDS_BY_TILE = kinds();

  private PowerTiles() {}

  private static int[] kinds() {
    int[] kinds = new int[Tiles.count()];
    for (int tile = 0; tile < kinds.length; tile++) {
      kinds[tile] = 2 * PlantCount.capacityOf((char) tile) + (isConductive(tile) ? 1 : 0);
    }
    return kinds;
  }

  /** Whether the distribution tells the two tiles apart; flag bits are ignored. */
  public static boolean differ(int oldTile, int newTile) {
    return kindOf(oldTile & NUMBER_MASK) != kindOf(newTile & NUMBER_MASK);
  }

  private static int kindOf(int tile) {
    return tile < KINDS_BY_TILE.length ? KINDS_BY_TILE[tile] : 0;
  }
}
