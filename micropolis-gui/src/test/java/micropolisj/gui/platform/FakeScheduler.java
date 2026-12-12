package micropolisj.gui.platform;

import java.util.ArrayList;
import java.util.List;

/** A {@link Scheduler} that only runs when a test says so. */
public class FakeScheduler implements Scheduler {
  private final List<Runnable> active = new ArrayList<>();
  private int requestedDelay;

  @Override
  public Task repeat(int delayMillis, Runnable action) {
    requestedDelay = delayMillis;
    active.add(action);
    return () -> active.remove(action);
  }

  public void elapse() {
    List.copyOf(active).forEach(Runnable::run);
  }

  public int activeTasks() {
    return active.size();
  }

  public int lastDelay() {
    return requestedDelay;
  }
}
