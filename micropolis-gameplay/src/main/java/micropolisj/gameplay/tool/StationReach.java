package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.overlay.RoadSearch;
import micropolisj.gameplay.route.StationWalks;
import micropolisj.gameplay.route.TripSource;
import micropolisj.gameplay.setting.CityRule;

/**
 * The roads a police or fire station would reach and the zones a train station would serve, so that
 * the player sees them before paying for the station. It searches as the simulation does.
 */
public final class StationReach {

  private final TileView tiles;
  private final BooleanSupplier alongRoads;
  private final BooleanSupplier onFoot;
  private final RoadSearch search;

  public StationReach(ToolTarget target) {
    tiles = target;
    alongRoads = () -> target.hasRule(CityRule.ROAD_BOUND_COVERAGE);
    onFoot = () -> StationWalks.areAllowed(target::hasRule);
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

  /**
   * The centers of the residential, commercial and industrial zones that a train station with its
   * center at the given place would serve on foot, row by row; none while {@link
   * CityRule#WALK_TO_STATIONS} has no effect.
   */
  public Set<CityLocation> zonesAround(int xpos, int ypos) {
    if (!onFoot.getAsBoolean()) {
      return ImmutableSet.of();
    }
    return IntStream.rangeClosed(ypos - StationWalks.CENTER_REACH, ypos + StationWalks.CENTER_REACH)
        .boxed()
        .flatMap(y -> zonesOfRow(xpos, y))
        .collect(ImmutableSet.toImmutableSet());
  }

  private Stream<CityLocation> zonesOfRow(int xpos, int y) {
    return IntStream.rangeClosed(xpos - StationWalks.CENTER_REACH, xpos + StationWalks.CENTER_REACH)
        .filter(x -> isTripZone(x, y))
        .mapToObj(x -> new CityLocation(x, y));
  }

  private boolean isTripZone(int x, int y) {
    return tiles.testBounds(x, y)
        && isZoneCenter(tiles.getTile(x, y))
        && TripSource.sourceOf(tiles.getTile(x, y)).isPresent();
  }
}
