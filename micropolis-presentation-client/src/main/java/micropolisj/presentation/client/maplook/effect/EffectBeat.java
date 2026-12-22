package micropolisj.presentation.client.maplook.effect;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The time grid that all ambient effects of the map share, so that the ticks of different effects
 * fall into the same frame and the map is drawn once for all of them. A clock sleeps until the next
 * multiple of its period on the grid, counted from the zero of the frame clock, and then asks for
 * one frame. A period has to be a whole number of beats, see {@link #fits}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EffectBeat {
  /** How often the grid ticks in a second; no ambient effect draws more often. */
  public static final int BEATS_PER_SECOND = 20;

  private static final long NANOS_PER_SECOND = 1_000_000_000L;
  private static final long NANOS_PER_MILLI = 1_000_000L;
  private static final long BEAT_NANOS = NANOS_PER_SECOND / BEATS_PER_SECOND;

  /** Whether all ticks of a clock at this rate fall on the grid. */
  public static boolean fits(int framesPerSecond) {
    return framesPerSecond > 0 && BEATS_PER_SECOND % framesPerSecond == 0;
  }

  /** The beat that the frame at this time of the frame clock belongs to. */
  public static long beatOf(long frameNanos) {
    return Math.floorDiv(frameNanos, BEAT_NANOS);
  }

  /**
   * How long a clock at this rate sleeps after the frame at this time of the frame clock, in
   * milliseconds, rounded up so that it never wakes just before the point of the grid.
   */
  public static long delayMillis(long frameNanos, int framesPerSecond) {
    long period = NANOS_PER_SECOND / framesPerSecond;
    long left = period - Math.floorMod(frameNanos, period);
    return (left + NANOS_PER_MILLI - 1) / NANOS_PER_MILLI;
  }
}
