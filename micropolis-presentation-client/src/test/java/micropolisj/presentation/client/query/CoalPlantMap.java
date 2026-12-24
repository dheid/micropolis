package micropolisj.presentation.client.query;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;

/** A map of bare land with one coal power plant, 4 by 4 tiles, whose top left tile is at 10, 20. */
final class CoalPlantMap implements TileView {

  static final int LEFT = 10;
  static final int TOP = 20;
  static final int EDGE = 4;

  @Override
  public int getWidth() {
    return 40;
  }

  @Override
  public int getHeight() {
    return 30;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    int column = xpos - LEFT;
    int row = ypos - TOP;
    boolean isPlant = column >= 0 && column < EDGE && row >= 0 && row < EDGE;
    // the center of a building is its second column and row
    int first = TileConstants.POWERPLANT - EDGE - 1;
    return isPlant ? (char) (first + row * EDGE + column) : TileConstants.DIRT;
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return true;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && xpos < getWidth() && ypos >= 0 && ypos < getHeight();
  }
}
