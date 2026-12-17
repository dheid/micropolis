package micropolisj.presentation.client.prompt;

/** Turns the index of the chosen button into what the prompt decides. */
public final class PromptAnswers {

  private static final int SAVE_BUTTON = 2;
  private static final int DONT_SAVE_BUTTON = 0;

  private PromptAnswers() {}

  /** Unexpected errors offer Quit first; the plain error has only Close. */
  public static ErrorChoice errorChoice(PromptSpec spec, int button) {
    return spec.buttons().size() > 1 && button == 0 ? ErrorChoice.SHUT_DOWN : ErrorChoice.CLOSE;
  }

  public static SaveChoice saveChoice(int button) {
    return switch (button) {
      case SAVE_BUTTON -> SaveChoice.SAVE;
      case DONT_SAVE_BUTTON -> SaveChoice.DISCARD;
      default -> SaveChoice.CANCEL;
    };
  }

  /** The action of a confirmation is its first button. */
  public static boolean isConfirmed(int button) {
    return button == 0;
  }
}
