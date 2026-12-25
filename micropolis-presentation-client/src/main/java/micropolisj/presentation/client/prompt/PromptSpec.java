package micropolisj.presentation.client.prompt;

import java.util.List;
import lombok.With;

/**
 * What a prompt shows: a title, a message, optional details that unfold on request and the labels
 * of the buttons from left to right. Enter chooses the default button, Escape and closing the
 * window choose the cancel button; the indexes tell the answer.
 *
 * @param details the text that unfolds on request, empty for none
 * @param defaultButton the index of the button Enter chooses, never a destructive one
 * @param cancelButton the index of the button Escape and closing the window choose
 * @param kind what the prompt is, which its icon shows
 * @param destructiveButton the index of the button that destroys something, {@link #NONE} if none
 * @param compact whether it takes little room, because it stands over a compact dialog
 */
public record PromptSpec(
    String title,
    String message,
    String details,
    List<String> buttons,
    int defaultButton,
    int cancelButton,
    PromptKind kind,
    int destructiveButton,
    @With boolean compact) {

  /** The {@link #destructiveButton} of a prompt whose buttons destroy nothing. */
  public static final int NONE = -1;

  public PromptSpec {
    buttons = List.copyOf(buttons);
  }

  /** A prompt with the usual margins and buttons. */
  public PromptSpec(
      String title,
      String message,
      String details,
      List<String> buttons,
      int defaultButton,
      int cancelButton,
      PromptKind kind,
      int destructiveButton) {
    this(
        title,
        message,
        details,
        buttons,
        defaultButton,
        cancelButton,
        kind,
        destructiveButton,
        /* compact= */ false);
  }

  public boolean hasDetails() {
    return !details.isEmpty();
  }
}
