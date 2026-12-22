package micropolisj.foundation.map;

import java.util.Set;

/** A map of 10 × 10 tiles of dirt with water at the given places. */
record DryLandWithWater(Set<CityLocation> water) implements TileView {

  private static final int SIDE = 10;

  @Override
  public int getWidth() {
    return SIDE;
  }

  @Override
  public int getHeight() {
    return SIDE;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return water.contains(new CityLocation(xpos, ypos)) ? TileConstants.RIVER : TileConstants.DIRT;
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return false;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && xpos < SIDE && ypos >= 0 && ypos < SIDE;
  }
}
