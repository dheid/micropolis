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
    return !roads.getNetworks().isRailOnly(x, y)
        && (roads.isBesideDestination(source, x, y)
            || roads.getWalks().tilesToDestination(source, x, y) > 0);
  }

  @Override
  public int goalWalkOf(int x, int y) {
    return roads.isBesideDestination(source, x, y)
        ? 0
        : roads.getWalks().tilesToDestination(source, x, y);
  }

  @Override
  public boolean canStep(int from, int to) {
    return roads.getNetworks().connects(from, to);
  }

  @Override
  public boolean isCrossing(int x, int y) {
    return roads.getNetworks().isCrossing(x, y);
  }
}
