package micropolisj.presentation.client.game;

import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.IntConsumer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Checks that the game can open a window, so that a start without a display ends with a clear
 * message.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class DisplayRequirement {
  private static final Logger LOG = LoggerFactory.getLogger(DisplayRequirement.class);
  private static final String MESSAGE_KEY = "display.required";

  /** The exit code of a start that needs a display it does not have. */
  static final int EXIT_CODE_WITHOUT_DISPLAY = 1;

  private final boolean headless;
  private final ResourceBundle texts;

  /** The localized sentence to show when there is no display, or empty when the game can start. */
  public Optional<String> unmetMessage() {
    return headless ? Optional.of(texts.getString(MESSAGE_KEY)) : Optional.empty();
  }

  /** Logs what is missing and ends the program through {@code exit}. */
  public void exitUnlessMet(IntConsumer exit) {
    unmetMessage()
        .ifPresent(message -> {
          LOG.error(message);
          exit.accept(EXIT_CODE_WITHOUT_DISPLAY);
        });
  }
}
