package micropolisj.presentation.client.maplook.effect;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/**
 * A layer that draws on a display of a given speed: it draws the directly following frame only if
 * the probe asks for it and sleeps one beat otherwise.
 */
final class PacedDisplay {
  private static final long NANOS_PER_MILLI = 1_000_000L;
  private static final long SLEEP_MILLIS = 50;

  private final List<Double> measured = new ArrayList<>();
  private final FrameMeter meter = new FrameMeter(measured::add);
  private final FrameProbe probe = new FrameProbe();
  private long now;
  @Getter private int drawn;

  /** Lets the layer run for that long on a display that takes {@code frameMillis} a frame. */
  PacedDisplay run(long frameMillis, long millis) {
    long end = now + millis * NANOS_PER_MILLI;
    while (now < end) {
      boolean again = probe.wantsFollower(now);
      meter.frameAt(now);
      drawn++;
      if (again) {
        now += frameMillis * NANOS_PER_MILLI;
      } else {
        meter.rest();
        now += SLEEP_MILLIS * NANOS_PER_MILLI;
      }
    }
    return this;
  }

  List<Double> getAverages() {
    return List.copyOf(measured);
  }
}
