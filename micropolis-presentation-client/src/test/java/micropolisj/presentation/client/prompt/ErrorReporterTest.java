package micropolisj.presentation.client.prompt;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ErrorReporterTest {
  private final FakePrompts prompts = new FakePrompts();
  private final List<String> shutdowns = new ArrayList<>();
  private final ErrorReporter errors =
      new ErrorReporter(
          prompts,
          () -> shutdowns.add("shutdown"),
          trace -> CompletableFuture.completedStage(null));

  private final List<LogRecord> records = new ArrayList<>();
  private final Handler collector = new RecordCollector(records);
  private final Logger logger = Logger.getLogger(ErrorReporter.class.getName());
  private boolean parentHandlers;
  private final IllegalStateException failure = new IllegalStateException("boom");

  private void fail() {
    throw failure;
  }

  /** Collects the log instead of printing it, so the build output stays free of expected errors. */
  @BeforeEach
  void collectLog() {
    parentHandlers = logger.getUseParentHandlers();
    logger.addHandler(collector);
    logger.setUseParentHandlers(false);
  }

  @AfterEach
  void restoreLog() {
    logger.removeHandler(collector);
    logger.setUseParentHandlers(parentHandlers);
  }

  @Test
  void staysSilentWhenNothingFails() {
    errors.guard(() -> {});

    assertThat(prompts.getShown()).isEmpty();
  }

  @Test
  void tellsThePlayerInTheirLanguageWhatToDo() {
    errors.guard(this::fail);

    assertThat(prompts.getShown())
        .containsExactly("unexpected " + STRINGS.getString("main.error_unexpected_message"));
  }

  @Test
  void keepsTheExceptionOutOfTheMessage() {
    errors.guard(this::fail);

    assertThat(prompts.getShown()).singleElement().asString().doesNotContain("Exception", "boom");
  }

  @Test
  void logsTheFailureWithItsStackTrace() {
    errors.guard(this::fail);

    assertThat(records).extracting(LogRecord::getThrown).containsExactly(failure);
  }

  @Test
  void offersTheStackTraceAsDetails() {
    errors.guard(this::fail);

    assertThat(prompts.getDetails())
        .singleElement()
        .asString()
        .contains("IllegalStateException: boom");
  }

  @Test
  void shutsDownWhenConfirmed() {
    prompts.setErrorChoice(ErrorChoice.SHUT_DOWN);
    prompts.setShutdownConfirmed(true);
    errors.guard(this::fail);

    assertThat(shutdowns).hasSize(1);
  }

  @Test
  void keepsRunningWhenShutdownIsNotConfirmed() {
    prompts.setErrorChoice(ErrorChoice.SHUT_DOWN);
    errors.guard(this::fail);

    assertThat(shutdowns).isEmpty();
  }
}
