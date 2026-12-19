package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Failures and decisions that arrive after the question, when nothing waits for them. */
class ErrorReporterAnswerTest {
  private final FakePrompts prompts = new FakePrompts();
  private final List<String> shutdowns = new ArrayList<>();
  private final ErrorReporter errors =
      new ErrorReporter(
          prompts,
          () -> shutdowns.add("shutdown"),
          trace -> CompletableFuture.completedStage(null));
  private final CompletableFuture<String> answer = new CompletableFuture<>();

  private final Logger logger = Logger.getLogger(ErrorReporter.class.getName());
  private Level level;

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
  void reportsTheFailureOfALaterAnswer() {
    errors.reportFailureOf(answer);
    answer.completeExceptionally(new CompletionException(new IllegalStateException("late")));

    assertThat(prompts.getDetails())
        .singleElement()
        .asString()
        .contains("IllegalStateException: late");
  }

  @Test
  void staysSilentWhenTheAnswerArrives() {
    errors.reportFailureOf(answer);
    answer.complete("yes");

    assertThat(prompts.getShown()).isEmpty();
  }

  @Test
  void shutsDownOnlyOnceThePlayerHasConfirmed() {
    prompts.setErrorChoice(ErrorChoice.SHUT_DOWN);
    prompts.setShutdownConfirmed(true);
    prompts.setAnswered(answer);

    errors.guard(() -> {
      throw new IllegalStateException("boom");
    });

    assertThat(shutdowns).isEmpty();
  }
}
