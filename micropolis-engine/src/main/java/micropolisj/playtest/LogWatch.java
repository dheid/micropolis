package micropolisj.playtest;

import java.util.function.IntSupplier;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Turns warnings the game logs into findings. The game logs through {@code System.Logger}, which
 * can only be listened to through the logging of the JDK behind it.
 */
final class LogWatch extends Handler implements AutoCloseable {

  private final Logger game = Logger.getLogger("micropolisj.engine");
  private final Findings findings;
  private final IntSupplier week;

  LogWatch(Findings findings, IntSupplier week) {
    super();
    this.findings = findings;
    this.week = week;
    setLevel(Level.WARNING);
    game.addHandler(this);
  }

  @Override
  public void publish(LogRecord entry) {
    if (isLoggable(entry)) {
      // the unformatted message, so that changing numbers do not make a new finding
      String message = String.valueOf(entry.getMessage());
      findings.report(
          new Observation(
              Check.LOG_WARNING,
              entry.getLevel().getName(),
              entry.getLoggerName() + " " + message,
              null,
              null,
              entry.getLoggerName() + ": " + message),
          week.getAsInt());
    }
  }

  @Override
  public void flush() {
    // nothing is buffered
  }

  @Override
  public void close() {
    game.removeHandler(this);
  }
}
