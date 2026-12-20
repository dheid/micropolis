package micropolisj.presentation.client.maplook.motion;

import micropolisj.foundation.map.TileConstants;

/**
 * The sickly green glow of radioactive tiles in the modern mode: which tiles glow, how far the
 * light reaches and how strongly it pulses. The shader of the map draws the glow from these
 * numbers, so the decisions live here and the compose module only draws. It is pure and allocates
 * nothing.
 *
 * <p>The pulse is slow and shallow on purpose (WCAG 2.3.1, three flashes a second): one sine of
 * {@link #PULSE_MILLIS}, which is far longer than a third of a second, moves the light between
 * {@link #LOW} and {@link #HIGH}, and the light added is at most {@link #STRENGTH} of the full
 * range. The radiation sign of the classic tile stays visible under it, so the meaning never
 * depends on the color.
 */
public final class RadiationGlow {
  /** The weakest strength of the pulse, as a share of {@link #HIGH}. */
  public static final float LOW = 0.5f;

  /** The strongest strength of the pulse. */
  public static final float HIGH = 1.0f;

  /** How far the light of a radioactive tile reaches, in tiles from its center. */
  public static final float GLOW_TILES = 1.2f;

  /** The most light a tile adds to a pixel, as a share of the full range. */
  public static final float STRENGTH = 0.35f;

  /** The time of one pulse, from the weakest light through the strongest to the weakest. */
  public static final int PULSE_MILLIS = 2400;

  /** How often the glow is drawn anew while a radioactive tile is in view. */
  public static final int GLOW_FRAMES_PER_SECOND = 10;

  private static final double FULL_TURN = 2 * Math.PI;
  private static final float HALF = 0.5f;

  private RadiationGlow() {}

  /** Checks whether the tile is the radioactive waste that a meltdown leaves. */
  public static boolean isRadioactive(int tile) {
    return tile == TileConstants.RADTILE;
  }

  /**
   * The strength, from {@link #LOW} to {@link #HIGH}, of the glow {@code millis} milliseconds after
   * the start; at 0 it is in the middle and rises.
   */
  public static float strengthAt(long millis) {
    double turn = FULL_TURN * ((double) (millis % PULSE_MILLIS) / PULSE_MILLIS);
    float share = HALF + HALF * (float) Math.sin(turn);
    return LOW + (HIGH - LOW) * share;
  }
}
