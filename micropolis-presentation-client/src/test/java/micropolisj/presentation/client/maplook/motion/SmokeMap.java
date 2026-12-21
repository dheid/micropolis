package micropolisj.presentation.client.maplook.motion;

import micropolisj.foundation.map.TileView;

/** A map of given tiles, everything else dirt. */
final class SmokeMap implements TileView {
  private final char[][] tiles;

  SmokeMap(int width, int height) {
    tiles = new char[height][width];
  }

  SmokeMap set(int x, int y, int tile) {
    tiles[y][x] = (char) tile;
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
    return false;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && xpos < getWidth() && ypos >= 0 && ypos < getHeight();
  }
}
