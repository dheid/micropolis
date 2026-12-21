package micropolisj.presentation.client.maplook.effect;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The numbers of the glowing tool preview of the modern mode: a bright outline that pulses softly
 * where the tool can build, and a hatched fill with a broken outline where it cannot, so that the
 * player sees the answer by shape and not only by color. The shader draws; the decisions live here.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PreviewGlow {
  /** The opacity of the outline at the dimmest point of the pulse. */
  public static final float LOW = 0.55f;

  /** The opacity of the outline at the brightest point of the pulse, which a steady one keeps. */
  public static final float HIGH = 1f;

  /** How long one pulse takes, in milliseconds. */
  public static final int PERIOD_MILLIS = 1200;

  /** How many frames a second the pulse draws while it runs. */
  public static final int FRAMES_PER_SECOND = 30;

  /** The width of the outline, in sixteenths of a tile. */
  public static final int OUTLINE_SIXTEENTHS = 2;

  /** How far the soft glow reaches outward from the outline, in sixteenths of a tile. */
  public static final int GLOW_SIXTEENTHS = 6;

  /** The distance between two stripes of the hatching, in sixteenths of a tile. */
  public static final int HATCH_SPACING_SIXTEENTHS = 4;

  /** The width of one stripe of the hatching, in sixteenths of a tile. */
  public static final int HATCH_STRIPE_SIXTEENTHS = 1;

  /** The length of a gap in the outline of a blocked spot, in sixteenths of a tile. */
  public static final int GAP_SIXTEENTHS = 3;

  /** The distance between the starts of two gaps, in sixteenths of a tile. */
  public static final int GAP_PERIOD_SIXTEENTHS = 8;

  /** The bright core of the outline, as RGB. */
  public static final int CORE_RGB = 0xFFFFFF;

  /** The dark rim around the core, as RGB, which keeps the outline apart from light ground. */
  public static final int RIM_RGB = 0x000000;

  private static final int SIXTEENTHS_PER_TILE = 16;
  private static final float MIN_PIXELS = 1f;
  private static final float HALF = 0.5f;

  /**
   * The opacity of the outline {@code millis} milliseconds into the pulse: {@link #HIGH} at 0,
   * {@link #LOW} half a period later, and never outside the two.
   */
  public static float opacityAt(int millis) {
    float phase = Math.floorMod(millis, PERIOD_MILLIS) / (float) PERIOD_MILLIS;
    float wave = HALF + HALF * (float) Math.cos(2 * Math.PI * phase);
    return Math.clamp(LOW + (HIGH - LOW) * wave, LOW, HIGH);
  }

  /** The width of the outline on tiles {@code tileSize} pixels large, at least one pixel. */
  public static float outlinePixels(int tileSize) {
    return Math.max(MIN_PIXELS, sixteenths(OUTLINE_SIXTEENTHS, tileSize));
  }

  /** How far the glow reaches outward on tiles {@code tileSize} pixels large. */
  public static float glowPixels(int tileSize) {
    return Math.max(MIN_PIXELS, sixteenths(GLOW_SIXTEENTHS, tileSize));
  }

  /** The distance between two stripes of the hatching on tiles {@code tileSize} pixels large. */
  public static float hatchSpacingPixels(int tileSize) {
    return Math.max(MIN_PIXELS, sixteenths(HATCH_SPACING_SIXTEENTHS, tileSize));
  }

  /** The width of one stripe of the hatching on tiles {@code tileSize} pixels large. */
  public static float hatchStripePixels(int tileSize) {
    return Math.max(MIN_PIXELS, sixteenths(HATCH_STRIPE_SIXTEENTHS, tileSize));
  }

  /**
   * The length of a gap in the outline of a blocked spot on tiles {@code tileSize} pixels large.
   */
  public static float gapPixels(int tileSize) {
    return Math.max(MIN_PIXELS, sixteenths(GAP_SIXTEENTHS, tileSize));
  }

  /** The distance between two gaps on tiles {@code tileSize} pixels large. */
  public static float gapPeriodPixels(int tileSize) {
    return Math.max(MIN_PIXELS, sixteenths(GAP_PERIOD_SIXTEENTHS, tileSize));
  }

  /**
   * Whether a cursor over {@code tiles} tiles shows as blocked as a whole: only when no tile of it
   * can be built on. A cursor with some blocked tiles stays open, and only those tiles are marked.
   */
  public static boolean isBlocked(int tiles, int blocked) {
    return tiles > 0 && blocked >= tiles;
  }

  private static float sixteenths(int count, int tileSize) {
    return (float) tileSize * count / SIXTEENTHS_PER_TILE;
  }
}
