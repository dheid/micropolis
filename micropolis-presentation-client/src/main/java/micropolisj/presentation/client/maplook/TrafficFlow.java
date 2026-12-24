package micropolisj.presentation.client.maplook;

import static com.google.common.base.Preconditions.checkArgument;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;

import java.util.List;
import java.util.random.RandomGenerator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.OverlayView;

/**
 * The cars that drive on the roads in view, a picture of the traffic density and no part of the
 * simulation. A car drives a short trip, slower the denser the traffic, and ends it at a dead end,
 * outside the view or where no traffic is left. It allocates nothing after its construction.
 */
@RequiredArgsConstructor
public final class TrafficFlow {
  /** The most cars that are ever in view. */
  public static final int MAX_CARS = 400;

  /** The seed of the random choices of the cars, so that they drive the same each time. */
  public static final long SEED = 1;

  /** How often the cars move in a second. */
  public static final int TRAFFIC_FRAMES_PER_SECOND = 20;

  /** Below this edge of a tile in screen pixels the classic traffic tiles show instead. */
  public static final int MIN_TILE_SIZE = 8;

  private static final float TILES_PER_SECOND = 1.5f;

  /** The part of the speed that the densest traffic takes away, so that a jam crawls. */
  private static final float JAM_SLOWDOWN = 0.85f;

  private static final int MAX_DENSITY = 255;

  /** The progress at which a car passes the middle of its tile and turns. */
  private static final float MIDDLE = 0.5f;

  private static final float NEXT_TILE = 1;

  /** New cars in a second on each road tile in view with the densest traffic. */
  private static final float CARS_PER_TILE_SECOND = 0.35f;

  private static final int SHORTEST_TRIP = 4;
  private static final int TRIP_RANGE = 9;
  private static final float MILLIS_PER_SECOND = 1000;

  private static final int[] COLORS = {0xFFE0E0E0, 0xFFD04040, 0xFF4070D0, 0xFFE0B030, 0xFF40A060};

  private final RandomGenerator random;
  private final TileView tiles;
  private final OverlayView density;

  private final int[] column = new int[MAX_CARS];
  private final int[] row = new int[MAX_CARS];
  private final float[] progress = new float[MAX_CARS];
  private final Heading[] in = new Heading[MAX_CARS];
  private final Heading[] out = new Heading[MAX_CARS];
  private final boolean[] ending = new boolean[MAX_CARS];
  private final int[] trip = new int[MAX_CARS];
  private final int[] color = new int[MAX_CARS];

  /** The number of cars on the roads. */
  @Getter private int count;

  /** Tiles to look at for a new car, with the fraction carried over to the next step. */
  private float due;

  private int left;
  private int top;
  private int right;
  private int bottom;

  /** How fast a car drives where the traffic has this density, in tiles a second. */
  static float speedAt(int trafficDensity) {
    return TILES_PER_SECOND * (1 - JAM_SLOWDOWN * trafficDensity / MAX_DENSITY);
  }

  /**
   * Moves the cars by {@code millis} and adds new ones in the view from column {@code newLeft} and
   * row {@code newTop} up to, but not including, {@code newRight} and {@code newBottom}.
   */
  public void advance(int millis, int newLeft, int newTop, int newRight, int newBottom) {
    checkArgument(millis >= 0, "Time %s", millis);
    left = Math.max(0, newLeft);
    top = Math.max(0, newTop);
    right = Math.min(tiles.getWidth(), newRight);
    bottom = Math.min(tiles.getHeight(), newBottom);
    float seconds = millis / MILLIS_PER_SECOND;
    int car = 0;
    while (car < count) {
      if (drive(car, seconds)) {
        car++;
      } else {
        remove(car);
      }
    }
    spawn(seconds);
  }

