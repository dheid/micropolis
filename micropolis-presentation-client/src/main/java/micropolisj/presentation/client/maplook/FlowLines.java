package micropolisj.presentation.client.maplook;

/**
 * How the flow lines along a busy road look and move, by the traffic density of the road (0 to
 * 255): dashes that run fast where the traffic flows and creep, close together, where it jams.
 */
public final class FlowLines {
  /** The frames a second the flow lines are drawn at, as long as they move. */
  public static final int FLOW_FRAMES_PER_SECOND = 20;

  /** Below this traffic density a road shows no flow lines. */
  public static final int MIN_DENSITY = 40;

  /** The longest distance between two dashes, in tiles. */
  public static final float MAX_SPACING = 4f;

  /** The fastest speed of the dashes, in tiles a second. */
  public static final float MAX_SPEED = 8f;

  private static final int MAX_DENSITY = 255;
  private static final int CHANNEL_MAX = 255;

  /** The density at which the traffic flows fastest; above it the road fills up and slows down. */
  private static final int FASTEST_DENSITY = 130;

  /** The speed of the dashes in a jam and at the first sign of traffic, in tiles a second. */
  private static final float CREEPING_SPEED = 1f;

  /** The distance between the dashes in a jam, in tiles. */
  private static final float JAMMED_SPACING = 1.5f;

  private static final float FAINTEST_OPACITY = 0.45f;
  private static final float STRONGEST_OPACITY = 0.95f;

  /**
   * The time after which the dashes are where they started again, in seconds. Every road takes a
   * whole number of cycles in it, so the dashes run on without a jump when the clock starts over.
   */
  public static final int PERIOD_SECONDS = 30;

  private FlowLines() {}

  /** How many dash cycles of a road with this {@code density} pass in a period; at most 255. */
  public static int cyclesPerPeriod(int density) {
    return Math.min(CHANNEL_MAX, Math.round(speed(density) / spacing(density) * PERIOD_SECONDS));
  }

  /**
   * The speed of the dashes where the traffic has this {@code density}, in tiles a second; 0 below
   * {@link #MIN_DENSITY}.
   */
  public static float speed(int density) {
    if (density < MIN_DENSITY) {
      return 0f;
    }
    if (density <= FASTEST_DENSITY) {
      return mix(CREEPING_SPEED, MAX_SPEED, share(density, MIN_DENSITY, FASTEST_DENSITY));
    }
    return mix(MAX_SPEED, CREEPING_SPEED, share(density, FASTEST_DENSITY, MAX_DENSITY));
  }

  /**
   * The distance between two dashes where the traffic has this {@code density}, in tiles; 0 below
   * {@link #MIN_DENSITY}.
   */
  public static float spacing(int density) {
    if (density < MIN_DENSITY) {
      return 0f;
    }
    return mix(MAX_SPACING, JAMMED_SPACING, share(density, MIN_DENSITY, MAX_DENSITY));
  }

  /**
   * How opaque the dashes are (0 to 1) where the traffic has this {@code density}; 0 below {@link
   * #MIN_DENSITY}, where there are no dashes.
   */
  public static float opacity(int density) {
    if (density < MIN_DENSITY) {
      return 0f;
    }
    return mix(FAINTEST_OPACITY, STRONGEST_OPACITY, share(density, MIN_DENSITY, MAX_DENSITY));
  }

  // how far the density is from one end to the other, 0 to 1
  private static float share(int density, int from, int to) {
    return Math.min(1f, (density - from) / (float) (to - from));
  }

  private static float mix(float from, float to, float share) {
    return from + (to - from) * share;
  }
}
