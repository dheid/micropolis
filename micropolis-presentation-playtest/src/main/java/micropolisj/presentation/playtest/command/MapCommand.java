package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonIgnore;
import micropolisj.presentation.playtest.answer.MapSection;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** Asks for the whole map or a section. */
public record MapCommand(
    @Nullable Integer x, @Nullable Integer y, @Nullable Integer width, @Nullable Integer height)
    implements Command<MapSection> {

  /** Without any of the four members the whole map is meant. */
  @JsonIgnore // a question about the members, not one of them
  public boolean isWholeMap() {
    return x == null && y == null && width == null && height == null;
  }

  @Override
  public MapSection execute(Playing playing) throws CommandException {
    return playing.view().map(this);
  }
}
