package micropolisj.gui;

import javax.swing.Timer;

/** The {@link Scheduler} of the running game, backed by Swing timers. */
final class SwingScheduler implements Scheduler {
  private final ErrorReporter errors;

  SwingScheduler(ErrorReporter errors) {
    this.errors = errors;
  }

  @Override
  public Task repeat(int delayMillis, Runnable action) {
    Timer timer = new Timer(delayMillis, evt -> errors.guard(action));
    timer.start();
    return timer::stop;
  }
}
