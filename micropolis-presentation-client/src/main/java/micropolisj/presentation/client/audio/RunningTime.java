package micropolisj.presentation.client.audio;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import lombok.Getter;

/** A stopwatch that stands still while the simulation is halted. */
final class RunningTime {
  private final Clock clock;
  private Duration counted = Duration.ZERO;
  private Instant since;
  @Getter private boolean held;

  RunningTime(Clock clock) {
    this.clock = clock;
    since = clock.instant();
  }

  void restart() {
    counted = Duration.ZERO;
    since = clock.instant();
  }

  void hold(boolean hold) {
    counted = elapsed();
    since = clock.instant();
    held = hold;
  }

  Duration elapsed() {
    return held ? counted : counted.plus(Duration.between(since, clock.instant()));
  }
}
