package micropolisj.gameplay;

import micropolisj.gameplay.tool.MicropolisTool;

/**
 * A powered road side in an otherwise empty city, in which a single zone can be tested. The power
 * plant is far away, so that the zone has valuable, clean land.
 */
public final class ZoneTown {

  /** Center of the zone under test. */
  public static final int X = 40;

  public static final int Y = 23;

  /** Ticks until the zone is powered and has a land value, while demand is still neutral. */
  private static final int SETTLE_TICKS = 56;

  private static final int ZONE_SIZE = 3;
  private static final int PLANT_X = 5;
  private static final int PLANT_Y = 24;
  private static final int WIRE_Y = 25;
  private static final int ROAD_Y = 21;

  private ZoneTown() {}

  /** A town whose zone at {@link #X}, {@link #Y} has the given center tile and is powered. */
  public static CityParts with(long seed, char center) {
    return builtOn(TownFixture.flatParts(seed), center);
  }

  /** The town of {@link #with} on the parts of an empty, flat city. */
  public static CityParts builtOn(CityParts parts, char center) {
    City city = new City(parts);
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, PLANT_X, PLANT_Y);
    for (int x = PLANT_X + ZONE_SIZE; x < X + 10; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, WIRE_Y);
    }
    for (int x = X - 10; x < X + 10; x++) {
      TownFixture.buildOk(city, MicropolisTool.ROADS, x, ROAD_Y);
    }
    set(parts.getMap(), X, Y, center);
    TownFixture.tick(city, SETTLE_TICKS);
    set(parts.getMap(), X, Y, center);
    return parts;
  }

  /** Writes the 3x3 tiles of a zone with the given center tile. */
  public static void set(CityMap map, int x, int y, char center) {
    for (int dy = 0; dy < ZONE_SIZE; dy++) {
      for (int dx = 0; dx < ZONE_SIZE; dx++) {
        map.setTile(x - 1 + dx, y - 1 + dy, (char) (center - 4 + dy * ZONE_SIZE + dx));
      }
    }
  }
}
