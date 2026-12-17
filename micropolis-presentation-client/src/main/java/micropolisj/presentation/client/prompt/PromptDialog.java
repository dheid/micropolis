package micropolisj.presentation.client.prompt;

/** Shows a prompt and waits for the answer, so that tests can answer without a window. */
@FunctionalInterface
public interface PromptDialog {

  /** Returns the index of the button the player chose. */
  int ask(PromptSpec spec);
}
