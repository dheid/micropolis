package micropolisj.subsystem.platform;

import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/** A task of the {@link SuspendableScheduler} that can be started again after cancelling it. */
@RequiredArgsConstructor
final class SuspendableTask implements ScheduledTask {
  private final Supplier<ScheduledTask> schedule;
  private @Nullable ScheduledTask running;

  void start() {
    if (running == null) {
      running = schedule.get();
    }
  }

  @Override
  public void cancel() {
    if (running != null) {
      running.cancel();
      running = null;
    }
  }
}
