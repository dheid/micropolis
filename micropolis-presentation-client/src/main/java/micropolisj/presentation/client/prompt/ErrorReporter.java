package micropolisj.presentation.client.prompt;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shows unexpected errors to the player in their language, who may quit the game then or report the
 * problem. The exception goes to the log and, on request, to the details, never into the message.
 */
@RequiredArgsConstructor
public final class ErrorReporter {
  private static final Logger LOG = LoggerFactory.getLogger(ErrorReporter.class);

  private final UserPrompts prompts;
  private final Runnable shutdown;
  private final Function<String, CompletionStage<?>> reporter;
  private boolean reporting;

  /** Runs {@code action} and reports anything it throws instead of letting it get lost. */
  @SuppressWarnings("PMD.AvoidCatchingGenericException") // the last line of defense
  public void guard(Runnable action) {
    try {
      action.run();
    } catch (RuntimeException | Error e) {
      report(e);
    }
  }

  /**
   * Reports the failure of an answer that arrives later, which no caller would see otherwise,
   * because nothing waits for the answer.
   */
  public void reportFailureOf(CompletionStage<?> answer) {
    answer.whenComplete((ignored, failure) -> {
      if (failure != null) {
        report(failure instanceof CompletionException ? causeOf(failure) : failure);
      }
    });
  }

  private void report(Throwable error) {
    LOG.error("Unexpected error", error);
    // the open dialog keeps handling events, which may fail again; those are only logged
    if (reporting) {
      return;
    }
    reporting = true;
    CompletionStage<Boolean> answered = CompletableFuture.completedStage(false);
    try {
      answered = ask(error);
    } finally {
      answered.whenComplete((ignored, failure) -> reporting = false);
    }
  }

  /** Completes with whether the game was shut down. */
  private CompletionStage<Boolean> ask(Throwable error) {
    return prompts
        .showUnexpectedError(
            STRINGS.getString("main.error_unexpected_message"), stackTraceOf(error))
        .thenCompose(choice -> answer(choice, stackTraceOf(error)))
        .thenApply(confirmed -> {
          if (confirmed) {
            shutdown.run();
          }
          return confirmed;
        });
  }

  /** Does what the player chose and completes with whether the game is to be shut down. */
  private CompletionStage<Boolean> answer(ErrorChoice choice, String stackTrace) {
    return switch (choice) {
      case SHUT_DOWN -> prompts.confirmShutdown();
      case REPORT -> reporter.apply(stackTrace).thenApply(ignored -> false);
      case CLOSE -> CompletableFuture.completedStage(false);
    };
  }

  private static Throwable causeOf(Throwable failure) {
    Throwable cause = failure.getCause();
    return cause == null ? failure : cause;
  }

  private static String stackTraceOf(Throwable error) {
    StringWriter text = new StringWriter();
    error.printStackTrace(new PrintWriter(text));
    return text.toString();
  }
}
