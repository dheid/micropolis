package micropolisj.presentation.client.prompt;

import java.util.List;

/**
 * What a prompt shows: a title, a message, optional details that unfold on request and the labels
 * of the buttons from left to right. Enter chooses the default button, Escape and closing the
 * window choose the cancel button; the indexes tell the answer.
 *
 * @param details the text that unfolds on request, empty for none
 * @param defaultButton the index of the button Enter chooses, never a destructive one
 * @param cancelButton the index of the button Escape and closing the window choose
 */
public record PromptSpec(
    String title,
    String message,
    String details,
    List<String> buttons,
    int defaultButton,
    int cancelButton) {

  public PromptSpec {
    buttons = List.copyOf(buttons);
  }

  public boolean hasDetails() {
    return !details.isEmpty();
  }
}
