package micropolisj.gameplay.route;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.ZonePerimeter;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;

/**
 * Where the trips of a zone may start: on every road and rail around it with {@link
 * CityRule#TRIPS_USE_ALL_ROADS}, so that a second street beside the zone takes trips off the first,
 * otherwise only on the first one, as in the original. The stations that people walk to follow the
 * roads.
 */
@RequiredArgsConstructor
final class TripStarts {

  private final TripRoads roads;
  private final CitySettings settings;
  private final RouteStarts starts =
      new RouteStarts(ZonePerimeter.SIZE + StationWalks.MOST_STATIONS);

  /** The starts around the zone with the given center, valid until the next call. */
  RouteStarts around(int centerX, int centerY) {
    starts.clear();
    boolean everyRoad = usesEveryRoad();
    for (int place = 0; place < ZonePerimeter.SIZE; place++) {
      int x = centerX + ZonePerimeter.columnOffset(place);
      int y = centerY + ZonePerimeter.rowOffset(place);
      if (roads.isStart(x, y) && (everyRoad || starts.isEmpty())) {
        starts.add(x, y);
      }
    }
    addStations(centerX, centerY, everyRoad);
    return starts;
  }

  /** Only the overlapping stations of a damaged file are more than fit; the rest is left out. */
  private void addStations(int centerX, int centerY, boolean all) {
    StationWalks walks = roads.getWalks();
    int station = walks.nextStation(centerX, centerY, StationWalks.NONE);
    while (station != StationWalks.NONE && !starts.isFull() && (all || starts.isEmpty())) {
      starts.add(
          walks.columnOf(station),
          walks.rowOf(station),
          walks.tilesToZone(station, centerX, centerY));
      station = walks.nextStation(centerX, centerY, station);
    }
  }

  /** The random walk of the original has one start, so the rule needs cheapest routes. */
  private boolean usesEveryRoad() {
    return settings.has(CityRule.TRIPS_USE_ALL_ROADS) && settings.has(CityRule.CHEAPEST_ROUTES);
  }
}
