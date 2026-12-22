package micropolisj.gameplay.route;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.foundation.map.TileConstants.LASTRAIL;
import static micropolisj.foundation.map.TileConstants.POWERBASE;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.ROADBASE;

import com.google.common.collect.Maps;
import java.util.EnumSet;
import java.util.Map;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZonePerimeter;
import micropolisj.foundation.map.ZoneType;

/**
 * The road network of trips: which tiles a trip may take, where a zone's trips start and where they
 * end. It only reads the map and draws no random number.
 */
public final class TripRoads {

  /** The cost of a tile of road or rail; above 1, so that other costs can be finer than a tile. */
  public static final int STEP_COST = 10;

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

  public TripRoads(TileView map) {
    this.map = map;
    grids = Maps.toMap(EnumSet.allOf(ZoneType.class), source -> new TripGrid(this, source));
  }

  /** Whether the tile is a road or rail that a trip can take. */
  public boolean isPassable(int x, int y) {
    if (!map.testBounds(x, y)) {
      return false;
    }
    char tile = map.getTile(x, y);
    if (tile < ROADBASE || tile > LASTRAIL) {
      return false;
    }
    return tile < POWERBASE || tile >= RAILHPOWERV;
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
      if (isPassable(tileX, tileY)) {
        return tileY * map.getWidth() + tileX;
      }
    }
    return -1;
  }

  /**
   * The next place around the zone where a trip that found no destination can start: a road that
   * the last search did not reach, because a reached one belongs to the network that just failed.
   *
   * @param from the first place of the {@link ZonePerimeter} that is asked
   * @return the place on the perimeter, at or after {@code from}, or -1 when there is none
   */
  public int nextStart(int centerX, int centerY, int from, RouteSearch searched) {
    for (int place = from; place < ZonePerimeter.SIZE; place++) {
      int x = centerX + ZonePerimeter.columnOffset(place);
      int y = centerY + ZonePerimeter.rowOffset(place);
      if (isPassable(x, y) && !searched.hasReached(x, y)) {
        return place;
      }
    }
    return -1;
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
