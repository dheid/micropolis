package micropolisj.gameplay;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;

/** A plant that supplies ten zones over one line, which can be cut before the last four. */
final class CutTown {

  private static final int ZONE_Y = 23;
  private static final int WIRE_Y = 25;
  private static final int CUT_X = 47;
  private static final int ZONES = 10;
  private static final int FIRST_CUT_OFF = 6;

  /** Sixteen steps of two frames each. */
  private static final int TICKS_PER_WEEK = 32;

  private CutTown() {}

  static City build(GameMode mode) {
    CityParts parts = FlatParts.drawing(new Random(1));
    parts.getSettings().setMode(mode);
    City city = new City(parts);
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, 20, 24);
    for (int x = 23; x <= zoneX(ZONES - 1); x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, WIRE_Y);
    }
    for (int zone = 0; zone < ZONES; zone++) {
      TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, zoneX(zone), ZONE_Y);
    }
    return city;
  }

  private static int zoneX(int zone) {
    return 25 + 4 * zone;
  }

  static void weeks(City city, int weeks) {
    TownFixture.tick(city, weeks * TICKS_PER_WEEK);
  }

  static void cut(City city) {
    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, CUT_X, WIRE_Y);
  }

  static List<CityLocation> cutOffZones() {
    return IntStream.range(FIRST_CUT_OFF, ZONES)
        .mapToObj(zone -> new CityLocation(zoneX(zone), ZONE_Y))
        .toList();
  }
}
