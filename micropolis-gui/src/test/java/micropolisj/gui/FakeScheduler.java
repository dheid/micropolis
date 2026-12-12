package micropolisj.gui;

import java.util.ArrayList;
import java.util.List;

/** A {@link Scheduler} that only runs when a test says so. */
class FakeScheduler implements Scheduler {
  private final List<Runnable> active = new ArrayList<>();
  private int requestedDelay;

  @Override
  public Task repeat(int delayMillis, Runnable action) {
    requestedDelay = delayMillis;
    active.add(action);
    return () -> active.remove(action);
  }

  void elapse() {
    List.copyOf(active).forEach(Runnable::run);
  }

  int activeTasks() {
    return active.size();
  }

  int lastDelay() {
    return requestedDelay;
  }
}
