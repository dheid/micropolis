package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ErrorReporterProblemReportTest {

  private final FakePrompts prompts = new FakePrompts();
  private final List<String> reports = new ArrayList<>();
  private final ErrorReporter errors =
      new ErrorReporter(
          prompts,
          () -> {},
          trace -> {
            reports.add(trace);
            return CompletableFuture.completedStage(null);
          });
  private final Logger logger = Logger.getLogger(ErrorReporter.class.getName());
  private Level level;

  // the expected error stays out of the build output
  @BeforeEach
  void silenceLog() {
    level = logger.getLevel();
    logger.setLevel(Level.OFF);
  }

  @AfterEach
  void restoreLog() {
    logger.setLevel(level);
  }

  private static void fail() {
    throw new IllegalStateException("boom");
  }

  @Test
  void reportsTheStackTraceWhenThePlayerWantsTo() {
    prompts.setErrorChoice(ErrorChoice.REPORT);
    errors.guard(ErrorReporterProblemReportTest::fail);

    assertThat(reports).singleElement().asString().contains("IllegalStateException: boom");
  }
}
