package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;
import static micropolisj.foundation.map.TileConstants.isRailLine;
import static micropolisj.foundation.map.TripTiles.isLevelCrossing;
import static micropolisj.foundation.map.TripTiles.isTrainStation;

import java.util.function.BooleanSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileView;

/**
 * The two networks of trips with {@link micropolisj.gameplay.setting.CityRule#TRAIN_STATIONS}:
 * roads and rails, which a trip changes only at a powered train station. A level crossing is a road
 * for cars and a rail for trains, the second way through it. While the rule is off, roads and rails
 * are one network.
 */
@RequiredArgsConstructor
final class TripNetworks {

  private static final int ROAD = 1;
  private static final int RAIL = 2;

  private static final int STATION_WIDTH = 3;

  private final TileView map;

  /** Whether trips use rails only between stations. */
  private final BooleanSupplier stationsRequired;

  /** Whether the tile is one of a station with power, which is a road and a rail to a trip. */
  boolean isOpenStation(int x, int y) {
    int tile = map.getTile(x, y);
    if (!stationsRequired.getAsBoolean() || !isTrainStation(tile)) {
      return false;
    }
    int place = tile - TRAIN_STATION + STATION_WIDTH + 1;
    int centerX = x - place % STATION_WIDTH + 1;
    int centerY = y - place / STATION_WIDTH + 1;
    return map.testBounds(centerX, centerY)
        && map.getTile(centerX, centerY) == TRAIN_STATION
        && map.isTilePowered(centerX, centerY);
  }

  /** Whether trips on the tile are on a rail and nothing else: they neither start nor end. */
  boolean isRailOnly(int x, int y) {
    int tile = map.getTile(x, y);
    return stationsRequired.getAsBoolean() && isRailLine(tile) && !isLevelCrossing(tile);
  }

  boolean isCrossing(int x, int y) {
    return stationsRequired.getAsBoolean() && isLevelCrossing(map.getTile(x, y));
  }

  /** Whether both nodes, see {@link RouteGrid}, are on a common network. */
  boolean connects(int from, int to) {
    return !stationsRequired.getAsBoolean() || (networksOf(from) & networksOf(to)) != 0;
  }

  private int networksOf(int node) {
    int cells = map.getWidth() * map.getHeight();
    if (node >= cells) {
      return RAIL;
    }
    int x = node % map.getWidth();
    int y = node / map.getWidth();
    if (isTrainStation(map.getTile(x, y))) {
      return ROAD | RAIL;
    }
    return isRailOnly(x, y) ? RAIL : ROAD;
  }
}
