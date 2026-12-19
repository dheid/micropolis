package micropolisj.subsystem.platform;

import java.util.function.Consumer;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Passes the warnings and errors of the log on as text with their stack trace, so that the report
 * of a problem can show them. The log itself goes to the console as before.
 */
public final class LogRecorder extends Handler {

  // enough for the start of a stack trace; the trace of an endless recursion has 1,000 lines
  private static final int LONGEST_ENTRY = 4000;

  private final Consumer<String> entries;

  LogRecorder(Consumer<String> entries) {
    this.entries = entries;
    setLevel(Level.WARNING);
    setFormatter(new SimpleFormatter());
  }

  /** Listens to everything that the program logs from now on. */
  public static void install(Consumer<String> entries) {
    Logger.getLogger("").addHandler(new LogRecorder(entries));
  }

  @Override
  public void publish(LogRecord entry) {
    if (isLoggable(entry)) {
      String text = getFormatter().format(entry);
      entries.accept(text.substring(0, Math.min(LONGEST_ENTRY, text.length())));
    }
  }

  @Override
  public void flush() {
    // every entry is passed on at once
  }

  @Override
  public void close() {
    // holds nothing that has to be closed
  }
}
