package micropolisj.playtest;

import org.jspecify.annotations.Nullable;

/** Asks for the whole map or a section. */
record MapCommand(
    @Nullable Integer x, @Nullable Integer y, @Nullable Integer width, @Nullable Integer height)
    implements Command<MapSection> {

  /** Without any of the four members the whole map is meant. */
  boolean isWholeMap() {
    return x == null && y == null && width == null && height == null;
  }

  @Override
  public MapSection execute(Playing playing) throws CommandException {
    return playing.view().map(this);
  }
}
