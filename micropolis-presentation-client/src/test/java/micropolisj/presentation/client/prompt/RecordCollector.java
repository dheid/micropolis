package micropolisj.presentation.client.prompt;

import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import lombok.RequiredArgsConstructor;

/** Collects what a {@code java.util.logging} logger publishes, the backend of System.Logger. */
@RequiredArgsConstructor
final class RecordCollector extends Handler {
  private final List<LogRecord> records;

  @Override
  public void publish(LogRecord logRecord) {
    records.add(logRecord);
  }

  @Override
  public void flush() {
    // nothing is buffered
  }

  @Override
  public void close() {
    // nothing to release
  }
}
