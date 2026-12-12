package micropolisj.playtest;

import java.util.ArrayList;
import java.util.List;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/** Echoes commands, or fails the way a test asks for. */
final class FakeGame implements Game {
  private static final String REJECTED = "bad";
  private final List<String> received = new ArrayList<>();
  @Setter private @Nullable RuntimeException failure;
  @Setter private boolean stepLimitReached;

  List<String> receivedCommands() {
    return List.copyOf(received);
  }

  @Override
  public String execute(String command) throws CommandException {
    received.add(command);
    if (failure != null) {
      throw failure;
    }
    if (REJECTED.equals(command)) {
      throw new CommandException("no such command");
    }
    return "ok " + command;
  }

  @Override
  public boolean isStepLimitReached() {
    return stepLimitReached;
  }

  @Override
  public String summary() {
    return "summary";
  }
}
