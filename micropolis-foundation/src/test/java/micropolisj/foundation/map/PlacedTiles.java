package micropolisj.foundation.map;

import java.util.Map;

/** Bare land of 20 by 20 tiles with other tiles at some places. */
record PlacedTiles(Map<CityLocation, Character> placed) implements TileView {
  private static final int EDGE = 20;

  @Override
  public int getWidth() {
    return EDGE;
  }

  @Override
  public int getHeight() {
    return EDGE;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return placed.getOrDefault(new CityLocation(xpos, ypos), TileConstants.DIRT);
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return false;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && xpos < EDGE && ypos >= 0 && ypos < EDGE;
  }
}
