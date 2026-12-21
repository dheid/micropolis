package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.timing.FakeScheduler;
import org.junit.jupiter.api.Test;

class DayLightClockNightTest {
  private static final LocalTime NOON = LocalTime.of(12, 10);
  private static final LocalTime NIGHT = LocalTime.of(23, 30);

  private final SettableClock time = new SettableClock(NOON);
  private final FakeScheduler scheduler = new FakeScheduler();
  private final List<LightMix> shown = new ArrayList<>();
  private final DayLightClock clock = new DayLightClock(time, scheduler, shown::add);

  @Test
  void itIsNightInTheNight() {
    time.set(NIGHT);
    clock.setActive(true);

    assertThat(clock.isNight()).isTrue();
  }

  @Test
  void itIsNoNightAtNoon() {
    clock.setActive(true);

    assertThat(clock.isNight()).isFalse();
  }

  @Test
  void itIsNoNightWhileItIsNotActive() {
    time.set(NIGHT);

    assertThat(clock.isNight()).isFalse();
  }
}
