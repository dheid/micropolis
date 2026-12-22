package micropolisj.presentation.client.maplook.motion;

import micropolisj.foundation.map.TileConstants;

/**
 * The warm glow of a fire in the modern mode: which tiles burn, how strongly each fire flickers and
 * how far its light reaches. The shader of the map draws the glow from these numbers, so the
 * decisions live here and the compose module only draws. It is pure and allocates nothing.
 *
 * <p>The flicker is slow and shallow on purpose (WCAG 2.3.1, three flashes a second): the glow is
 * added with at most {@link #STRENGTH}, so a flicker between {@link #LOW} and {@link #HIGH} moves a
 * pixel by less than a tenth of the full range, and the two sines that make it have periods of more
 * than a second, so that it has no more than about one peak a second.
 */
public final class FireLight {
  /** The weakest strength of a flickering fire, as a share of {@link #HIGH}. */
  public static final float LOW = 0.6f;

  /** The strongest strength of a flickering fire. */
  public static final float HIGH = 1.0f;

  /** How far the light of a fire reaches, in tiles from its center. */
  public static final float GLOW_TILES = 2.5f;

  /** The most light a fire adds to a pixel, as a share of the full range. */
  public static final float STRENGTH = 0.22f;

  /** How often the glow is drawn anew while a fire is in view. */
  public static final int GLOW_FRAMES_PER_SECOND = 20;

  /** The period of the slower of the two sines of the flicker. */
  public static final int SLOW_PERIOD_MILLIS = 2300;

  /** The period of the faster of the two sines of the flicker. */
  public static final int FAST_PERIOD_MILLIS = 1600;

  /** The phase of a fire grows by this much a column, so that fires do not flicker in step. */
  public static final int PHASE_PER_COLUMN = 37;

  /** The phase of a fire grows by this much a row. */
  public static final int PHASE_PER_ROW = 91;

  /** The number of different phases. */
  public static final int PHASES = 97;

  /**
   * After this time the flicker begins again, exactly: a whole number of periods of both sines, so
   * that a clock which wraps at it keeps its numbers small without a jump.
   */
  public static final int CYCLE_MILLIS = 36_800;

  /** How many tiles of a fire there are, which the loop of the classic game shows in turn. */
  private static final int FIRE_IMAGES = 8;

  private static final double FULL_TURN = 2 * Math.PI;
  private static final float HALF = 0.5f;
  private static final float QUARTER = 0.25f;

  private FireLight() {}

  /** Checks whether the tile is one of the images of a burning tile; rubble is not. */
  public static boolean isFire(int tile) {
    return tile >= TileConstants.FIRE && tile < TileConstants.FIRE + FIRE_IMAGES;
  }

  /**
   * The strength, from {@link #LOW} to {@link #HIGH}, of the fire on the tile at {@code tileX} and
   * {@code tileY} after {@code millis} milliseconds.
   */
  public static float flicker(int tileX, int tileY, long millis) {
    int step = Math.floorMod(tileX * PHASE_PER_COLUMN + tileY * PHASE_PER_ROW, PHASES);
    double phase = FULL_TURN * step / PHASES;
    float slow = (float) Math.sin(FULL_TURN * ((double) millis / SLOW_PERIOD_MILLIS) + phase);
    float fast = (float) Math.sin(FULL_TURN * ((double) millis / FAST_PERIOD_MILLIS) + 2 * phase);
    float share = HALF + QUARTER * slow + QUARTER * fast;
    return LOW + (HIGH - LOW) * share;
  }
}
