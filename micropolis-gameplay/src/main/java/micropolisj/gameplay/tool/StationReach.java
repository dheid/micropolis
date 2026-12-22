package micropolisj.gameplay.tool;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.overlay.RoadSearch;
import micropolisj.gameplay.setting.CityRule;

/**
 * The roads a police or fire station would reach, so that the player sees them before paying for
 * the station. It searches as the simulation does when it spreads the coverage.
 */
public final class StationReach {

  private final TileView tiles;
  private final BooleanSupplier alongRoads;
  private final RoadSearch search;

  public StationReach(ToolTarget target) {
    tiles = target;
    alongRoads = () -> target.hasRule(CityRule.ROAD_BOUND_COVERAGE);
    search = new RoadSearch(target.getWidth(), target.getHeight());
  }

  /**
   * The road tiles reached by a station with its center at the given place, the closest first; none
   * while {@link CityRule#ROAD_BOUND_COVERAGE} is off.
   */
  public Set<CityLocation> roadsFrom(int xpos, int ypos) {
    if (!alongRoads.getAsBoolean()) {
      return ImmutableSet.of();
    }
    search.find(tiles, xpos, ypos);
    return IntStream.range(0, search.getCount())
        .mapToObj(i -> new CityLocation(search.columnAt(i), search.rowAt(i)))
        .collect(ImmutableSet.toImmutableSet());
  }
}
