package micropolisj.gameplay.generation;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.WOODS_LOW;
import static micropolisj.foundation.map.TileConstants.isTree;

import micropolisj.foundation.map.TileView;

/**
 * The shares of water, forest and land of a map in whole percent. Land is the remainder, so that
 * the three always add up to 100.
 */
public record TerrainShares(int water, int forest, int land) {
  private static final int WHOLE = 100;

  /** The shares of the tiles of a map; water is what the map generator treats as water. */
  public static TerrainShares ofTiles(TileView tiles) {
    int waterTiles = 0;
    int forestTiles = 0;
    for (int y = 0; y < tiles.getHeight(); y++) {
      for (int x = 0; x < tiles.getWidth(); x++) {
        char tile = tiles.getTile(x, y);
        if (tile >= RIVER && tile < WOODS_LOW) {
          waterTiles++;
        } else if (isTree(tile)) {
          forestTiles++;
        }
      }
    }
    int size = tiles.getWidth() * tiles.getHeight();
    int water = percent(waterTiles, size);
    int forest = Math.min(percent(forestTiles, size), WHOLE - water);
    return new TerrainShares(water, forest, WHOLE - water - forest);
  }

  private static int percent(int count, int size) {
    return Math.round((float) WHOLE * count / size);
  }
}
