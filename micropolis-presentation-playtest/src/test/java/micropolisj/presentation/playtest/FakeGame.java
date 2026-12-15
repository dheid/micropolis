package micropolisj.presentation.playtest;

import java.util.ArrayList;
import java.util.List;
import lombok.Setter;
import micropolisj.presentation.playtest.check.Findings;
import micropolisj.presentation.playtest.check.Observation;
import micropolisj.presentation.playtest.command.Command;
import micropolisj.presentation.playtest.command.QueryCommand;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Echoes commands, rejects queries, or fails the way a test asks for. */
final class FakeGame implements Game<Echo> {
  private final List<Command<?>> received = new ArrayList<>();
  @Setter private @Nullable RuntimeException failure;
  @Setter private boolean stepLimitReached;
  @Setter private @Nullable Observation observation;
  private final Findings collected = new Findings();

  List<Command<?>> receivedCommands() {
    return List.copyOf(received);
  }

  @Override
  public Echo execute(Command<?> command) throws CommandException {
    received.add(command);
    if (observation != null) {
      collected.report(observation, week());
    }
    if (failure != null) {
      throw failure;
    }
    if (command instanceof QueryCommand) {
      throw new CommandException("no such command");
    }
    return new Echo(command.getClass().getSimpleName());
  }

  @Override
  public boolean isStepLimitReached() {
    return stepLimitReached;
  }

  @Override
  public int stepsTaken() {
    return 0;
  }

  @Override
  public Findings findings() {
    return collected;
  }

  @Override
  public int week() {
    return 3;
  }

  @Override
  public Echo summary() {
    return new Echo("summary");
  }
}
