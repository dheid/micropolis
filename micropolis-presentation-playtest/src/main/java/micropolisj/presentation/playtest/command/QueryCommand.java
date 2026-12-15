package micropolisj.presentation.playtest.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.playtest.answer.TileReport;
import micropolisj.presentation.playtest.protocol.CommandException;

/** Asks about one tile. */
public record QueryCommand(
    @JsonProperty(required = true) int x, @JsonProperty(required = true) int y)
    implements Command<TileReport> {

  @Override
  public TileReport execute(Playing playing) throws CommandException {
    return playing.view().query(x, y);
  }
}
