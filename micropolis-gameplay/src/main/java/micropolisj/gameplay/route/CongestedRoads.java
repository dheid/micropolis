package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.isRailLine;
import static micropolisj.foundation.map.TileConstants.isRoad;
import static micropolisj.foundation.map.TileConstants.isWideRoad;
import static micropolisj.foundation.map.TripTiles.isLevelCrossing;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.setting.CityRule;

/**
 * The roads and rails of a trip with {@link
 * micropolisj.gameplay.setting.CityRule#CONGESTION_COSTS}: a road costs more the busier it is. A
 * rail does so only with {@link CityRule#RAIL_CAPACITY}; otherwise it carries no trips. A road and
 * a rail side by side do not fill each other. A wide road is cheaper with {@link
 * CityRule#WIDE_ROADS}, a rail with {@link CityRule#TRAIN_STATIONS}. Only this grid knows that: the
 * plain one, which searches where this one finds nothing, costs every tile the same, so neither
 * ever puts a destination out of reach.
 */
@RequiredArgsConstructor
public final class CongestedRoads implements RouteGrid {

  /**
   * The traffic density that adds 1 to the cost of a road. A jam has a density of 240 and so adds
   * 30 to the 10 of an empty tile: a jammed road costs four times an empty one.
   */
  private static final int DENSITY_PER_COST = 8;

  private final RouteGrid roads;
  private final CityMap map;
  private final OverlayScans scans;

  private final CitySettings settings;

  /** Whether trips count on a tile and fill the traffic map: a road, not a rail. */
  public static boolean carriesTraffic(int tile) {
    return isRoad(tile);
  }

  /**
   * Whether trips count on a tile of rail, a line with a capacity: any rail, power crossings too.
   */
  public static boolean isRail(int tile) {
    return isRailLine(tile);
  }

  /**
   * Whether trips treat the tile as a wide road: they prefer it and fill it a quarter as much. That
   * takes cheapest routes and congestion costs, without which a wide road only looks different.
   */
  public static boolean isWideForTrips(int tile, CitySettings settings) {
    return isWideRoad(tile)
        && settings.has(CityRule.WIDE_ROADS)
        && settings.has(CityRule.CHEAPEST_ROUTES)
        && settings.has(CityRule.CONGESTION_COSTS);
  }

  @Override
  public int costOf(int x, int y) {
    int cost = roads.costOf(x, y);
    return cost == 0 ? 0 : stepCost(x, y, cost) + densityAt(x, y) / DENSITY_PER_COST;
  }

  private int stepCost(int x, int y, int plain) {
    int tile = map.getTile(x, y);
    if (isWideForTrips(tile, settings)) {
      return TripRoads.WIDE_STEP_COST;
    }
    boolean fast = isRail(tile) && !isLevelCrossing(tile) && usesStations();
    return fast ? TripRoads.RAIL_STEP_COST : plain;
  }

  /** A train passes a crossing for the cost of a rail, not of the road it crosses. */
  @Override
  public int secondCostOf(int x, int y) {
    return TripRoads.RAIL_STEP_COST + densityAt(x, y) / DENSITY_PER_COST;
  }

  private boolean usesStations() {
    return TripRoads.usesStations(settings);
  }

  /** With stations this grid searches without congestion costs too, then for the cheaper rails. */
  private int densityAt(int x, int y) {
    if (usesStations() && !settings.has(CityRule.CONGESTION_COSTS)) {
      return 0;
    }
    int tile = map.getTile(x, y);
    if (carriesTraffic(tile)) {
      return scans.getTrafficDensity(x, y);
    }
    boolean fills = isRail(tile) && settings.has(CityRule.RAIL_CAPACITY);
    return fills ? scans.getRailDensity().valueAt(x, y) : 0;
  }

  @Override
  public boolean isGoal(int x, int y) {
    return roads.isGoal(x, y);
  }

  @Override
  public int goalWalkOf(int x, int y) {
    return roads.goalWalkOf(x, y);
  }

  /** Walking is slower than any road, so that a road is worth building where trips are short. */
  @Override
  public int walkCostOf(int tiles) {
    return tiles * TripRoads.WALK_STEP_COST;
  }

  @Override
  public boolean canStep(int from, int to) {
    return roads.canStep(from, to);
  }

  @Override
  public boolean isCrossing(int x, int y) {
    return roads.isCrossing(x, y);
  }
}
