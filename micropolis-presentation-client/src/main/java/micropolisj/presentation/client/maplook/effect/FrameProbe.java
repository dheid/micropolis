package micropolisj.presentation.client.maplook.effect;

/**
 * Says which frames a layer that sleeps between its frames has to follow up with the directly next
 * one, because only the time between two such frames shows how fast the computer is ({@link
 * FrameMeter}). When the layer starts it measures a whole sample in one burst, afterwards only a
 * pair of frames about once a second; a slow pair starts another burst, so that a slow computer is
 * judged within seconds. Call it on the user interface thread only.
 */
public final class FrameProbe {
  private static final long PAIR_NANOS = 1_000_000_000L;
  private static final double NANOS_PER_MILLI = 1_000_000.0;

  private int burstLeft = FrameMeter.SAMPLE_FRAMES;
  private long previousNanos;
  private long measuredNanos;
  private boolean isFollowing;

  /** Whether the layer should draw the frame directly after the one at this time as well. */
  public boolean wantsFollower(long nanos) {
    if (isFollowing && isSlow(nanos - previousNanos)) {
      burstLeft = FrameMeter.SAMPLE_FRAMES;
    }
    boolean wanted = burstLeft > 0 || (!isFollowing && nanos - measuredNanos >= PAIR_NANOS);
    if (wanted) {
      burstLeft = Math.max(0, burstLeft - 1);
      measuredNanos = nanos;
    }
    previousNanos = nanos;
    isFollowing = wanted;
    return wanted;
  }

  /** The next frame does not follow the last one directly. */
  public void rest() {
    isFollowing = false;
  }

  // a gap that long is a stop of the map and no slow frame
  private static boolean isSlow(long intervalNanos) {
    return intervalNanos > EffectBudget.SLOW_FRAME_MILLIS * NANOS_PER_MILLI
        && intervalNanos <= FrameMeter.REST_NANOS;
  }
}
