package micropolisj.playtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.lang.System.Logger.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LogWatchTest {

  private final Findings findings = new Findings();

  /** The test warnings stay out of the build log, which CI searches for warnings. */
  private static final Logger GAME = Logger.getLogger("micropolisj.engine");

  @BeforeEach
  void silenceTheConsole() {
    GAME.setUseParentHandlers(false);
  }

  @AfterEach
  void restoreTheConsole() {
    GAME.setUseParentHandlers(true);
  }

  private static void log(Level level) {
    System.getLogger("micropolisj.engine.Example").log(level, "odd tile");
  }

  @Test
  void reportsAWarningOfTheGame() {
    LogWatch watch = new LogWatch(findings, () -> 7);
    try (watch) {
      log(Level.WARNING);
    }

    assertThat(findings.all())
        .extracting(Finding::check, Finding::week)
        .containsExactly(tuple(Check.LOG_WARNING, 7));
  }

  @Test
  void ignoresWhatIsNoWarning() {
    LogWatch watch = new LogWatch(findings, () -> 0);
    try (watch) {
      log(Level.INFO);
    }

    assertThat(findings.all()).isEmpty();
  }

  @Test
  void stopsListeningWhenClosed() {
    new LogWatch(findings, () -> 0).close();

    log(Level.WARNING);

    assertThat(findings.all()).isEmpty();
  }
}
