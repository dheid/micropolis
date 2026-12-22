package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.DIRT;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;

/** A modern, powered {@link ZoneTown} with high demand, whose road a test may replace. */
final class RoadlessTown {

  private static final int DEMAND = 2_000;
  private static final int ROAD_Y = ZoneTown.Y - 2;

  private RoadlessTown() {}

  static CityParts with(char center, char beside) {
    CityParts parts = ZoneTown.with(41, center);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ true);
    parts.getDemand().setResValve(DEMAND);
    parts.getDemand().setComValve(DEMAND);
    parts.getDemand().setIndValve(DEMAND);
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      parts.getMap().setTile(x, ROAD_Y, beside);
    }
    return parts;
  }

  static CityParts without(char center) {
    return with(center, DIRT);
  }
}
