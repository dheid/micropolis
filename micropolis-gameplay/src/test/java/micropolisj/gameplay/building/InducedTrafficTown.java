package micropolisj.gameplay.building;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * A town of the modern mode with a jammed trunk road between homes in the south and jobs in the
 * north, which gets a parallel road after some years in one of two otherwise equal runs.
 */
final class InducedTrafficTown {

  private static final int TRUNK_X = 30;
  private static final int PARALLEL_X = 34;
  private static final int UPPER_ROAD_Y = 20;
  private static final int LOWER_ROAD_Y = 50;
  private static final int ROAD_FROM_X = 20;
  private static final int ROAD_TO_X = 60;

  /** The lots beside the roads: homes on both sides of the lower, jobs of the upper one. */
  private static final int LOT_X = 26;

  private static final int SHOP_Y = UPPER_ROAD_Y - 2;
  private static final int FACTORY_Y = UPPER_ROAD_Y + 2;
  private static final int NEAR_HOME_Y = LOWER_ROAD_Y - 2;
  private static final int FAR_HOME_Y = LOWER_ROAD_Y + 2;

  private static final int PLANT_X = 15;
  private static final int PLANT_Y = 34;
  private static final int POWER_LINE_X = 18;
  private static final int POWER_LINE_FROM_Y = 15;
  private static final int POWER_LINE_TO_Y = 56;

  /** The junctions at both ends also carry the trips of the side roads. */
  private static final int JUNCTION_TILES = 2;

  private static final int WEEKS_PER_YEAR = 48;
  private static final int YEARS_BEFORE_THE_ROAD = 4;
  private static final int YEARS_AFTER_THE_ROAD = 5;

  private final CityParts parts;
  private final City city;

  private InducedTrafficTown(long seed) {
    parts = TownFixture.flatParts(seed);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().toggleDisasters();
    city = new City(parts);
    supplyPower();
    buildRoads();
    zoneLots();
  }

  /**
   * Lets the town grow, adds the parallel road if wanted and measures the years after it. The
   * traffic is the density of the trunk road, summed over its tiles and every week of a year.
   */
  static InducedTrafficTally measure(long seed, boolean withParallelRoad) {
    InducedTrafficTown town = new InducedTrafficTown(seed);
    for (int year = 0; year < YEARS_BEFORE_THE_ROAD; year++) {
      town.passYear();
    }
    if (withParallelRoad) {
      town.road(PARALLEL_X, UPPER_ROAD_Y, PARALLEL_X, LOWER_ROAD_Y);
    }
    int firstYear = town.passYear();
    int lastYear = firstYear;
    for (int year = 1; year < YEARS_AFTER_THE_ROAD; year++) {
      lastYear = town.passYear();
    }
    return new InducedTrafficTally(
        firstYear, lastYear, town.parts.getDemand().getTotalPopulation());
  }

  private void supplyPower() {
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, PLANT_X, PLANT_Y);
    for (int y = POWER_LINE_FROM_Y; y <= POWER_LINE_TO_Y; y++) {
      TownFixture.build(city, MicropolisTool.WIRE, POWER_LINE_X, y);
    }
    for (int y : new int[] {SHOP_Y, FACTORY_Y, NEAR_HOME_Y, FAR_HOME_Y}) {
      for (int x = POWER_LINE_X + 1; x < LOT_X - 1; x++) {
        TownFixture.buildOk(city, MicropolisTool.WIRE, x, y);
      }
    }
  }

  private void buildRoads() {
    road(ROAD_FROM_X, UPPER_ROAD_Y, ROAD_TO_X, UPPER_ROAD_Y);
    road(ROAD_FROM_X, LOWER_ROAD_Y, ROAD_TO_X, LOWER_ROAD_Y);
    road(TRUNK_X, UPPER_ROAD_Y, TRUNK_X, LOWER_ROAD_Y);
  }

  /** Where the road joins another, the tool finds a road already, which is fine. */
  private void road(int fromX, int fromY, int toX, int toY) {
    for (int x = fromX; x <= toX; x++) {
      for (int y = fromY; y <= toY; y++) {
        TownFixture.build(city, MicropolisTool.ROADS, x, y);
      }
    }
  }

  private void zoneLots() {
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, LOT_X, NEAR_HOME_Y);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, LOT_X, FAR_HOME_Y);
    TownFixture.buildOk(city, MicropolisTool.COMMERCIAL, LOT_X, SHOP_Y);
    TownFixture.buildOk(city, MicropolisTool.INDUSTRIAL, LOT_X, FACTORY_Y);
  }

  private int passYear() {
    int traffic = 0;
    for (int week = 0; week < WEEKS_PER_YEAR; week++) {
      passWeek();
      traffic += trunkTraffic();
    }
    return traffic;
  }

  private void passWeek() {
    int next = parts.getClock().getCityTime() + 1;
    while (parts.getClock().getCityTime() < next) {
      city.getSimulation().step().animate();
    }
  }

  private int trunkTraffic() {
    int traffic = 0;
    for (int y = UPPER_ROAD_Y + JUNCTION_TILES; y <= LOWER_ROAD_Y - JUNCTION_TILES; y++) {
      traffic += parts.getScans().getTrafficDensity(TRUNK_X, y);
    }
    return traffic;
  }
}
