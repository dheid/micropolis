package micropolisj.gameplay.route;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.Maps;
import java.util.EnumSet;
import java.util.Map;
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

  /** The searches of the trips over the roads, jams of the traffic map and visits of the scans. */
  public static TripSearches over(
      TripRoads roads, CityMap map, OverlayScans scans, CitySettings settings) {
    VisitMap visits = scans.getVisits();
    return new TripSearches(
        new TripStarts(roads, settings),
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
            settings.has(CityRule.CONGESTION_COSTS),
            sendsOnFromFullDestinations());
  }

  /** Needs visits to be counted, because the visits tell which destination is full. */
  private boolean sendsOnFromFullDestinations() {
    return settings.has(CityRule.FULL_DESTINATIONS) && settings.has(CityRule.VISITS_DRIVE_GROWTH);
  }
}
