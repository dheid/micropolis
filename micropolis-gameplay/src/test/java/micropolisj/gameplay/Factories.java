package micropolisj.gameplay;

import micropolisj.foundation.map.TileConstants;

/** Puts what pollutes onto a test city, which the tools only build as empty zones. */
public final class Factories {

  private Factories() {}

  /** Puts a smoking factory tile of an industrial zone onto the tile at {@code x}, {@code y}. */
  public static void place(City city, int x, int y) {
    for (int tile = 0; tile <= TileConstants.LOMASK; tile++) {
      if (TileConstants.isIndustrialZone(tile) && TileConstants.getPollutionValue(tile) > 0) {
        city.getCityMap().setTile(x, y, (char) tile);
        return;
      }
    }
    throw new IllegalStateException("no polluting industrial tile");
  }
}
