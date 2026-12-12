package micropolisj.playtest;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Asks about one tile. */
record QueryCommand(@JsonProperty(required = true) int x, @JsonProperty(required = true) int y)
    implements Command<TileReport> {

  @Override
  public TileReport execute(Playing playing) throws CommandException {
    return playing.view().query(x, y);
  }
}
