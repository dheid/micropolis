package micropolisj.presentation.client.maplook;

/**
 * How far a sprite has glided since its last move, so that the modern mode can draw it between two
 * steps of the simulation. A step is taken to last as long as the one before.
 */
public final class GlideClock {
  /** The step of the slow speed: a longer pause, such as a paused game, is no longer a step. */
  static final long MAX_STEP_NANOS = 1_250_000_000L;

  /** Faster speeds take several steps per frame, so a glide would lag behind. */
  static final long MIN_STEP_NANOS = 16_000_000L;

  private static final int FULL_STEP_PERMILLE = 1000;

  private boolean hasMoved;
  private long lastMoveNanos;
  private long stepNanos;

  /** A sprite moved at {@code nowNanos}. */
  public void moved(long nowNanos) {
    stepNanos = hasMoved ? Math.min(nowNanos - lastMoveNanos, MAX_STEP_NANOS) : 0;
    lastMoveNanos = nowNanos;
    hasMoved = true;
  }

  /**
   * The part of the step that is over at {@code nowNanos}, in thousandths; 1000 where there is no
   * glide.
   */
  public int permilleAt(long nowNanos) {
    if (stepNanos < MIN_STEP_NANOS) {
      return FULL_STEP_PERMILLE;
    }
    long elapsed = Math.clamp(nowNanos - lastMoveNanos, 0L, stepNanos);
    return (int) (elapsed * FULL_STEP_PERMILLE / stepNanos);
  }

  /** Whether the glide is over, so that no further frame is needed. */
  public boolean isSettled(long nowNanos) {
    return permilleAt(nowNanos) == FULL_STEP_PERMILLE;
  }
}
