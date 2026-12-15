package micropolisj.presentation.playtest.command;

/** Ends the session; the runner does not execute it. */
public record QuitCommand() implements Command<QuitCommand> {

  @Override
  public QuitCommand execute(Playing playing) {
    return this;
  }
}
