package micropolisj.presentation.client.maplook.light;

import micropolisj.foundation.map.TileView;

/** A map of given tiles with a power bit of its own for each, everything else dirt. */
final class ZoneMap implements TileView {
  private static final int ZONE_SIZE = 3;

  private final char[][] tiles;
  private final boolean[][] powered;

  ZoneMap(int width, int height) {
    tiles = new char[height][width];
    powered = new boolean[height][width];
  }

  ZoneMap set(int x, int y, int tile) {
    tiles[y][x] = (char) tile;
    return this;
  }

  /** Puts the 3x3 zone whose center tile is {@code center} with its middle at x and y. */
  ZoneMap zone(int x, int y, int center) {
    int first = center - (ZONE_SIZE * ZONE_SIZE) / 2;
    for (int row = 0; row < ZONE_SIZE; row++) {
      for (int column = 0; column < ZONE_SIZE; column++) {
        set(x - 1 + column, y - 1 + row, first + row * ZONE_SIZE + column);
      }
    }
    return this;
  }

  ZoneMap power(int x, int y, boolean on) {
    powered[y][x] = on;
    return this;
  }

  @Override
  public int getWidth() {
    return tiles[0].length;
  }

  @Override
  public int getHeight() {
    return tiles.length;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return tiles[ypos][xpos];
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return powered[ypos][xpos];
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && xpos < getWidth() && ypos >= 0 && ypos < getHeight();
  }
}
