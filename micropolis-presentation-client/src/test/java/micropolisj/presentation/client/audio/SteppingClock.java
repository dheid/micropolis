package micropolisj.presentation.client.audio;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** A clock that moves only when a test says so; it starts at noon. */
final class SteppingClock extends Clock {
  private Instant now = LocalDate.EPOCH.atTime(LocalTime.NOON).toInstant(ZoneOffset.UTC);

  void set(LocalTime time) {
    now = LocalDate.EPOCH.atTime(time).toInstant(ZoneOffset.UTC);
  }

  void advance(Duration time) {
    now = now.plus(time);
  }

  @Override
  public ZoneId getZone() {
    return ZoneOffset.UTC;
  }

  @Override
  public Clock withZone(ZoneId zone) {
    return this;
  }

  @Override
  public Instant instant() {
    return now;
  }
}
