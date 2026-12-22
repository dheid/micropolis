package micropolisj.presentation.client.maplook.effect;

import java.util.function.DoubleConsumer;
import lombok.RequiredArgsConstructor;

/**
 * Measures how long the frames of the map take without a loop or timer of its own: whoever draws a
 * frame reports its time, and every {@link #SAMPLE_FRAMES} intervals between two frames the average
 * goes to the listener in milliseconds. A long gap is no slow frame but a rest of the map, which
 * draws nothing while nothing moves, so the interval over it does not count; the same frame
 * reported twice (by two layers) counts once. Call it on the user interface thread only.
 */
@RequiredArgsConstructor
public final class FrameMeter {
  /** How many intervals between frames make one sample. */
  public static final int SAMPLE_FRAMES = 120;

  // a frame that took longer than a quarter of a second is a stop of the map, not a slow frame
  static final long REST_NANOS = 250_000_000L;
  private static final double NANOS_PER_MILLI = 1_000_000.0;

  private final DoubleConsumer averages;
  private long previousNanos;
  private boolean hasPrevious;
  private long sumNanos;
  private int intervals;

  /** A frame was drawn at this time of the frame clock, in nanoseconds. */
  public void frameAt(long nanos) {
    if (hasPrevious && nanos <= previousNanos) {
      return;
    }
    long interval = nanos - previousNanos;
    boolean counts = hasPrevious && interval <= REST_NANOS;
    previousNanos = nanos;
    hasPrevious = true;
    if (counts) {
      add(interval);
    }
  }

  /**
   * The next frame does not follow the last one directly, so the time up to it does not count. Who
   * sleeps between frames says so, or the sleep would count as a slow frame.
   */
  public void rest() {
    hasPrevious = false;
  }

  private void add(long intervalNanos) {
    sumNanos += intervalNanos;
    intervals++;
    if (intervals == SAMPLE_FRAMES) {
      double average = sumNanos / NANOS_PER_MILLI / SAMPLE_FRAMES;
      sumNanos = 0;
      intervals = 0;
      averages.accept(average);
    }
  }
}
