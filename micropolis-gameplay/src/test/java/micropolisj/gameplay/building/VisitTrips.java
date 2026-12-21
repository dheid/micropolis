package micropolisj.gameplay.building;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;

/** Fills the visits of a city and drives a trip from the residential zone at 30, 30. */
@RequiredArgsConstructor
final class VisitTrips {

  /** Arrivals that fill a destination: 12 visits of 16 are 192. */
  private static final int ARRIVALS_TO_FILL = 12;

  private static final int ZONE = 30;

  private final CityParts parts;

  void fill(int x, int y) {
    for (int arrival = 0; arrival < ARRIVALS_TO_FILL; arrival++) {
      parts.getScans().getVisits().addVisit(x, y);
    }
  }

  void makeTraffic() {
    new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE, ZONE);
  }

  int visitsAt(int x, int y) {
    return parts.getScans().getVisits().valueAt(x, y);
  }
}
