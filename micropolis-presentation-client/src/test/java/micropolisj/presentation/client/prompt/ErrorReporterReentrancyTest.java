package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ErrorReporterReentrancyTest {
  private final FakePrompts prompts = new FakePrompts();
  private final ErrorReporter errors =
      new ErrorReporter(prompts, () -> {}, trace -> CompletableFuture.completedStage(null));

  private final Logger logger = Logger.getLogger(ErrorReporter.class.getName());
  private Level level;

  private static void fail() {
    throw new IllegalStateException("boom");
  }

  /** Keeps the build output free of expected errors. */
  @BeforeEach
  void silenceLog() {
    level = logger.getLevel();
    logger.setLevel(Level.OFF);
  }

  @AfterEach
  void restoreLog() {
    logger.setLevel(level);
  }

  @Test
  void opensNoSecondDialogForAFailureWhileOneIsOpen() {
    prompts.setWhileShown(() -> errors.guard(ErrorReporterReentrancyTest::fail));
    errors.guard(ErrorReporterReentrancyTest::fail);

    assertThat(prompts.getShown()).hasSize(1);
  }

  @Test
  void reportsAgainAfterTheDialogWasClosed() {
    errors.guard(ErrorReporterReentrancyTest::fail);
    errors.guard(ErrorReporterReentrancyTest::fail);

    assertThat(prompts.getShown()).hasSize(2);
  }

  @Test
  void opensNoSecondDialogBeforeTheAnswerArrives() {
    prompts.setAnswered(new CompletableFuture<>());
    errors.guard(ErrorReporterReentrancyTest::fail);
    errors.guard(ErrorReporterReentrancyTest::fail);

    assertThat(prompts.getShown()).hasSize(1);
  }

  @Test
  void reportsAgainAfterTheAnswerArrived() {
    CompletableFuture<Boolean> answer = new CompletableFuture<>();
    prompts.setAnswered(answer);
    errors.guard(ErrorReporterReentrancyTest::fail);
    answer.complete(true);
    errors.guard(ErrorReporterReentrancyTest::fail);

    assertThat(prompts.getShown()).hasSize(2);
  }
}
