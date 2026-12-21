package micropolisj.gameplay.route;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.ZoneType;

/** The roads and rails a trip from a zone of one type can take, and where it ends. */
@RequiredArgsConstructor
final class TripGrid implements RouteGrid {

  private final TripRoads roads;
  private final ZoneType source;

  @Override
  public int costOf(int x, int y) {
    return roads.isPassable(x, y) ? TripRoads.STEP_COST : 0;
  }

  @Override
  public boolean isGoal(int x, int y) {
    return roads.isBesideDestination(source, x, y);
  }
}
