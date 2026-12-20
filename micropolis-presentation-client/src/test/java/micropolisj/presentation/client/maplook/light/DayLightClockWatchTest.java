package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.timing.FakeScheduler;
import org.junit.jupiter.api.Test;

class DayLightClockWatchTest {
  private static final LocalTime NOON = LocalTime.of(12, 10);
  private static final LocalTime NIGHT = LocalTime.of(23, 30);

  private final SettableClock time = new SettableClock(NOON);
  private final FakeScheduler scheduler = new FakeScheduler();
  private final List<LightMix> shown = new ArrayList<>();
  private final DayLightClock clock = new DayLightClock(time, scheduler, shown::add);

  private static LightMix mixAt(LocalTime time) {
    return DayLight.mixAt(DayLightSteps.partOfStep(DayLightSteps.stepOf(time)));
  }

  @Test
  void hasNoWakeUpWhileNobodyWatches() {
    clock.setActive(true);

    clock.setWatched(false);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void isNotWatchedAtTheStartWhenToldSoBeforeBecomingActive() {
    clock.setWatched(false);

    clock.setActive(true);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void stillShowsTheLightAtOnceWhenNobodyWatches() {
    clock.setWatched(false);

    clock.setActive(true);

    assertThat(shown).containsExactly(mixAt(NOON));
  }

  @Test
  void catchesUpAtOnceWhenTheWatchingResumes() {
    clock.setActive(true);
    clock.setWatched(false);
    time.set(NIGHT);

    clock.setWatched(true);

    assertThat(shown).containsExactly(mixAt(NOON), mixAt(NIGHT));
  }

  @Test
  void schedulesAgainWhenTheWatchingResumes() {
    clock.setActive(true);
    clock.setWatched(false);

    clock.setWatched(true);

    assertThat(scheduler.activeTasks()).isEqualTo(1);
  }
}
