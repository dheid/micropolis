package micropolisj.presentation.client.maplook.light;

import java.time.Clock;
import java.time.LocalTime;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.timing.ScheduledTask;
import micropolisj.foundation.timing.Scheduler;
import org.jspecify.annotations.Nullable;

/**
 * Follows the local time of the computer and tells the map the light of the day, but only when the
 * step of the day changes, so at most {@link DayLightSteps#DAY_LIGHT_STEPS} times a day. It sleeps
 * between the steps: one wake-up is scheduled for the next step, and none while nobody watches (the
 * game is paused or its window out of sight), after which it catches up at once.
 */
@RequiredArgsConstructor
public final class DayLightClock {
  private static final int NO_STEP = -1;

  private final Clock clock;
  private final Scheduler scheduler;
  private final Consumer<LightMix> show;
  private int shownStep = NO_STEP;
  private boolean active;
  private boolean watched = true;
  private @Nullable ScheduledTask wakeUp;

  /** Whether the map shows the light of the day; it shows the light of the time at once. */
  public void setActive(boolean active) {
    this.active = active;
    shownStep = NO_STEP;
    update();
  }

  /** Whether someone sees the map change: only then a wake-up is scheduled. */
  public void setWatched(boolean watched) {
    this.watched = watched;
    update();
  }

  /** Whether it is dark in the step the map shows, so that cars switch their headlights on. */
  public boolean isNight() {
    return shownStep != NO_STEP && DayLight.isNight(DayLightSteps.partOfStep(shownStep));
  }

  private void update() {
    cancelWakeUp();
    if (!active) {
      return;
    }
    LocalTime now = LocalTime.now(clock);
    showStep(DayLightSteps.stepOf(now));
    if (watched) {
      // a wake-up that comes a hair early finds the same step and asks for the rest of it
      wakeUp = scheduler.repeat((int) DayLightSteps.millisToNextStep(now), this::update);
    }
  }

  private void showStep(int step) {
    if (step != shownStep) {
      shownStep = step;
      show.accept(DayLight.mixAt(DayLightSteps.partOfStep(step)));
    }
  }

  private void cancelWakeUp() {
    if (wakeUp != null) {
      wakeUp.cancel();
      wakeUp = null;
    }
  }
}
