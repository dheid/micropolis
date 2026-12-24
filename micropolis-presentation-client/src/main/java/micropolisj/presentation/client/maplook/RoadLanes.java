package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.POWERBASE;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static micropolisj.foundation.map.TileConstants.VRAILROAD;
import static micropolisj.foundation.map.TileConstants.isWideRoad;
import static micropolisj.foundation.map.TileConstants.neutralizeRoad;
import static micropolisj.foundation.map.TileConstants.normalRoadOf;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.foundation.map.TileView;

/** Where a car can drive: the ways out of each road tile and the two lanes, cars keeping right. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RoadLanes {
  /** The distance of a lane from the middle of the road, in tiles: 2.5 classic pixels. */
  private static final float LANE_OFFSET = 2.5f / 16;

  /**
   * The same on a wide road, 3.5 classic pixels: a car keeps off the median strip with its trees
   * and off the curb.
   */
  private static final float WIDE_LANE_OFFSET = 3.5f / 16;

  /** The road shapes repeat for every level and animation frame of the traffic. */
  private static final int SHAPES = 16;

  /** The last shape of each group is an open bridge, which no car crosses. */
  private static final int OPEN_BRIDGE = 15;

  private static final int NORTH = Heading.NORTH.getBit();
  private static final int EAST = Heading.EAST.getBit();
  private static final int SOUTH = Heading.SOUTH.getBit();
  private static final int WEST = Heading.WEST.getBit();

  /** The ways of each shape, in the order of the tiles from {@code HBRIDGE} on. */
  private static final int[] SHAPE_WAYS = {
    EAST | WEST,
    NORTH | SOUTH,
    EAST | WEST,
    NORTH | SOUTH,
    NORTH | EAST,
    EAST | SOUTH,
    SOUTH | WEST,
    NORTH | WEST,
    NORTH | EAST | WEST,
    NORTH | EAST | SOUTH,
    EAST | SOUTH | WEST,
    NORTH | SOUTH | WEST,
    NORTH | EAST | SOUTH | WEST,
    EAST | WEST,
    NORTH | SOUTH,
    0
  };

  private static final List<List<Heading>> LISTS =
      IntStream.range(0, 1 << Heading.values().length).mapToObj(RoadLanes::headings).toList();

  private static List<Heading> headings(int mask) {
    return Arrays.stream(Heading.values()).filter(h -> (mask & h.getBit()) != 0).toList();
  }

  /**
   * The directions a car can leave the tile in: those of its shape that lead to a road that leads
   * back. The list is shared, so that asking allocates nothing.
   */
  public static List<Heading> ways(TileView tiles, int x, int y) {
    int shape = shapeWays(tiles.getTile(x, y) & NUMBER_MASK);
    int ways = 0;
    for (Heading heading : LISTS.get(shape)) {
      if (leadsBack(tiles, x + heading.getDx(), y + heading.getDy(), heading.opposite())) {
        ways |= heading.getBit();
      }
    }
    return LISTS.get(ways);
  }

  /** The {@code index}-th of the {@code ways}, not counting the way {@code back}. */
  static Heading wayOn(List<Heading> ways, Heading back, int index) {
    int skipped = ways.indexOf(back);
    return ways.get(skipped >= 0 && index >= skipped ? index + 1 : index);
  }

  private static boolean leadsBack(TileView tiles, int x, int y, Heading back) {
    return tiles.testBounds(x, y)
        && (shapeWays(tiles.getTile(x, y) & NUMBER_MASK) & back.getBit()) != 0;
  }

  private static int shapeWays(int tile) {
    if (tile == HRAILROAD) {
      return NORTH | SOUTH;
    }
    if (tile == VRAILROAD) {
      return EAST | WEST;
    }
    int road = normalRoadOf(tile);
    return isRoad(road) ? SHAPE_WAYS[(road - ROADBASE) % SHAPES] : 0;
  }

  private static boolean isRoad(int tile) {
    return tile >= ROADBASE && tile < POWERBASE;
  }

  /**
   * How far right of the middle of the road {@code tile} a car drives in this direction, in tiles.
   */
  public static float laneX(Heading heading, int tile) {
    return -heading.getDy() * laneOffset(tile);
  }

  /** How far below the middle of the road {@code tile} a car drives in this direction, in tiles. */
  public static float laneY(Heading heading, int tile) {
    return heading.getDx() * laneOffset(tile);
  }

  private static float laneOffset(int tile) {
    return isWideRoad(tile) ? WIDE_LANE_OFFSET : LANE_OFFSET;
  }

  /** The plain road tile that shows the road of {@code tile} without its cars. */
  public static int withoutCars(int tile) {
    if (isWideRoad(tile)) {
      return neutralizeRoad(tile);
    }
    if (tile < LTRFBASE || tile >= POWERBASE || (tile - ROADBASE) % SHAPES == OPEN_BRIDGE) {
      return tile;
    }
    return ROADBASE + (tile - ROADBASE) % SHAPES;
  }
}
