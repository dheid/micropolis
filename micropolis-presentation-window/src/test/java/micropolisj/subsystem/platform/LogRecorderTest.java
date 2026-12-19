package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import org.junit.jupiter.api.Test;

class LogRecorderTest {

  private final List<String> entries = new ArrayList<>();
  private final LogRecorder recorder = new LogRecorder(entries::add);

  private void publish(Level level, String message, Throwable error) {
    LogRecord entry = new LogRecord(level, message);
    entry.setThrown(error);
    recorder.publish(entry);
  }

  @Test
  void passesOnAWarningWithItsError() {
    publish(Level.WARNING, "no sound", new IllegalStateException("busy"));

    assertThat(entries.getFirst()).contains("no sound", "IllegalStateException: busy", "\tat ");
  }

  @Test
  void ignoresWhatIsNoProblem() {
    publish(Level.INFO, "started", new IllegalStateException("busy"));

    assertThat(entries).isEmpty();
  }

  @Test
  void shortensALongEntry() {
    publish(Level.SEVERE, "x".repeat(9000), new IllegalStateException("busy"));

    assertThat(entries.getFirst()).hasSize(4000);
  }
}
