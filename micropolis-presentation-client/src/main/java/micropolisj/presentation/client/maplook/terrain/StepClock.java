package micropolisj.presentation.client.maplook.terrain;

/**
 * Measures how long the steps of the loops take, so that a map knows how far it is into the current
 * one. The next step is not known, so the length of the last one stands for it; a step that takes
 * longer holds the next image until it comes. A pause or a slow city makes a step of minutes, which
 * is cut to {@link #MAX_STEP_MILLIS}, so that the blend does not crawl. It reads no clock: the
 * caller passes the time.
 */
public final class StepClock {
  /** The longest step that counts, in milliseconds. */
  public static final long MAX_STEP_MILLIS = 1000;

  private static final long UNKNOWN = -1;

  private long lastStep = UNKNOWN;
  private long stepMillis;

  /** The loops have taken their next image at {@code nowMillis}. */
  public void markStep(long nowMillis) {
    if (lastStep != UNKNOWN) {
      stepMillis = Math.min(Math.max(nowMillis - lastStep, 0), MAX_STEP_MILLIS);
    }
    lastStep = nowMillis;
  }

  /** Forgets the steps, as when the whole map is drawn anew or the game was paused. */
  public void reset() {
    lastStep = UNKNOWN;
    stepMillis = 0;
  }

  /** The share of the next image to show at {@code nowMillis}, see {@link FrameBlend#share}. */
  public double share(long nowMillis) {
    if (lastStep == UNKNOWN) {
      return 0;
    }
    return FrameBlend.share(nowMillis - lastStep, stepMillis);
  }
}
