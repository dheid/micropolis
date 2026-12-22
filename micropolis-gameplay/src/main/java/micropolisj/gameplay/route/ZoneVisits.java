package micropolisj.gameplay.route;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.VisitMap;

/**
 * The visits a zone gets: those of the roads around it and, with {@link
 * micropolisj.gameplay.setting.CityRule#WALK_TO_STATIONS}, those of the stations whose passengers
 * walk to it.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class ZoneVisits {

  private final VisitMap visits;
  private final StationWalks walks;

  /** The visits of the zones of the city. */
  public static ZoneVisits forCity(CityMap map, VisitMap visits, CitySettings settings) {
    return new ZoneVisits(visits, TripRoads.forCity(map, settings).getWalks());
  }

  /** The most visits of the places where the trips to the zone with this center end. */
  public int highestAround(int x, int y) {
    int highest = visits.highestAround(x, y);
    int station = walks.nextStation(x, y, StationWalks.NONE);
    while (station != StationWalks.NONE) {
      highest = Math.max(highest, visits.valueAt(walks.columnOf(station), walks.rowOf(station)));
      station = walks.nextStation(x, y, station);
    }
    return highest;
  }
}
