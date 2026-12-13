package micropolisj.engine;

import micropolisj.engine.tool.MicropolisTool;

/**
 * A powered road side in an otherwise empty city, in which a single zone can be tested. The power
 * plant is far away, so that the zone has valuable, clean land.
 */
final class ZoneTown {

  /** Center of the zone under test. */
  static final int X = 40;

  static final int Y = 23;

  /** Ticks until the zone is powered and has a land value, while demand is still neutral. */
  private static final int SETTLE_TICKS = 56;

  private static final int ZONE_SIZE = 3;
  private static final int PLANT_X = 5;
  private static final int PLANT_Y = 24;
  private static final int WIRE_Y = 25;
  private static final int ROAD_Y = 21;

  private ZoneTown() {}

  /** A town whose zone at {@link #X}, {@link #Y} has the given center tile and is powered. */
  static Micropolis with(long seed, char center) {
    Micropolis city = TestTown.flatCity(seed);
    TestTown.buildOk(city, MicropolisTool.POWERPLANT, PLANT_X, PLANT_Y);
    for (int x = PLANT_X + ZONE_SIZE; x < X + 10; x++) {
      TestTown.buildOk(city, MicropolisTool.WIRE, x, WIRE_Y);
    }
    for (int x = X - 10; x < X + 10; x++) {
      TestTown.buildOk(city, MicropolisTool.ROADS, x, ROAD_Y);
    }
    set(city, X, Y, center);
    TestTown.tick(city, SETTLE_TICKS);
    set(city, X, Y, center);
    return city;
  }

  /** Writes the 3x3 tiles of a zone with the given center tile. */
  static void set(Micropolis city, int x, int y, char center) {
    for (int dy = 0; dy < ZONE_SIZE; dy++) {
      for (int dx = 0; dx < ZONE_SIZE; dx++) {
        city.setTile(x - 1 + dx, y - 1 + dy, (char) (center - 4 + dy * ZONE_SIZE + dx));
      }
    }
  }
}
