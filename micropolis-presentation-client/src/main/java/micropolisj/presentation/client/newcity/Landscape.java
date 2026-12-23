package micropolisj.presentation.client.newcity;

import static micropolisj.foundation.map.TileConstants.isWater;

import java.util.stream.IntStream;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.generation.TerrainShares;

/** What the land of a generated map looks like, which the name of its city speaks of. */
enum Landscape {
  ISLAND,
  WATERSIDE,
  FOREST,
  PLAIN;

  // measured over 2000 generated maps, so that forest, waterside and plain are about equally
  // frequent
  private static final int FOREST_PERCENT = 27;
  private static final int WATERSIDE_PERCENT = 24;

  static Landscape ofTiles(TileView tiles) {
    if (isSurroundedByWater(tiles)) {
      return ISLAND;
    }
    TerrainShares shares = TerrainShares.ofTiles(tiles);
    if (shares.forest() >= FOREST_PERCENT) {
      return FOREST;
    }
    return shares.water() >= WATERSIDE_PERCENT ? WATERSIDE : PLAIN;
  }

  private static boolean isSurroundedByWater(TileView tiles) {
    int right = tiles.getWidth() - 1;
    int bottom = tiles.getHeight() - 1;
    return IntStream.rangeClosed(0, right)
            .allMatch(x -> isWater(tiles.getTile(x, 0)) && isWater(tiles.getTile(x, bottom)))
        && IntStream.rangeClosed(0, bottom)
            .allMatch(y -> isWater(tiles.getTile(0, y)) && isWater(tiles.getTile(right, y)));
  }
}
