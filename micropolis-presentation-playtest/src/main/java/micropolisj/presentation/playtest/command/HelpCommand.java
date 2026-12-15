package micropolisj.presentation.playtest.command;

/** Asks for the commands. */
public record HelpCommand() implements Command<Help> {

  @Override
  public Help execute(Playing playing) {
    return Help.overview();
  }
}
