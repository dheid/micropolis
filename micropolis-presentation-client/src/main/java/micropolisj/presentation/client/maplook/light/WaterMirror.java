package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import micropolisj.presentation.client.maplook.WaterShimmer;
import micropolisj.presentation.client.maplook.terrain.WaterDepth;

/**
 * How the lights of the night are mirrored in the water of the modern mode: the shader looks up the
 * screen from a pixel of water, at {@link #MIRROR_STEPS} places over {@link #REACH_TILES}, adds the
 * light it finds there with the weights of {@link #weights()} and shifts every look sideways by a
 * wave. The numbers live here, so that the compose module only draws.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WaterMirror {
  /** How far up the screen a light is mirrored, in tiles. */
  public static final float REACH_TILES = 3f;

  /** The share of a light that its reflection adds in all, at the most. */
  public static final float MAX_MIRROR = 0.5f;

  /** The sideways shift of a reflection by the wave, in tiles. */
  public static final float WAVER = 0.15f;

  /** The time a wave needs to come back to where it was, in milliseconds. */
  public static final int WAVER_MILLIS = 2200;

  /** How many places the shader looks at for a pixel of water. */
  public static final int MIRROR_STEPS = 6;

  /** How often the waver of the reflection is drawn anew. */
  public static final int MIRROR_FRAMES_PER_SECOND = 10;

  private static final int WATER_MASK = 255;
  private static final float[] STEP_SHARES = fallingWeights();

  /**
   * The weight of the light found at each step going up the screen, nearest first: it falls evenly
   * and all weights together are {@link #MAX_MIRROR}, so that the reflection never exceeds it.
   */
  public static float[] weights() {
    return STEP_SHARES.clone();
  }

  /**
   * The value of the water mask at the tile {@code cell}: 255 on open and flood water, half of it
   * on a shore, which holds water and land in equal parts, else 0. The shader blends it between the
   * tiles, so that a reflection fades toward the land instead of ending at the edge of a tile.
   */
  public static int maskOf(int cell) {
    return WaterShimmer.surfaceOf(cell) == WaterShimmer.NONE ? WaterDepth.maskOf(cell) : WATER_MASK;
  }

  /** How far the wave has come {@code millis} after the start, from 0 to below 2π. */
  public static float phaseOf(int millis) {
    return (float) (Math.floorMod(millis, WAVER_MILLIS) * 2 * Math.PI / WAVER_MILLIS);
  }

  private static float[] fallingWeights() {
    float[] weights = new float[MIRROR_STEPS];
    // 1 + 2 + ... + n = n (n + 1) / 2, so that the weights below add up to one
    float total = MIRROR_STEPS * (MIRROR_STEPS + 1) / 2f;
    for (int step = 0; step < MIRROR_STEPS; step++) {
      weights[step] = MAX_MIRROR * (MIRROR_STEPS - step) / total;
    }
    return weights;
  }
}
