package micropolisj.presentation.client.district;

import java.util.Arrays;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;

/** A map of bare land on which a test lays other tiles. */
public final class DistrictMap implements TileView {
  private final char[][] tiles;

  public DistrictMap(int width, int height) {
    tiles = new char[height][width];
    for (char[] row : tiles) {
      Arrays.fill(row, TileConstants.DIRT);
    }
  }

  public DistrictMap column(int xpos, char tile) {
    for (char[] row : tiles) {
      row[xpos] = tile;
    }
    return this;
  }

  DistrictMap tile(int xpos, int ypos, char tile) {
    tiles[ypos][xpos] = tile;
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
    return xpos >= 0 && ypos >= 0 && xpos < getWidth() && ypos < getHeight();
  }
}
