package micropolisj.gameplay.route;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.Maps;
import java.util.EnumSet;
import java.util.Map;
import java.util.function.Predicate;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.TripTiles;
import micropolisj.foundation.map.ZonePerimeter;
import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;

/**
 * The road network of trips: which tiles a trip may take, where a zone's trips start and where they
 * end. It only reads the map and draws no random number.
 */
public final class TripRoads {

  /** The cost of a tile of road or rail; above 1, so that other costs can be finer than a tile. */
  public static final int STEP_COST = 10;

  /**
   * The cost of a tile of wide road where it counts (see {@link CongestedRoads#isWideForTrips}), so
   * that routes prefer it.
   */
  static final int WIDE_STEP_COST = 7;

  /**
   * The cost of a tile of rail with {@link CityRule#TRAIN_STATIONS}, so that a line between two
   * stations pays off from a few tiles on.
   */
  static final int RAIL_STEP_COST = 5;

  /**
   * The cost of a tile on foot with {@link CityRule#WALK_TO_STATIONS}: half as much again as by
   * road, so that a short trip takes the road and a station in the middle of its district is best.
   */
  static final int WALK_STEP_COST = 15;

  /**
   * The most steps of a trip, twice the distance of the random walk of the original, because a
   * driver who knows the way gets further.
   */
  public static final int MAX_ROUTE_STEPS = 60;

  private static final int[] DX = {0, 1, 0, -1};
  private static final int[] DY = {-1, 0, 1, 0};

  private final TileView map;

  /** The grids of the trips, one for each zone type they start from, made once. */
  private final Map<ZoneType, RouteGrid> grids;

  /** The networks of the trips of the city, which the grids need too. */
  @Getter(AccessLevel.PACKAGE)
  private final TripNetworks networks;

  @Getter(AccessLevel.PACKAGE)
  private final StationWalks walks;

  /** Roads and rails as one network, as they are without the rules of the trips. */
  public TripRoads(TileView map) {
    this(map, rule -> false);
  }

  /**
   * @param rules whether a rule is on, asked each time: whether trips use rails only between
   *     stations, see {@link #usesStations}, and people walk to them, see {@link StationWalks}
   */
  public TripRoads(TileView map, Predicate<CityRule> rules) {
    this.map = map;
    networks = new TripNetworks(map, () -> usesStations(rules));
    walks = new StationWalks(map, networks, () -> StationWalks.areAllowed(rules));
    grids = Maps.toMap(EnumSet.allOf(ZoneType.class), source -> new TripGrid(this, source));
  }

  /** The trips of the city, with its rules. */
  public static TripRoads forCity(TileView map, CitySettings settings) {
    return new TripRoads(map, settings::has);
  }

  /** As {@link #usesStations(Predicate)}, for the trips of a city, which ask often. */
  static boolean usesStations(CitySettings settings) {
    return settings.has(CityRule.TRAIN_STATIONS) && settings.has(CityRule.CHEAPEST_ROUTES);
  }

  /**
   * Whether trips use rails only between stations. The random walk of the original cannot plan a
   * change of network, so this needs cheapest routes too.
   */
  public static boolean usesStations(Predicate<CityRule> rules) {
    return rules.test(CityRule.TRAIN_STATIONS) && rules.test(CityRule.CHEAPEST_ROUTES);
  }

  /** Whether the tile is a road, rail or open station that a trip can take. */
  public boolean isPassable(int x, int y) {
    return map.testBounds(x, y)
        && (TripTiles.isPassable(map.getTile(x, y)) || networks.isOpenStation(x, y));
  }

  /** Whether a trip can start on the tile: one it can take that is not a rail only. */
  boolean isStart(int x, int y) {
    return isPassable(x, y) && !networks.isRailOnly(x, y);
  }

  /**
   * The first road around the zone at the given position, where its trips start first.
   *
   * @return the tile as {@code y * width + x}, or -1 when no road touches the zone
   */
  public int startAround(int x, int y) {
    for (int z = 0; z < ZonePerimeter.SIZE; z++) {
      int tileX = x + ZonePerimeter.columnOffset(z);
      int tileY = y + ZonePerimeter.rowOffset(z);
      if (isStart(tileX, tileY)) {
        return tileY * map.getWidth() + tileX;
      }
    }
    return -1;
  }

  /**
   * Whether trips of the zone at the given position have a road beside it or a station in reach.
   */
  public boolean isServed(int x, int y) {
    return startAround(x, y) >= 0 || walks.isServed(x, y);
  }

  /** Whether a trip from a zone of the type has arrived at the tile: a destination lies beside. */
  public boolean isBesideDestination(ZoneType source, int x, int y) {
    for (int direction = 0; direction < DX.length; direction++) {
      int besideX = x + DX[direction];
      int besideY = y + DY[direction];
      if (map.testBounds(besideX, besideY) && source.isDestination(map.getTile(besideX, besideY))) {
        return true;
      }
    }
    return false;
  }

  /** The roads and rails of a trip from a zone of the type, with {@link #STEP_COST} for a tile. */
  public RouteGrid gridFor(ZoneType source) {
    return checkNotNull(grids.get(source));
  }
}
