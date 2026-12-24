package micropolisj.presentation.client.maplook;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;

/** A small map of given tiles, everything else dirt. */
final class RoadMap implements TileView {
  static final int SIZE = 16;

  private final char[][] tiles = new char[SIZE][SIZE];

  RoadMap set(int x, int y, int tile) {
    tiles[y][x] = (char) tile;
    return this;
  }

  /** A horizontal road from column {@code from} to {@code to} in row {@code y}. */
  RoadMap road(int y, int from, int to) {
    for (int x = from; x <= to; x++) {
      set(x, y, TileConstants.ROADS);
    }
    return this;
  }

  /** The same as {@link #road} with a wide road. */
  RoadMap wideRoad(int y, int from, int to) {
    for (int x = from; x <= to; x++) {
      set(x, y, TileConstants.WIDE_ROADS);
    }
    return this;
  }

  @Override
  public int getWidth() {
    return SIZE;
  }

  @Override
  public int getHeight() {
    return SIZE;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return tiles[ypos][xpos];
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return false;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && xpos < SIZE && ypos >= 0 && ypos < SIZE;
  }
}
