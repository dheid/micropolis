package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.ROADS;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.overlay.TrafficMap;

/** Lays straight roads and jams them. */
@RequiredArgsConstructor
final class RoadBuilder {

  /** Enough trips to fill a cell of the traffic map. */
  private static final int TRIPS_TO_JAM = 5;

  private final CityParts parts;

  void column(int x, int fromY, int toY) {
    for (int y = fromY; y <= toY; y++) {
      parts.getMap().setTile(x, y, ROADS);
    }
  }

  void row(int y, int fromX, int toX) {
    for (int x = fromX; x <= toX; x++) {
      parts.getMap().setTile(x, y, ROADS);
    }
  }

  /** Fills the traffic map along a part of a column. */
  void jamColumn(int x, int fromY, int toY) {
    TrafficMap traffic = parts.getScans().getTraffic();
    for (int y = fromY; y <= toY; y += 2) {
      for (int trip = 0; trip < TRIPS_TO_JAM; trip++) {
        traffic.addTrip(x, y, parts.getRandom());
      }
    }
  }
}
