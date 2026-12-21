package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.GameMode;

/**
 * A city of three homes in the south and three shops in the north, joined by one of two kinds of
 * roads.
 */
final class StreetLayout {

  private static final int[] COLUMNS = {8, 12, 16};

  private static final int[] HOME_COLUMNS = {20, 30, 40};

  /**
   * West of every column, so that the way of a trip is as long through one column as through
   * another.
   */
  private static final int[] SHOP_COLUMNS = {2, 4, 6};

  /** The tiles next to a junction also take the traffic of the feeder road. */
  private static final int JUNCTION_TILES = 2;

  private static final int HOME_Y = 30;
  private static final int LOWER_ROAD_Y = 26;
  private static final int UPPER_ROAD_Y = 18;
  private static final int SIDE_STREET_TILES = 2;
  private static final int TRIPS_PER_HOME = 4;

  @Getter(AccessLevel.PACKAGE)
  private final CityParts parts = TownFixture.flatParts(1);

  private final RoadBuilder roads = new RoadBuilder(parts);

  private StreetLayout() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  /** One road leads from the lower to the upper east-west road, in the middle. */
  static StreetLayout trunk() {
    StreetLayout layout = new StreetLayout();
    layout.buildSideStreets();
    layout.roads.column(COLUMNS[1], UPPER_ROAD_Y, LOWER_ROAD_Y);
    return layout;
  }

  /** A road in front of every home and shop joins the two east-west roads. */
  static StreetLayout grid() {
    StreetLayout layout = new StreetLayout();
    layout.buildSideStreets();
    for (int x : COLUMNS) {
      layout.roads.column(x, UPPER_ROAD_Y, LOWER_ROAD_Y);
    }
    return layout;
  }

  private void buildSideStreets() {
    roads.row(LOWER_ROAD_Y, COLUMNS[0], HOME_COLUMNS[2]);
    roads.row(UPPER_ROAD_Y, SHOP_COLUMNS[0], COLUMNS[2]);
    for (int x : HOME_COLUMNS) {
      roads.column(x, HOME_Y - 1 - SIDE_STREET_TILES, HOME_Y - 2);
    }
    for (int x : SHOP_COLUMNS) {
      roads.column(x, UPPER_ROAD_Y - SIDE_STREET_TILES, UPPER_ROAD_Y - 1);
      parts.getMap().setTile(x, UPPER_ROAD_Y - SIDE_STREET_TILES - 1, COMBASE);
    }
  }

  /**
   * Sends the trips of every home in turn, without decay between them; returns how many arrived.
   */
  int sendTrips() {
    TrafficGen traffic = new TrafficGen(parts);
    int arrived = 0;
    for (int trip = 0; trip < TRIPS_PER_HOME; trip++) {
      for (int x : HOME_COLUMNS) {
        arrived += traffic.makeTraffic(ZoneType.RESIDENTIAL, x, HOME_Y);
      }
    }
    return arrived;
  }

  /**
   * The feeder roads saturate in every layout, so only the tiles between the east-west roads, away
   * from their junctions, count.
   */
  int peakOnTheParallelRoads() {
    int peak = 0;
    for (int x : COLUMNS) {
      for (int y = UPPER_ROAD_Y + JUNCTION_TILES; y <= LOWER_ROAD_Y - JUNCTION_TILES; y++) {
        peak = Math.max(peak, parts.getScans().getTrafficDensity(x, y));
      }
    }
    return peak;
  }
}
