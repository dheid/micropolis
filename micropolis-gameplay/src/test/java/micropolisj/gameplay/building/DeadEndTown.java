package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.DIRT;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.GameMode;

/**
 * A modern {@link ZoneTown} with demand, whose road is a dead end of five tiles that a test may
 * lead to a destination.
 */
final class DeadEndTown {

  private static final int DEMAND = 2_000;
  private static final int ROAD_Y = ZoneTown.Y - 2;
  private static final int ROAD_END = 2;

  @Getter(AccessLevel.PACKAGE)
  private final CityParts parts;

  DeadEndTown(char center) {
    this(center, TownFixture.flatParts(1));
  }

  /** The town on the parts of an empty, flat city, for tests that script the dice. */
  DeadEndTown(char center, CityParts flat) {
    parts = ZoneTown.builtOn(flat, center);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getDemand().setResValve(DEMAND);
    parts.getDemand().setIndValve(DEMAND);
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      parts.getMap().setTile(x, ROAD_Y, DIRT);
    }
    new RoadBuilder(parts).row(ROAD_Y, ZoneTown.X - ROAD_END, ZoneTown.X + ROAD_END);
  }

  /** Puts a destination at the eastern end of the road. */
  void leadTo(char destination) {
    parts.getMap().setTile(ZoneTown.X + ROAD_END + 1, ROAD_Y, destination);
  }

  /** Leaves only the road tile north of the zone, which touches no other road. */
  void cutToStub() {
    for (int x = ZoneTown.X - ROAD_END; x <= ZoneTown.X + ROAD_END; x++) {
      if (x != ZoneTown.X) {
        parts.getMap().setTile(x, ROAD_Y, DIRT);
      }
    }
  }
}
