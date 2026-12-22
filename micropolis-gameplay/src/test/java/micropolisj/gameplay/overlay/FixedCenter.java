package micropolisj.gameplay.overlay;

import micropolisj.foundation.view.CityCenter;

/** A center of the city that stays where a test puts it. */
record FixedCenter(int column, int row) implements CityCenter {
  @Override
  public int getCenterX() {
    return column;
  }

  @Override
  public int getCenterY() {
    return row;
  }
}
