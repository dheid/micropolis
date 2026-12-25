package micropolisj.presentation.client.score.online;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The public name of a player as numbers, so that each game shows it in its own language.
 *
 * @param adjective the first word
 * @param noun the second word
 * @param number the number behind the words
 */
public record ListedName(int adjective, int noun, int number) {

  private static final int WORDS = 1000;

  private static final int FIRST_NUMBER = 1000;

  private static final int LAST_NUMBER = 9999;

  private static final Pattern WIRE_FORM = Pattern.compile("([0-9]{1,3})-([0-9]{1,3})-([0-9]{4})");

  /** Refuses numbers that no name has; a game with fewer words shows a neutral name for them. */
  public ListedName {
    checkArgument(isWord(adjective) && isWord(noun), "no such word");
    checkArgument(number >= FIRST_NUMBER && number <= LAST_NUMBER, "no such number: %s", number);
  }

  private static boolean isWord(int word) {
    return word >= 0 && word < WORDS;
  }

  /** The name as it is sent, {@code <adjective>-<noun>-<number>}. */
  public String wireForm() {
    return adjective + "-" + noun + "-" + number;
  }

  /** The name of its sent form, if the text is one. */
  public static Optional<ListedName> fromWireForm(String text) {
    Matcher parts = WIRE_FORM.matcher(text);
    if (!parts.matches()) {
      return Optional.empty();
    }
    int number = Integer.parseInt(parts.group(3));
    return number < FIRST_NUMBER
        ? Optional.empty()
        : Optional.of(
            new ListedName(
                Integer.parseInt(parts.group(1)), Integer.parseInt(parts.group(2)), number));
  }
}
