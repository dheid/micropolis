package micropolisj.gui.prompt;

import static micropolisj.gui.text.GuiStrings.STRINGS;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import lombok.RequiredArgsConstructor;

/**
 * Shows unexpected errors to the player in their language, who may quit the game then. The
 * exception goes to the log and, on request, to the details, never into the message.
 */
@RequiredArgsConstructor
public final class ErrorReporter {
  private static final Logger LOG = System.getLogger(ErrorReporter.class.getName());

  private final UserPrompts prompts;
  private final Runnable shutdown;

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
    LOG.log(Level.ERROR, "Unexpected error", error);
    switch (prompts.showUnexpectedError(STRINGS.getString("main.error_unexpected_message"))) {
      case SHOW_DETAILS -> prompts.showErrorDetails(stackTraceOf(error));
      case SHUT_DOWN -> {
        if (prompts.confirmShutdown()) {
          shutdown.run();
        }
      }
      case CLOSE -> {}
    }
  }

  private static String stackTraceOf(Throwable error) {
    StringWriter text = new StringWriter();
    error.printStackTrace(new PrintWriter(text));
    return text.toString();
  }
}
