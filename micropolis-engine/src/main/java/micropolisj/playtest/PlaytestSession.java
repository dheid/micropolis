package micropolisj.playtest;

import org.jspecify.annotations.Nullable;

/** A game played by commands. */
final class PlaytestSession implements Game<StatusReport> {

  private final PlayedCity played = new PlayedCity();
  private final SessionCommands session;
  private final Playing playing;

  PlaytestSession(int maxSteps) {
    session = new SessionCommands(played, maxSteps);
    playing =
        new Playing(
            session,
            new PlayCommands(played),
            new OptionCommands(played),
            new ViewCommands(played));
  }

  @Override
  public Record execute(Command<?> command) throws CommandException {
    return command.execute(playing);
  }

  @Override
  public boolean isStepLimitReached() {
    return session.isStepLimitReached();
  }

  @Override
  public int stepsTaken() {
    return session.stepsTaken();
  }

  @Override
  public @Nullable StatusReport summary() {
    return played.summary();
  }
}
