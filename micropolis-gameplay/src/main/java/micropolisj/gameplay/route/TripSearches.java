package micropolisj.gameplay.route;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.Maps;
import java.util.EnumSet;
import java.util.Map;
import java.util.function.Function;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.overlay.VisitMap;
import micropolisj.gameplay.setting.CityRule;

/**
 * The one place that turns the rules of the city into the search of a trip: the generator of
 * traffic drives with it and the query tool shows what it finds, so that they cannot drift apart.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class TripSearches {

  private final TripStarts starts;
  private final Map<ZoneType, TripSearch> searches;
  private final CitySettings settings;

  /**
   * The searches of the trips over the roads, jams of the traffic map and visits of the scans, for
   * searching now and then, such as for the query tool.
   */
  public static TripSearches over(
      TripRoads roads, CityMap map, OverlayScans scans, CitySettings settings) {
    return create(
        roads,
        map,
        scans,
        settings,
        grid -> (routes, around, maxSteps) -> routes.search(around, grid, maxSteps));
  }

  /**
   * The same searches for the many trips of the simulation: they find the same routes, with
   * distance fields that they share where that pays.
   */
  public static TripSearches guided(
      TripRoads roads, CityMap map, OverlayScans scans, CitySettings settings) {
    DistanceFields fields = new DistanceFields(map.getWidth(), map.getHeight());
    TripReliefs reliefs = new TripReliefs(map, scans, settings);
    int size = map.getWidth() * map.getHeight();
    return create(roads, map, scans, settings, grid -> new GuidedGrid(grid, fields, reliefs, size));
  }

  private static TripSearches create(
      TripRoads roads,
      CityMap map,
      OverlayScans scans,
      CitySettings settings,
      Function<RouteGrid, TripRouter> routers) {
    VisitMap visits = scans.getVisits();
    return new TripSearches(
        new TripStarts(roads, settings),
        Maps.toMap(
            EnumSet.allOf(ZoneType.class),
            source ->
                new TripSearch(
                    roads.gridFor(source),
                    new CongestedRoads(roads.gridFor(source), map, scans, settings),
                    visits::valueAt,
                    routers)),
        settings);
  }

  /**
   * Searches the route of a trip of the zone with the given center, with the rules of the city.
   *
   * @return the number of cells of the route, start and goal included, 0 when there is none, or -1
   *     when no road touches the zone
   */
  public int searchAround(RouteSearch routes, ZoneType source, int centerX, int centerY) {
    RouteStarts around = starts.around(centerX, centerY);
    if (around.isEmpty()) {
      return -1;
    }
    return checkNotNull(searches.get(source))
        .search(
            routes,
            around,
            TripRoads.MAX_ROUTE_STEPS,
            // cheaper rails count in the same grid as the jams
            settings.has(CityRule.CONGESTION_COSTS) || TripRoads.usesStations(settings),
            sendsOnFromFullDestinations());
  }

  /** Needs visits to be counted, because the visits tell which destination is full. */
  private boolean sendsOnFromFullDestinations() {
    return settings.has(CityRule.FULL_DESTINATIONS) && settings.has(CityRule.VISITS_DRIVE_GROWTH);
  }
}
