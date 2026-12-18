package micropolisj.presentation.client.prompt;

import java.util.concurrent.CompletionStage;

/** Shows a prompt and passes on the answer, so that tests can answer without a window. */
@FunctionalInterface
public interface PromptDialog {
  /** Completes with the index of the button the player chose. */
  CompletionStage<Integer> ask(PromptSpec spec);
}
