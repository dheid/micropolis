package micropolisj.presentation.playtest.protocol;

/** A command that cannot be carried out, such as a typo; the session goes on. */
public final class CommandException extends Exception {
  private static final long serialVersionUID = 1L;

  public CommandException(String message) {
    super(message);
  }

  public CommandException(String message, Throwable cause) {
    super(message, cause);
  }
}
