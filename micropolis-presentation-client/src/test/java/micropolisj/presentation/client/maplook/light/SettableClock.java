package micropolisj.presentation.client.maplook.light;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** A clock of the local time that moves only when a test says so. */
final class SettableClock extends Clock {
  private Instant now;

  SettableClock(LocalTime time) {
    set(time);
  }

  void set(LocalTime time) {
    now = LocalDate.EPOCH.atTime(time).toInstant(ZoneOffset.UTC);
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
