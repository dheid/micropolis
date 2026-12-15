package micropolisj.presentation.playtest.command;

import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Asks for the changes or the full status. */
public record StatusCommand(@Nullable Boolean full) implements Command<Record> {

  @Override
  public Record execute(Playing playing) throws CommandException {
    return playing.view().status(Boolean.TRUE.equals(full));
  }
}
