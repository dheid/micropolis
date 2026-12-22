package micropolisj.gameplay.route;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.Maps;
import java.util.EnumSet;
import java.util.Map;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.ZonePerimeter;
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

  private final TripRoads roads;
  private final int width;
  private final Map<ZoneType, TripSearch> searches;
  private final CitySettings settings;

  /** The searches of the trips over the roads, jams of the traffic map and visits of the scans. */
  public static TripSearches over(
      TripRoads roads, CityMap map, OverlayScans scans, CitySettings settings) {
    VisitMap visits = scans.getVisits();
    return new TripSearches(
        roads,
        map.getWidth(),
        Maps.toMap(
            EnumSet.allOf(ZoneType.class),
            source ->
                new TripSearch(
                    roads.gridFor(source),
                    new CongestedRoads(roads.gridFor(source), map, scans, settings),
                    visits::valueAt)),
        settings);
  }

  /**
   * Whether a trip that finds no destination from the first road around its zone is tried from the
   * others. The random walk of the original fails by chance, so it needs cheapest routes.
   */
  static boolean triesEveryRoad(CitySettings settings) {
    return settings.has(CityRule.TRIPS_USE_ALL_ROADS) && settings.has(CityRule.CHEAPEST_ROUTES);
  }

  /**
   * Searches the route of a trip of the zone with the given center, with the rules of the city.
   *
   * @return the number of cells of the route, start and goal included, 0 when there is none, or -1
   *     when no road touches the zone
   */
  public int searchAround(RouteSearch routes, ZoneType source, int centerX, int centerY) {
    int start = roads.startAround(centerX, centerY);
    if (start < 0) {
      return -1;
    }
    int length = search(routes, source, start % width, start / width);
    int place =
        length == 0 && triesEveryRoad(settings) ? roads.nextStart(centerX, centerY, 0, routes) : -1;
    while (place >= 0) {
      length =
          search(
              routes,
              source,
              centerX + ZonePerimeter.columnOffset(place),
              centerY + ZonePerimeter.rowOffset(place));
      place = length == 0 ? roads.nextStart(centerX, centerY, place + 1, routes) : -1;
    }
    return length;
  }

  private int search(RouteSearch routes, ZoneType source, int startX, int startY) {
    return checkNotNull(searches.get(source))
        .search(
            routes,
            startX,
            startY,
            TripRoads.MAX_ROUTE_STEPS,
            settings.has(CityRule.CONGESTION_COSTS),
            sendsOnFromFullDestinations());
  }

  /** Needs visits to be counted, because the visits tell which destination is full. */
  private boolean sendsOnFromFullDestinations() {
    return settings.has(CityRule.FULL_DESTINATIONS) && settings.has(CityRule.VISITS_DRIVE_GROWTH);
  }
}
