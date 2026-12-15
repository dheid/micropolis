package micropolisj.presentation.client.prompt;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.io.PrintWriter;
import java.io.StringWriter;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shows unexpected errors to the player in their language, who may quit the game then. The
 * exception goes to the log and, on request, to the details, never into the message.
 */
@RequiredArgsConstructor
public final class ErrorReporter {
  private static final Logger LOG = LoggerFactory.getLogger(ErrorReporter.class);

  private final UserPrompts prompts;
  private final Runnable shutdown;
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

  private void report(Throwable error) {
    LOG.error("Unexpected error", error);
    // the open dialog keeps handling events, which may fail again; those are only logged
    if (reporting) {
      return;
    }
    reporting = true;
    try {
      ask(error);
    } finally {
      reporting = false;
    }
  }

  private void ask(Throwable error) {
    ErrorChoice choice =
        prompts.showUnexpectedError(
            STRINGS.getString("main.error_unexpected_message"), stackTraceOf(error));
    if (choice == ErrorChoice.SHUT_DOWN && prompts.confirmShutdown()) {
      shutdown.run();
    }
  }

  private static String stackTraceOf(Throwable error) {
    StringWriter text = new StringWriter();
    error.printStackTrace(new PrintWriter(text));
    return text.toString();
  }
}
