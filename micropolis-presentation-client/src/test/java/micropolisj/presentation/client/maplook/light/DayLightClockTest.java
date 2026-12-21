package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.timing.FakeScheduler;
import org.junit.jupiter.api.Test;

class DayLightClockTest {
  private static final LocalTime NOON = LocalTime.of(12, 10);
  private static final LocalTime AFTERNOON = LocalTime.of(13, 5);

  private final SettableClock time = new SettableClock(NOON);
  private final FakeScheduler scheduler = new FakeScheduler();
  private final List<LightMix> shown = new ArrayList<>();
  private final DayLightClock clock = new DayLightClock(time, scheduler, shown::add);

  private static LightMix mixAt(LocalTime time) {
    return DayLight.mixAt(DayLightSteps.partOfStep(DayLightSteps.stepOf(time)));
  }

  @Test
  void showsNothingWhileItIsNotActive() {
    clock.setWatched(true);

    assertThat(shown).isEmpty();
  }

  @Test
  void showsTheLightOfTheLocalTimeAtOnceWhenItBecomesActive() {
    clock.setActive(true);

    assertThat(shown).containsExactly(mixAt(NOON));
  }

  @Test
  void asksForOneWakeUpAtTheNextStep() {
    clock.setActive(true);

    assertThat(scheduler.getRequestedDelay()).isEqualTo((int) DayLightSteps.millisToNextStep(NOON));
  }

  @Test
  void keepsOnlyOneWakeUp() {
    clock.setActive(true);
    time.set(AFTERNOON);
    scheduler.elapse();

    assertThat(scheduler.activeTasks()).isEqualTo(1);
  }

  @Test
  void showsTheNewLightWhenTheWakeUpComesInTheNextStep() {
    clock.setActive(true);
    time.set(AFTERNOON);

    scheduler.elapse();

    assertThat(shown).containsExactly(mixAt(NOON), mixAt(AFTERNOON));
  }

  @Test
  void showsNothingNewWhenTheWakeUpComesWithinTheStep() {
    clock.setActive(true);
    time.set(LocalTime.of(12, 50));

    scheduler.elapse();

    assertThat(shown).hasSize(1);
  }

  @Test
  void asksForTheRemainderOfTheStepAfterAnEarlyWakeUp() {
    clock.setActive(true);
    time.set(LocalTime.of(12, 50));

    scheduler.elapse();

    assertThat(scheduler.getRequestedDelay()).isEqualTo(10 * 60 * 1000);
  }

  @Test
  void hasNoWakeUpAfterItWasSwitchedOff() {
    clock.setActive(true);

    clock.setActive(false);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void showsTheLightAgainWhenSwitchedOnAgain() {
    clock.setActive(true);
    clock.setActive(false);

    clock.setActive(true);

    assertThat(shown).hasSize(2);
  }
}
