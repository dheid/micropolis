package micropolisj.presentation.playtest;

import micropolisj.presentation.playtest.protocol.CommandException;

/** Validates numbers of a command, which picocli only converts. */
final class Range {

  private Range() {}

  static int require(int value, int min, int max) throws CommandException {
    if (value < min || value > max) {
      throw new CommandException(value + " is not within " + min + ".." + max);
    }
    return value;
  }
}
