package micropolisj.presentation.client.score.online;

import static com.google.common.base.Preconditions.checkArgument;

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

  /** Refuses numbers that no name has; a game with fewer words shows a neutral name for them. */
  public ListedName {
    checkArgument(isWord(adjective) && isWord(noun), "no such word");
    checkArgument(number >= FIRST_NUMBER && number <= LAST_NUMBER, "no such number: %s", number);
  }

  private static boolean isWord(int word) {
    return word >= 0 && word < WORDS;
  }
}
