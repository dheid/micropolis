package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.isRailLine;
import static micropolisj.foundation.map.TileConstants.isRoad;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.setting.CityRule;

/**
 * The roads and rails of a trip with {@link
 * micropolisj.gameplay.setting.CityRule#CONGESTION_COSTS}: a road costs more the busier it is. A
 * rail does so only with {@link CityRule#RAIL_CAPACITY}; otherwise it carries no trips. A road and
 * a rail side by side do not fill each other.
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

  @Override
  public int costOf(int x, int y) {
    int cost = roads.costOf(x, y);
    return cost == 0 ? 0 : cost + densityAt(x, y) / DENSITY_PER_COST;
  }

  private int densityAt(int x, int y) {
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
}
