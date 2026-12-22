package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.setting.CityRule;

/**
 * The walks between train stations with power and the places around them, with {@link
 * CityRule#WALK_TO_STATIONS}: a station serves the square that ends {@link #REACH} tiles from each
 * of its sides, whatever lies in between. A walk begins and ends at the center of the station.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class StationWalks {

  /** The most tiles people walk, counted from the side of the station. */
  static final int REACH = 6;

  /** No station, as the result of {@link #nextStation}. */
  static final int NONE = -1;

  /** The tiles from the center of a station or zone to its side. */
  private static final int HALF_SIZE = 1;

  /** The most tiles between the centers of a station and a zone it serves. */
  public static final int CENTER_REACH = REACH + 2 * HALF_SIZE;

  /**
   * The most stations around a zone: as many of three tiles as fit side by side when their centers
   * lie in the square of the zone.
   */
  static final int MOST_STATIONS = 36;

  private final TileView map;
  private final TripNetworks networks;

  /** Whether people walk at all, asked each time. */
  private final BooleanSupplier allowed;

  /** Whether the rules let people walk to stations, which takes stations that trips use. */
  public static boolean areAllowed(Predicate<CityRule> rules) {
    return rules.test(CityRule.WALK_TO_STATIONS) && TripRoads.usesStations(rules);
  }

  /** Whether a station with power serves the zone with the given center. */
  boolean isServed(int zoneX, int zoneY) {
    return nextStation(zoneX, zoneY, NONE) != NONE;
  }

  /**
   * The next station with power that serves the zone with the given center, row by row.
   *
   * @param previous the station found before, or {@link #NONE} for the first one
   * @return the center of the station as {@code y * width + x}, or {@link #NONE}
   */
  int nextStation(int zoneX, int zoneY, int previous) {
    if (!allowed.getAsBoolean()) {
      return NONE;
    }
    int width = map.getWidth();
    int lastX = Math.min(zoneX + CENTER_REACH, width - 1);
    int lastY = Math.min(zoneY + CENTER_REACH, map.getHeight() - 1);
    for (int y = Math.max(zoneY - CENTER_REACH, 0); y <= lastY; y++) {
      for (int x = Math.max(zoneX - CENTER_REACH, 0); x <= lastX; x++) {
        int cell = y * width + x;
        if (cell > previous && isOpenCenter(x, y)) {
          return cell;
        }
      }
    }
    return NONE;
  }

  int columnOf(int station) {
    return station % map.getWidth();
  }

  int rowOf(int station) {
    return station / map.getWidth();
  }

  /** The tiles people walk between the station and the zone with the given centers. */
  int tilesToZone(int station, int zoneX, int zoneY) {
    int columns = Math.abs(columnOf(station) - zoneX);
    int rows = Math.abs(rowOf(station) - zoneY);
    return Math.max(columns, rows) - 2 * HALF_SIZE;
  }

  /**
   * The tiles people walk from the station with the given center to the closest destination of a
   * trip from a zone of the type; 0 when there is none in reach or no open station.
   */
  int tilesToDestination(ZoneType source, int x, int y) {
    if (!isOpenCenter(x, y) || !allowed.getAsBoolean()) {
      return 0;
    }
    for (int tiles = 1; tiles <= REACH; tiles++) {
      if (hasDestinationOnRing(source, x, y, HALF_SIZE + tiles)) {
        return tiles;
      }
    }
    return 0;
  }

  private boolean isOpenCenter(int x, int y) {
    return map.getTile(x, y) == TRAIN_STATION && networks.isOpenStation(x, y);
  }

  /** Looks at the tiles that lie exactly {@code radius} columns or rows from the center. */
  private boolean hasDestinationOnRing(ZoneType source, int x, int y, int radius) {
    for (int offset = -radius; offset <= radius; offset++) {
      if (isDestination(source, x + offset, y - radius)
          || isDestination(source, x + offset, y + radius)
          || isDestination(source, x - radius, y + offset)
          || isDestination(source, x + radius, y + offset)) {
        return true;
      }
    }
    return false;
  }

  private boolean isDestination(ZoneType source, int x, int y) {
    return map.testBounds(x, y) && source.isDestination(map.getTile(x, y));
  }
}
