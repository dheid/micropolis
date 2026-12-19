package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.LOMASK;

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
      IntStream.rangeClosed(0, LOMASK).mapToObj(TileLoops::loopFrom).toArray(int[][]::new);

  private TileLoops() {}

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
    for (int length = 1; length <= LOMASK; length++) {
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

  /** Checks whether the tile is an image of a loop. */
  public static boolean isLooping(int tile) {
    return IMAGES[tile].length > 0;
  }

  /** The image that a tile shows after the given number of frames; a still tile shows itself. */
  public static int imageAfter(int tile, int frames) {
    int[] images = IMAGES[tile];
    return images.length == 0 ? tile : images[Math.floorMod(frames, images.length)];
  }
}
