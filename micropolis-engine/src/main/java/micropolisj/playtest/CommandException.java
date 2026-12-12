package micropolisj.playtest;

/** A command that cannot be carried out, such as a typo; the session goes on. */
final class CommandException extends Exception {
  private static final long serialVersionUID = 1L;

  CommandException(String message) {
    super(message);
  }

  CommandException(String message, Throwable cause) {
    super(message, cause);
  }
}
