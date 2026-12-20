package micropolisj.presentation.client.maplook.light;

import java.util.Optional;

/**
 * Follows the city time and says when the light of the map has to change: only when the step of the
 * day changes, so that it changes at most {@link DayLight#DAY_LIGHT_STEPS} times a day.
 */
public final class DayLightClock {
  private static final int NO_STEP = -1;

  private int shownStep = NO_STEP;

  /** The light for {@code cityTime}, unless the map shows the light of that step already. */
  public Optional<LightMix> mixFor(int cityTime) {
    int step = DayLight.stepOf(DayLight.partOfDay(cityTime));
    if (step == shownStep) {
      return Optional.empty();
    }
    shownStep = step;
    return Optional.of(DayLight.mixAt(DayLight.partOfStep(step)));
  }

  /** Forgets what is shown, so that the next time gives a tint again. */
  public void reset() {
    shownStep = NO_STEP;
  }
}
