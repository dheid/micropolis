package micropolisj.gui.platform;

import java.util.function.Consumer;
import javax.swing.Timer;

/** The {@link Scheduler} of the running game, backed by Swing timers. */
public final class SwingScheduler implements Scheduler {
  private final Consumer<Runnable> guard;

  /**
   * @param guard runs every tick, so that it can deal with failures
   */
  public SwingScheduler(Consumer<Runnable> guard) {
    this.guard = guard;
  }

  @Override
  public Task repeat(int delayMillis, Runnable action) {
    Timer timer = new Timer(delayMillis, evt -> guard.accept(action));
    timer.start();
    return timer::stop;
  }
}
