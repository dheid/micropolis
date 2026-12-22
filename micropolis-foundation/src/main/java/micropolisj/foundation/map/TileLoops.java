package micropolisj.foundation.map;

import com.google.common.math.IntMath;
import java.util.stream.IntStream;
import org.jspecify.annotations.Nullable;

/**
 * The tiles that repeat a sequence of images without an end, such as smoke, radar, fire and cars.
 * Such a loop is only shown: the map keeps the tile that the simulation placed, so that its state
 * does not depend on how many images were drawn. A sequence that ends in another tile, as that of
 * an explosion does, is no loop; it runs on the map.
 */
public final class TileLoops {

  private static final int[] STILL = new int[0];

  /** For each tile the images it shows one after the other, itself first; empty if it is still. */
  private static final int[][] IMAGES =
      IntStream.range(0, Tiles.count()).mapToObj(TileLoops::loopFrom).toArray(int[][]::new);

  /**
   * For each tile the one that takes its place on the map with the next frame, itself for most. A
   * table, because the city asks for every tile of a changed row in every simulation step.
   */
  private static final int[] SUCCESSORS =
      IntStream.range(0, Tiles.count()).map(TileLoops::successorOnMap).toArray();

  /** Whether each tile is an image of a loop, which every map asks for every tile and frame. */
  private static final boolean[] LOOPING = loops();

  private static final int COMMON_PERIOD = leastCommonMultipleOfLoops();

  private TileLoops() {}

  private static int leastCommonMultipleOfLoops() {
    int period = 1;
    for (int[] images : IMAGES) {
      if (images.length > 0) {
        period *= images.length / IntMath.gcd(period, images.length);
      }
    }
    return period;
  }

  private static boolean[] loops() {
    boolean[] loops = new boolean[IMAGES.length];
    for (int tile = 0; tile < loops.length; tile++) {
      loops[tile] = IMAGES[tile].length > 0;
    }
    return loops;
  }

  private static int successorOnMap(int tile) {
    int next = next(tile);
    return next < 0 || IMAGES[tile].length > 0 ? tile : next;
  }

  private static int[] loopFrom(int tile) {
    int length = lengthOfLoop(tile);
    if (length == 0) {
      return STILL;
    }
    return IntStream.iterate(tile, TileLoops::next).limit(length).toArray();
  }

  /** The number of images until the tile itself comes again, 0 if it never does. */
  private static int lengthOfLoop(int tile) {
    int image = tile;
    // no sequence is longer than there are tiles
    for (int length = 1; length <= Tiles.count(); length++) {
      image = next(image);
      if (image == tile) {
        return length;
      }
    }
    return 0;
  }

  /** The next image of the sequence of the tile, -1 after the last one. */
  private static int next(int tile) {
    @Nullable TileSpec spec = Tiles.get(tile);
    @Nullable TileSpec following = spec == null ? null : spec.getAnimNext();
    return following == null ? -1 : following.getTileNumber();
  }

  /** The number of images of the loop of the tile, 0 if it is still. */
  public static int lengthOf(int tile) {
    return tile < IMAGES.length ? IMAGES[tile].length : 0;
  }

  /** The number of frames after which every loop shows its first image again. */
  public static int period() {
    return COMMON_PERIOD;
  }

  /** Checks whether the tile is an image of a loop. */
  public static boolean isLooping(int tile) {
    return tile < LOOPING.length && LOOPING[tile];
  }

  /** The image that a tile shows after the given number of frames; a still tile shows itself. */
  public static int imageAfter(int tile, int frames) {
    int[] images = tile < IMAGES.length ? IMAGES[tile] : STILL;
    return images.length == 0 ? tile : images[Math.floorMod(frames, images.length)];
  }

  /**
   * The tile that takes the place of the given one on the map with the next frame: the next one of
   * a sequence that ends, as that of an explosion; a still tile and the image of a loop stay.
   */
  public static int successorOf(int tile) {
    return tile < SUCCESSORS.length ? SUCCESSORS[tile] : tile;
  }
}
