package micropolisj.gui.prompt;

import java.io.PrintWriter;
import java.io.StringWriter;
import lombok.RequiredArgsConstructor;

/** Shows unexpected errors to the player, who may quit the game then. */
@RequiredArgsConstructor
public final class ErrorReporter {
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
    switch (prompts.showUnexpectedError(error)) {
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
