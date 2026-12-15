package micropolisj.subsystem.platform;

import java.util.function.Consumer;
import javax.swing.Timer;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.timing.ScheduledTask;
import micropolisj.foundation.timing.Scheduler;

/** The {@link Scheduler} of the running game, backed by Swing timers. */
@RequiredArgsConstructor
public final class SwingScheduler implements Scheduler {
  // runs every tick, so that it can deal with failures
  private final Consumer<Runnable> guard;

  @Override
  public ScheduledTask repeat(int delayMillis, Runnable action) {
    Timer timer = new Timer(delayMillis, evt -> guard.accept(action));
    timer.start();
    return timer::stop;
  }
}
