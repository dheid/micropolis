package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;

/**
 * A residential zone at 30/30 with a road north of it to a first station, a rail to a second one, a
 * road on and a commercial zone at its end.
 */
@RequiredArgsConstructor
final class StationTown {

  static final int ZONE = 30;
  static final int FIRST_STATION = 22;
  static final int SECOND_STATION = 8;
  static final int RAIL_Y = 15;
  static final int END_Y = 3;

  private final CityParts parts;
  private final RoadBuilder roads;

  void build() {
    roads.column(ZONE, 24, 28);
    station(ZONE, FIRST_STATION);
    roads.railColumn(ZONE, 10, 20);
    station(ZONE, SECOND_STATION);
    roads.column(ZONE, 4, 6);
    parts.getMap().setTile(ZONE, END_Y, COMBASE);
  }

  /** A powered station with its center at the place. */
  void station(int x, int y) {
    for (int row = -1; row <= 1; row++) {
      for (int column = -1; column <= 1; column++) {
        parts.getMap().setTile(x + column, y + row, (char) (TRAIN_STATION + 3 * row + column));
      }
    }
    parts.getMap().setTilePower(x, y, /* power= */ true);
  }

  /** A road in place of the station with its center at the place. */
  void roadInsteadOfStation(int y) {
    for (int row = -1; row <= 1; row++) {
      parts.getMap().setTile(ZONE - 1, y + row, (char) 0);
      parts.getMap().setTile(ZONE + 1, y + row, (char) 0);
    }
    roads.column(ZONE, y - 1, y + 1);
  }

  int makeTraffic() {
    return new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE, ZONE);
  }
}
