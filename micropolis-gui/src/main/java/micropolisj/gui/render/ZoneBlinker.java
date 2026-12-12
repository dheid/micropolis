package micropolisj.gui.render;

import java.awt.Point;
import java.util.Collection;
import java.util.HashSet;
import java.util.function.Consumer;
import micropolisj.gui.platform.Scheduler;
import org.jspecify.annotations.Nullable;

/** Makes the bolt on zones without power blink. */
final class ZoneBlinker {
  private static final int BLINK_MILLIS = 500;

  private final Scheduler scheduler;
  private final Consumer<Point> repaint;
  private final Collection<Point> zones = new HashSet<>();
  private Scheduler.@Nullable Task task;
  private boolean on;

  ZoneBlinker(Scheduler scheduler, Consumer<Point> repaint) {
    this.scheduler = scheduler;
    this.repaint = repaint;
  }

  /** Whether the bolt is to be painted now. */
  boolean isOn() {
    return on;
  }

  /** Called for every unpowered zone that gets painted. */
  void unpowered(int x, int y) {
    zones.add(new Point(x, y));
  }

  void start() {
    if (task == null) {
      task = scheduler.repeat(BLINK_MILLIS, this::blink);
    }
  }

  void stop() {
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
