package micropolisj.playtest;

import java.util.List;
import java.util.Locale;

/** The words of one command, read with validation. */
final class Arguments {
  private static final String SPACES = "\\s+";

  private final String command;
  private final List<String> words;

  Arguments(String command) {
    this.command = command.strip();
    this.words = List.of(this.command.split(SPACES));
  }

  String name() {
    return words.get(0);
  }

  boolean has(int index) {
    return index < words.size();
  }

  String word(int index) throws CommandException {
    if (!has(index)) {
      throw new CommandException("missing argument in: " + command);
    }
    return words.get(index);
  }

  int number(int index, int min, int max) throws CommandException {
    String word = word(index);
    try {
      int number = Integer.parseInt(word);
      if (number >= min && number <= max) {
        return number;
      }
    } catch (NumberFormatException e) {
      throw new CommandException("not a number: " + word, e);
    }
    throw new CommandException(word + " is not within " + min + ".." + max);
  }

  long seed(int index) throws CommandException {
    String word = word(index);
    try {
      return Long.parseLong(word);
    } catch (NumberFormatException e) {
      throw new CommandException("not a seed: " + word, e);
    }
  }

  boolean onOff(int index) throws CommandException {
    return switch (word(index)) {
      case "on" -> true;
      case "off" -> false;
      default -> throw new CommandException("expected on or off in: " + command);
    };
  }

  <E extends Enum<E>> E choice(int index, Class<E> type) throws CommandException {
    String word = word(index);
    try {
      return Enum.valueOf(type, word.toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new CommandException("unknown " + word + " in: " + command, e);
    }
  }

  /** Everything from the given argument on, for file names with spaces. */
  String rest(int index) throws CommandException {
    word(index);
    return command.split(SPACES, index + 1)[index];
  }
}
