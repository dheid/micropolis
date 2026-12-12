package micropolisj.playtest;

/** Asks for the commands. */
record HelpCommand() implements Command<Help> {

  @Override
  public Help execute(Playing playing) {
    return Help.overview();
  }
}
