package micropolisj.presentation.client.maplook.light;

import java.time.Duration;
import java.time.LocalTime;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The steps of the light of the day, which follow the local time of the computer: the light changes
 * in {@link #DAY_LIGHT_STEPS} steps per day, so that the map is not drawn anew in between.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DayLightSteps {
  /** The light changes in this many steps per day, so that the map is not drawn anew in between. */
  public static final int DAY_LIGHT_STEPS = 24;

  /**
   * The local time at which the day of the light begins with the dawn, so that the dawn shines at
   * six, noon is day, the dusk falls at about six in the evening and the night lasts from the
   * evening until five.
   */
  private static final LocalTime DAWN_STARTS_AT = LocalTime.of(5, 0);

  private static final long MILLIS_PER_DAY = Duration.ofDays(1).toMillis();
  private static final long MILLIS_PER_STEP = MILLIS_PER_DAY / DAY_LIGHT_STEPS;
  private static final long NANOS_PER_MILLI = 1_000_000L;

  /** The step of the day, from 0 to {@code DAY_LIGHT_STEPS - 1}, that {@code time} lies in. */
  public static int stepOf(LocalTime time) {
    // integer arithmetic, so that an hour sharp is always the first moment of its step
    return (int) (millisSinceDayStart(time) * DAY_LIGHT_STEPS / MILLIS_PER_DAY);
  }

  /** The part of the day, from 0 up to but not including 1, at which {@code step} begins. */
  public static float partOfStep(int step) {
    return step / (float) DAY_LIGHT_STEPS;
  }

  /** How long until the next step of the day begins, from 1 millisecond up to a whole step. */
  public static long millisToNextStep(LocalTime time) {
    return MILLIS_PER_STEP - millisSinceDayStart(time) % MILLIS_PER_STEP;
  }

  private static long millisSinceDayStart(LocalTime time) {
    long millisOfDay = time.toNanoOfDay() / NANOS_PER_MILLI;
    return Math.floorMod(
        millisOfDay - DAWN_STARTS_AT.toNanoOfDay() / NANOS_PER_MILLI, MILLIS_PER_DAY);
  }
}
