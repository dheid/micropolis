package micropolisj.presentation.client.prompt;

import java.util.ResourceBundle;
import lombok.RequiredArgsConstructor;

/** The prompt before the game returns to the checkpoint. */
@RequiredArgsConstructor
final class CheckpointSpecs {
  private final PromptSpecs specs;
  private final ResourceBundle strings;

  /** Cancel is the default, because returning loses what the player did since the checkpoint. */
  PromptSpec restore() {
    return specs.confirmation(
        strings.getString("checkpoint.title"),
        strings.getString("checkpoint.query"),
        strings.getString("checkpoint.confirm"));
  }
}
