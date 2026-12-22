package micropolisj.gameplay.route;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.OverlayScans;

/**
 * The route a trip of a zone would take now, for the query tool. It searches as the generator of
 * traffic does, with its own {@link RouteSearch}, so it changes nothing and draws no random number.
 */
public final class TripRoute {

  private final TripSearches searches;
  private final RouteSearch routes;

  public TripRoute(CityMap map, OverlayScans scans, CitySettings settings) {
    searches = TripSearches.over(TripRoads.forCity(map, settings), map, scans, settings);
    routes = new RouteSearch(map.getWidth(), map.getHeight());
  }

  /**
   * The cells from the road beside the zone to the one beside the destination, given the position
   * of the center of the zone; empty where no road touches the zone or no trip arrives.
   */
  public List<CityLocation> from(ZoneType source, int centerX, int centerY) {
    int length = Math.max(0, searches.searchAround(routes, source, centerX, centerY));
    List<CityLocation> cells = new ArrayList<>(length);
    for (int step = 0; step < length; step++) {
      cells.add(new CityLocation(routes.routeX(step), routes.routeY(step)));
    }
    return List.copyOf(cells);
  }
}
