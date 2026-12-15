package micropolisj.subsystem.render;

import java.awt.Point;
import java.util.Collection;
import java.util.HashSet;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.subsystem.platform.ScheduledTask;
import micropolisj.subsystem.platform.Scheduler;
import org.jspecify.annotations.Nullable;

/**
 * Makes the bolt on zones without power blink. The timer runs only while the map is shown and the
 * blinking is not paused.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ZoneBlinker {
  private static final int BLINK_MILLIS = 500;

  private final Scheduler scheduler;
  private final Consumer<Point> repaint;
  private final Collection<Point> zones = new HashSet<>();
  private @Nullable ScheduledTask task;
  private boolean shown;
  private boolean paused;

  @Getter(AccessLevel.PACKAGE)
  private boolean on;

  /** Called for every unpowered zone that gets painted. */
  void unpowered(int x, int y) {
    zones.add(new Point(x, y));
  }

  void start() {
    shown = true;
    schedule();
  }

  void stop() {
    shown = false;
    cancelTask();
  }

  /** Stops the timer and leaves the bolts visible, so that the missing power stays readable. */
  void pause() {
    paused = true;
    cancelTask();
    if (!on) {
      on = true;
      zones.forEach(repaint);
    }
  }

  void resume() {
    paused = false;
    schedule();
  }

  private void schedule() {
    if (shown && !paused && task == null) {
      task = scheduler.repeat(BLINK_MILLIS, this::blink);
    }
  }

  private void cancelTask() {
    if (task != null) {
      task.cancel();
      task = null;
    }
  }

  private void blink() {
    if (zones.isEmpty()) {
      return;
    }
    on = !on;
    zones.forEach(repaint);
    zones.clear();
  }
}
