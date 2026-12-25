package micropolisj.presentation.client.prompt;

/** Turns the index of the chosen button into what the prompt decides. */
public final class PromptAnswers {

  private static final int UNEXPECTED_ERROR_BUTTONS = 3;
  private static final int QUIT_BUTTON = 0;
  private static final int REPORT_BUTTON = 1;
  private static final int SAVE_BUTTON = 2;
  private static final int DONT_SAVE_BUTTON = 0;

  private PromptAnswers() {}

  /** Unexpected errors offer Quit first; the plain error has only Close. */
  public static ErrorChoice errorChoice(PromptSpec spec, int button) {
    if (spec.buttons().size() < UNEXPECTED_ERROR_BUTTONS) {
      return ErrorChoice.CLOSE;
    }
    return switch (button) {
      case QUIT_BUTTON -> ErrorChoice.SHUT_DOWN;
      case REPORT_BUTTON -> ErrorChoice.REPORT;
      default -> ErrorChoice.CLOSE;
    };
  }

  public static SaveChoice saveChoice(int button) {
    return switch (button) {
      case SAVE_BUTTON -> SaveChoice.SAVE;
      case DONT_SAVE_BUTTON -> SaveChoice.DISCARD;
      default -> SaveChoice.CANCEL;
    };
  }

  /** The answer to the question of {@link HighscoreSpecs#removalOfPublished}. */
  public static RemovalChoice removalChoice(int button) {
    return switch (button) {
      case 0 -> RemovalChoice.BOTH;
      case 1 -> RemovalChoice.ONLY_HERE;
      default -> RemovalChoice.CANCEL;
    };
  }

  /** The action of a confirmation is its first button. */
  public static boolean isConfirmed(int button) {
    return button == 0;
  }
}
