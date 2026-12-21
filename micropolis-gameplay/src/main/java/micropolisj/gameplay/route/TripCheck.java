package micropolisj.gameplay.route;

import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZoneType;

/**
 * Tells whether the trips of a zone can arrive, for the query tool. It searches over the plain
 * roads, so a jam never makes a trip fail, and it changes nothing and draws no random number.
 */
public final class TripCheck {

  private final TripRoads roads;
  private final RouteSearch routes;
  private final int width;

  public TripCheck(TileView map) {
    roads = new TripRoads(map);
    width = map.getWidth();
    routes = new RouteSearch(map.getWidth(), map.getHeight());
  }

  /** How the trips of a zone of the type fare, given the position of its center. */
  public TripOutcome outcomeFor(ZoneType zoneType, int centerX, int centerY) {
    int start = roads.startAround(centerX, centerY);
    if (start < 0) {
      return TripOutcome.NO_ROAD;
    }
    int length =
        routes.search(
            start % width,
            start / width,
            roads.gridFor(zoneType),
            TripRoads.MAX_ROUTE_STEPS * TripRoads.STEP_COST);
    return length > 0 ? TripOutcome.ARRIVED : TripOutcome.NO_DESTINATION;
  }
}
