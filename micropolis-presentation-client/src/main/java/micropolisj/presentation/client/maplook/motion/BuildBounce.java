package micropolisj.presentation.client.maplook.motion;

/**
 * The scale of the small bounce of the tiles of a new building or a cleared area over time: it
 * starts at {@link #START_SCALE}, swells to {@link #PEAK_SCALE} at half of {@link #BOUNCE_MILLIS},
 * settles back and is exactly 1 from then on. Only a drawn copy of the tiles is scaled; the city
 * and what a click finds are not.
 */
public final class BuildBounce {
  /** How long the bounce lasts, from its start until the tiles are as large as they are. */
  public static final int BOUNCE_MILLIS = 220;

  /** The scale at the start. */
  public static final float START_SCALE = 0.9f;

  /** The scale of the overshoot, half way through. */
  public static final float PEAK_SCALE = 1.05f;

  private static final float HALF = 0.5f;
  private static final float SMOOTH_LINEAR = 3f;
  private static final float SMOOTH_SQUARE = 2f;

  private BuildBounce() {}

  /** The scale of the tiles {@code ageMillis} after the start of the bounce. */
  public static float scaleAt(int ageMillis) {
    if (ageMillis >= BOUNCE_MILLIS) {
      return 1f;
    }
    float progress = Math.max(0, ageMillis) / (float) BOUNCE_MILLIS;
    if (progress < HALF) {
      return START_SCALE + (PEAK_SCALE - START_SCALE) * smooth(progress / HALF);
    }
    return 1f + (PEAK_SCALE - 1f) * (1f - smooth((progress - HALF) / HALF));
  }

  /** Eases from 0 to 1 without a jump in the speed at either end. */
  private static float smooth(float part) {
    return part * part * (SMOOTH_LINEAR - SMOOTH_SQUARE * part);
  }
}
