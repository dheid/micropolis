package micropolisj.playtest;

import micropolisj.engine.Micropolis;

/** Reads tile positions that lie on the map. */
final class Coordinates {
  private Coordinates() {}

  static int column(Micropolis city, Arguments arguments, int index) throws CommandException {
    return arguments.number(index, 0, city.getWidth() - 1);
  }

  static int row(Micropolis city, Arguments arguments, int index) throws CommandException {
    return arguments.number(index, 0, city.getHeight() - 1);
  }
}
