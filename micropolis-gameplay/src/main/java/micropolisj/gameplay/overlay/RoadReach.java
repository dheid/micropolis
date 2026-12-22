package micropolisj.gameplay.overlay;

import micropolisj.gameplay.CityMap;

/** Spreads the strength of a station along the roads that a {@link RoadSearch} finds. */
final class RoadReach implements StrengthSpread {

  private final RoadSearch roads;

  RoadReach(int width, int height) {
    roads = new RoadSearch(width, height);
  }

  /**
   * Gives each cell of the target the strength of the closest road tile in it that the station at
   * the given position reaches, falling with the distance, and the cell of the station its full
   * strength. A larger value in a cell stays.
   */
  @Override
  public void spread(CityMap map, int xpos, int ypos, int strength, OverlayGrid target) {
    raise(target, xpos, ypos, strength);
    roads.find(map, xpos, ypos);
    for (int i = 0; i < roads.getCount(); i++) {
      int value = strength * (RoadSearch.MAX_STEPS - roads.depthAt(i)) / RoadSearch.MAX_STEPS;
      raise(target, roads.columnAt(i), roads.rowAt(i), value);
    }
  }

  private static void raise(OverlayGrid target, int x, int y, int value) {
    if (value > target.valueAt(x, y)) {
      target.setValue(x, y, value);
    }
  }
}
