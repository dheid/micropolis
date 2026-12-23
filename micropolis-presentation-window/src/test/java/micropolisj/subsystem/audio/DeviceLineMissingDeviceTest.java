package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.StreamHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeviceLineMissingDeviceTest {

  private final List<LogRecord> records = new CopyOnWriteArrayList<>();
  private final Logger logger = Logger.getLogger(DeviceLine.class.getName());
  private final Handler recorder =
      new StreamHandler() {
        @Override
        public void publish(LogRecord entry) {
          records.add(entry);
        }
      };

  @BeforeEach
  void listen() {
    logger.addHandler(recorder);
  }

  @AfterEach
  void stopListening() {
    logger.removeHandler(recorder);
  }

  @Test
  void warnsWithoutStackTraceWhenTheComputerHasNoAudioDevice() {
    try (FakeMusicDevice device = FakeMusicDevice.missing();
        DeviceLine line = new DeviceLine(device)) {
      line.open();
    }

    assertThat(records)
        .extracting(LogRecord::getLevel, LogRecord::getMessage, LogRecord::getThrown)
        .containsExactly(tuple(Level.WARNING, "Cannot play music: no device", null));
  }
}
