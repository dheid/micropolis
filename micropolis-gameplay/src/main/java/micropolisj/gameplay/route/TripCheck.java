package micropolisj.gameplay.route;

import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CitySettings;

/**
 * Tells whether the trips of a zone can arrive, for the query tool. It searches over the plain
 * roads, so a jam never makes a trip fail, and it changes nothing and draws no random number.
 */
public final class TripCheck {

  private final TripRoads roads;
  private final TripStarts starts;
  private final RouteSearch routes;

  public TripCheck(TileView map, CitySettings settings) {
    roads = TripRoads.forCity(map, settings);
    starts = new TripStarts(roads, settings);
    routes = new RouteSearch(map.getWidth(), map.getHeight());
  }

  /** How the trips of a zone of the type fare, given the position of its center. */
  public TripOutcome outcomeFor(ZoneType zoneType, int centerX, int centerY) {
    RouteStarts around = starts.around(centerX, centerY);
    if (around.isEmpty()) {
      return TripOutcome.NO_ROAD;
    }
    int length = routes.search(around, roads.gridFor(zoneType), TripRoads.MAX_ROUTE_STEPS);
    return length > 0 ? TripOutcome.ARRIVED : TripOutcome.NO_DESTINATION;
  }
}
