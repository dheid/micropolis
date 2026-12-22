package micropolisj.gameplay.route;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZonePerimeter;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CitySettings;

/**
 * Tells whether the trips of a zone can arrive, for the query tool. It searches over the plain
 * roads, so a jam never makes a trip fail, and it changes nothing and draws no random number.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class TripCheck {

  private final TripRoads roads;
  private final RouteSearch routes;
  private final int width;
  private final CitySettings settings;

  public TripCheck(TileView map, CitySettings settings) {
    this(
        new TripRoads(map),
        new RouteSearch(map.getWidth(), map.getHeight()),
        map.getWidth(),
        settings);
  }

  /** How the trips of a zone of the type fare, given the position of its center. */
  public TripOutcome outcomeFor(ZoneType zoneType, int centerX, int centerY) {
    int start = roads.startAround(centerX, centerY);
    if (start < 0) {
      return TripOutcome.NO_ROAD;
    }
    int length = search(zoneType, start % width, start / width);
    int place =
        length == 0 && TripSearches.triesEveryRoad(settings)
            ? roads.nextStart(centerX, centerY, 0, routes)
            : -1;
    while (place >= 0) {
      length =
          search(
              zoneType,
              centerX + ZonePerimeter.columnOffset(place),
              centerY + ZonePerimeter.rowOffset(place));
      place = length == 0 ? roads.nextStart(centerX, centerY, place + 1, routes) : -1;
    }
    return length > 0 ? TripOutcome.ARRIVED : TripOutcome.NO_DESTINATION;
  }

  private int search(ZoneType zoneType, int startX, int startY) {
    return routes.search(
        startX, startY, roads.gridFor(zoneType), TripRoads.MAX_ROUTE_STEPS * TripRoads.STEP_COST);
  }
}
