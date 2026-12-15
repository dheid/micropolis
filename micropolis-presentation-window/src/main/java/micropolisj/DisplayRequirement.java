package micropolisj;

import java.io.PrintStream;
import java.util.Optional;
import java.util.ResourceBundle;
import lombok.RequiredArgsConstructor;

/**
 * Checks that the game can open a window, so that a start without a display ends with a clear
 * message.
 */
@RequiredArgsConstructor
final class DisplayRequirement {
  private static final String MESSAGE_KEY = "display.required";

  /** The exit code of a start that needs a display it does not have. */
  static final int EXIT_CODE_WITHOUT_DISPLAY = 1;

  private final boolean headless;
  private final ResourceBundle texts;

  /** The localized sentence to show when there is no display, or empty when the game can start. */
  Optional<String> unmetMessage() {
    return headless ? Optional.of(texts.getString(MESSAGE_KEY)) : Optional.empty();
  }

  /**
   * Tells the player on {@code errorOutput} what is missing; returns the exit code to end with, 0
   * if nothing.
   */
  int reportMissingDisplayTo(PrintStream errorOutput) {
    Optional<String> message = unmetMessage();
    message.ifPresent(errorOutput::println);
    return message.isPresent() ? EXIT_CODE_WITHOUT_DISPLAY : 0;
  }
}