  /**
   * Whether the flow needs no time in the view from column {@code fromColumn} and row {@code
   * fromRow} up to, but not including, {@code toColumn} and {@code toRow}: no car drives and no
   * road with traffic is in it, so that none would appear.
   */
  public boolean isRestingIn(int fromColumn, int fromRow, int toColumn, int toRow) {
    if (count > 0) {
      return false;
    }
    for (int y = Math.max(0, fromRow); y < Math.min(tiles.getHeight(), toRow); y++) {
      for (int x = Math.max(0, fromColumn); x < Math.min(tiles.getWidth(), toColumn); x++) {
        if (density.valueAt(x, y) > 0 && !RoadLanes.ways(tiles, x, y).isEmpty()) {
          return false;
        }
      }
    }
    return true;
  }

  /** Hands every car to {@code sink}. */
  public void forEach(CarSink sink) {
    for (int car = 0; car < count; car++) {
      Heading heading = progress[car] < MIDDLE ? in[car] : out[car];
      float along = progress[car] - MIDDLE;
      int tile = tiles.getTile(column[car], row[car]) & NUMBER_MASK;
      sink.car(
          column[car] + 0.5f + along * heading.getDx() + RoadLanes.laneX(heading, tile),
          row[car] + 0.5f + along * heading.getDy() + RoadLanes.laneY(heading, tile),
          heading,
          color[car]);
    }
  }

  private int densityAt(int x, int y) {
    boolean inView = x >= left && x < right && y >= top && y < bottom;
    return inView ? density.valueAt(x, y) : 0;
  }

  // false if the trip of the car ends
  private boolean drive(int car, float seconds) {
    int traffic = densityAt(column[car], row[car]);
    if (traffic == 0 || RoadLanes.ways(tiles, column[car], row[car]).isEmpty()) {
      return false;
    }
    progress[car] += speedAt(traffic) * seconds;
    if (progress[car] < NEXT_TILE) {
      return !ending[car] || progress[car] < MIDDLE;
    }
    progress[car] -= NEXT_TILE;
    column[car] += out[car].getDx();
    row[car] += out[car].getDy();
    in[car] = out[car];
    trip[car]--;
    return trip[car] >= 0 && densityAt(column[car], row[car]) > 0 && turn(car);
  }

  // picks the way on, never back; without one the car ends its trip in the middle of the tile
  private boolean turn(int car) {
    List<Heading> ways = RoadLanes.ways(tiles, column[car], row[car]);
    if (ways.isEmpty()) {
      return false;
    }
    Heading back = in[car].opposite();
    int choices = ways.contains(back) ? ways.size() - 1 : ways.size();
    ending[car] = choices == 0;
    out[car] = ending[car] ? in[car] : RoadLanes.wayOn(ways, back, random.nextInt(choices));
    return true;
  }

  private void spawn(float seconds) {
    int width = Math.max(0, right - left);
    int height = Math.max(0, bottom - top);
    due += CARS_PER_TILE_SECOND * width * height * seconds;
    while (due >= 1) {
      due--;
      int x = left + random.nextInt(width);
      int y = top + random.nextInt(height);
      if (count < MAX_CARS && random.nextInt(MAX_DENSITY) < density.valueAt(x, y)) {
        add(x, y);
      }
    }
  }

  // in the middle of the tile, on a way out of it
  private void add(int x, int y) {
    List<Heading> ways = RoadLanes.ways(tiles, x, y);
    if (ways.isEmpty()) {
      return;
    }
    column[count] = x;
    row[count] = y;
    progress[count] = MIDDLE;
    out[count] = ways.get(random.nextInt(ways.size()));
    in[count] = out[count];
    ending[count] = false;
    trip[count] = SHORTEST_TRIP + random.nextInt(TRIP_RANGE);
    color[count] = COLORS[random.nextInt(COLORS.length)];
    count++;
  }

  private void remove(int car) {
    count--;
    column[car] = column[count];
    row[car] = row[count];
    progress[car] = progress[count];
    in[car] = in[count];
    out[car] = out[count];
    ending[car] = ending[count];
    trip[car] = trip[count];
    color[car] = color[count];
  }
}
