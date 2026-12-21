package micropolisj.presentation.client.maplook.effect;

import lombok.Getter;

/**
 * One value of the view, the size of the tiles or a pixel of the scroll position, that glides to a
 * new target with an ease-out curve instead of jumping, so that the player keeps their bearings.
 */
public final class ViewGlide {
  /** How long a glide lasts. */
  public static final int GLIDE_MILLIS = 180;

  /** Long ago, so that a value that never glided counts as settled. */
  private static final long NEVER = Long.MIN_VALUE / 2;

  private double from;
  @Getter private double target;
  private long startMillis = NEVER;

  /** A value that stands at {@code value}. */
  public ViewGlide(double value) {
    from = value;
    target = value;
  }

  /**
   * The value shown {@code elapsedMillis} after a glide from {@code start} to {@code target}: fast
   * at first and slower the nearer it comes ({@code 1 - (1 - t)^3}).
   */
  public static double between(double start, double target, long elapsedMillis) {
    if (elapsedMillis >= GLIDE_MILLIS) {
      return target;
    }
    if (elapsedMillis <= 0) {
      return start;
    }
    double remaining = 1.0 - (double) elapsedMillis / GLIDE_MILLIS;
    return start + (target - start) * (1.0 - remaining * remaining * remaining);
  }

  /**
   * Starts to glide from the value shown at {@code nowMillis} to {@code newTarget}, so that a
   * target that changes while gliding makes the value continue instead of jump.
   */
  public void glideTo(double newTarget, long nowMillis) {
    from = valueAt(nowMillis);
    target = newTarget;
    startMillis = nowMillis;
  }

  /** The value shown at {@code nowMillis}. */
  public double valueAt(long nowMillis) {
    return between(from, target, nowMillis - startMillis);
  }

  /** Whether the value has reached its target at {@code nowMillis}. */
  public boolean isSettled(long nowMillis) {
    return nowMillis - startMillis >= GLIDE_MILLIS;
  }
}
