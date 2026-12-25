package micropolisj.presentation.playtest.verify;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** A clock that moves on by the same time whenever it is asked. */
final class TickingClock extends Clock {

  private final Duration step;

  private Instant now = Instant.parse("2027-01-10T12:00:00Z");

  TickingClock(Duration step) {
    super();
    this.step = step;
  }

  @Override
  public Instant instant() {
    now = now.plus(step);
    return now;
  }

  @Override
  public ZoneId getZone() {
    return ZoneOffset.UTC;
  }

  @Override
  public Clock withZone(ZoneId zone) {
    return this;
  }
}
