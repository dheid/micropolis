package micropolisj.playtest;

/** Ends the session; the runner does not execute it. */
record QuitCommand() implements Command<QuitCommand> {

  @Override
  public QuitCommand execute(Playing playing) {
    return this;
  }
}
