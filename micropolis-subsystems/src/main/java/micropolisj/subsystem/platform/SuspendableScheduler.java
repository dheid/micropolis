package micropolisj.subsystem.platform;

import java.util.ArrayList;
import java.util.Collection;
import lombok.RequiredArgsConstructor;

/**
 * A {@link Scheduler} whose tasks can all be halted for a while, whoever scheduled them and also
 * those scheduled in the meantime. A halted task has no timer, so it costs nothing.
 */
@RequiredArgsConstructor
public final class SuspendableScheduler implements Scheduler {
  private final Scheduler scheduler;
  private final Collection<SuspendableTask> tasks = new ArrayList<>();
  private boolean suspended;

  @Override
  public ScheduledTask repeat(int delayMillis, Runnable action) {
    SuspendableTask task = new SuspendableTask(() -> scheduler.repeat(delayMillis, action));
    tasks.add(task);
    if (!suspended) {
      task.start();
    }
    return () -> {
      task.cancel();
      tasks.remove(task);
    };
  }

  public void suspend() {
    suspended = true;
    tasks.forEach(SuspendableTask::cancel);
  }

  public void resume() {
    suspended = false;
    tasks.forEach(SuspendableTask::start);
  }
}
