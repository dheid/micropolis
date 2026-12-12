package micropolisj.playtest;

import java.util.function.LongSupplier;
import org.jspecify.annotations.Nullable;

/** A game played by commands. */
final class PlaytestSession implements Game<StatusReport> {

  private final PlayedCity played = new PlayedCity();
  private final Findings collected;
  private final Inspector inspector;
  private final SessionCommands session;
  private final Playing playing;

  PlaytestSession(int maxSteps) {
    this(maxSteps, new Findings(), System::nanoTime);
  }

  PlaytestSession(int maxSteps, Findings findings, LongSupplier nanos) {
    this.collected = findings;
    this.inspector = new Inspector(findings, nanos);
    session = new SessionCommands(played, maxSteps, inspector);
    playing =
        new Playing(
            session,
            new PlayCommands(played),
            new OptionCommands(played),
            new ViewCommands(played));
  }

  @Override
  public Record execute(Command<?> command) throws CommandException {
    Record result = command.execute(playing);
    played.inspect(inspector);
    return result;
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
  public Findings findings() {
    return collected;
  }

  @Override
  public int week() {
    return played.week();
  }

  @Override
  public @Nullable StatusReport summary() {
    return played.summary();
  }
}
