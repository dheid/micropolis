package micropolisj.presentation.client.maplook.terrain;

import static micropolisj.foundation.map.TileConstants.LOMASK;

import java.util.stream.IntStream;
import micropolisj.foundation.map.TileLoops;

/**
 * How the map of the modern mode blends the images of a looping tile into each other: between two
 * steps of the loops the tile shader shows the image of the tile mixed with the next image of its
 * loop, {@link #share} of it, so that smoke and fire flow instead of flipping. It is only a look:
 * the map keeps the tile that the simulation placed (AGENTS.md 6.1), and the next image is read
 * from {@link TileLoops}.
 *
 * <p>Only the loops listed in {@link #BLENDING_LOOPS} blend. The pictures of the others show
 * something that moves across the tile, such as cars, the radar of the airport or the players of
 * the stadium, and would smear into double pictures; they keep jumping. The tiles of the sequences
 * that end, such as the explosion, are no loops and stay as they are.
 */
public final class FrameBlend {
  /** How often the map draws between two steps of the loops while a tile blends. */
  public static final int BLEND_FRAMES_PER_SECOND = 20;

  /**
   * The first and the last tile of each loop that blends: fire, radar, fountain, industry, smoke.
   */
  private static final int[][] BLENDING_LOOPS = {
    {56, 63}, // fire
    {832, 839}, // the lights of the airport
    {840, 851}, // the fountain
    {852, 859}, // the animated factory
    {884, 931}, // the smoke of chimneys and of the coal power plant
    {952, 955}, // the swirl of the nuclear power plant
  };

  private static final boolean[] BLENDING = blendingTable();

  private FrameBlend() {}

  private static boolean[] blendingTable() {
    boolean[] table = new boolean[LOMASK + 1];
    for (int[] loop : BLENDING_LOOPS) {
      IntStream.rangeClosed(loop[0], loop[1])
          .filter(TileLoops::isLooping)
          .forEach(tile -> table[tile] = true);
    }
    return table;
  }

  /**
   * The part of the next image to mix in, 0 to 1, when {@code sinceStepMillis} of a step of {@code
   * stepMillis} have passed: 0 at the start, 1 at the end and after it, eased so that the blend
   * starts and ends softly ({@code t * t * (3 - 2 * t)}). Without a known step it is 0.
   */
  public static double share(long sinceStepMillis, long stepMillis) {
    if (stepMillis <= 0) {
      return 0;
    }
    double passed = Math.clamp((double) sinceStepMillis / stepMillis, 0.0, 1.0);
    return passed * passed * (3 - 2 * passed);
  }

  /** Whether the tile {@code cell} (flags are ignored) is an image of a loop that blends. */
  public static boolean blends(int cell) {
    return BLENDING[cell & LOMASK];
  }

  /**
   * The image that follows the tile {@code cell} (flags are ignored) in its loop, the first one
   * after the last one; the tile itself if it is in no loop that blends.
   */
  public static int follower(int cell) {
    int tile = cell & LOMASK;
    return BLENDING[tile] ? TileLoops.imageAfter(tile, 1) : tile;
  }
}
