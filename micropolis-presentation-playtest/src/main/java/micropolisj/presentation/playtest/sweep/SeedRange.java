package micropolisj.presentation.playtest.sweep;

import com.google.common.primitives.Longs;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import micropolisj.presentation.playtest.protocol.CommandException;

/** The seeds of a sweep, both ends included. */
public record SeedRange(long from, long to) {

  /** A sweep that runs for hours is a mistake in the command line, not a wish. */
  private static final int MAX_SEEDS = 1000;

  private static final Pattern RANGE = Pattern.compile("(\\d+)-(\\d+)");

  /** Reads {@code from-to}, as the command line gives it. */
  public static SeedRange parse(String text) throws CommandException {
    Matcher range = RANGE.matcher(text);
    if (!range.matches()) {
      throw notARange(text);
    }
    long from = number(range.group(1), text);
    long to = number(range.group(2), text);
    if (to < from) {
      throw new CommandException("--seeds " + text + " ends before it starts");
    }
    // not to - from + 1, which overflows for the largest range
    if (to - from >= MAX_SEEDS) {
      throw new CommandException("--seeds takes at most 1000 seeds, not " + text);
    }
    return new SeedRange(from, to);
  }

  private static long number(String digits, String text) throws CommandException {
    Long number = Longs.tryParse(digits);
    if (number == null) {
      throw notARange(text);
    }
    return number;
  }

  private static CommandException notARange(String text) {
    return new CommandException("--seeds takes FROM-TO, two numbers from 0, not \"" + text + "\"");
  }
}
