package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.LASTRAIL;
import static micropolisj.foundation.map.TileConstants.POWERBASE;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.ROADBASE;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.route.RouteGrid;
import micropolisj.gameplay.setting.CityRule;

/**
 * The roads and rails of a trip with {@link
 * micropolisj.gameplay.setting.CityRule#CONGESTION_COSTS}: a road costs more the busier it is. A
 * rail does so only with {@link CityRule#RAIL_CAPACITY}; otherwise it carries no trips and costs
 * the same beside a jam, whose cell of the traffic map it can share.
 */
@RequiredArgsConstructor
final class CongestedRoads implements RouteGrid {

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
  static boolean carriesTraffic(int tile) {
    return tile >= ROADBASE && tile < POWERBASE;
  }

  /**
   * Whether trips count on a tile of rail, a line with a capacity: any rail, power crossings too.
   */
  static boolean isRail(int tile) {
    return tile >= RAILHPOWERV && tile <= LASTRAIL;
  }

  @Override
  public int costOf(int x, int y) {
    int cost = roads.costOf(x, y);
    if (cost == 0 || !isBusy(map.getTile(x, y))) {
      return cost;
    }
    return cost + scans.getTrafficDensity(x, y) / DENSITY_PER_COST;
  }

  private boolean isBusy(int tile) {
    return carriesTraffic(tile) || (isRail(tile) && settings.has(CityRule.RAIL_CAPACITY));
  }

  @Override
  public boolean isGoal(int x, int y) {
    return roads.isGoal(x, y);
  }
}
