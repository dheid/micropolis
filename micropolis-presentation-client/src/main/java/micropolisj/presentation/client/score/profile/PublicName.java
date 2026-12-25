package micropolisj.presentation.client.score.profile;

import com.google.common.base.Splitter;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.random.RandomGenerator;
import micropolisj.presentation.client.score.online.ListedName;
import org.jspecify.annotations.Nullable;

/**
 * The public name of a player: two words from the {@code ScoreNames} bundle and a number. A name is
 * kept and sent as numbers, so that each player reads it in their own language.
 */
public final class PublicName {
  private static final String BUNDLE = "strings.ScoreNames";
  private static final Splitter LIST = Splitter.on(',').trimResults();

  /** Every language has this many adjectives and nouns. */
  private static final int WORDS = 64;

  private static final int FIRST_NUMBER = 1000;
  private static final int NUMBERS = 9000;

  private PublicName() {}

  /** The name in the language of the locale, a neutral one for no name or words it has not. */
  public static String text(@Nullable ListedName name, Locale locale) {
    ResourceBundle words = ResourceBundle.getBundle(BUNDLE, locale);
    if (name == null || !hasWords(name)) {
      return words.getString("neutral");
    }
    NumberFormat digits = NumberFormat.getIntegerInstance(locale);
    digits.setGroupingUsed(false);
    return MessageFormat.format(
        words.getString("pattern"),
        word(words, "adjectives", name.adjective()),
        word(words, "nouns", name.noun()),
        digits.format(name.number()));
  }

  /** A new name by lot. */
  public static ListedName roll(RandomGenerator random) {
    return new ListedName(
        random.nextInt(WORDS), random.nextInt(WORDS), FIRST_NUMBER + random.nextInt(NUMBERS));
  }

  static boolean hasWords(ListedName name) {
    return name.adjective() < WORDS && name.noun() < WORDS;
  }

  private static String word(ResourceBundle words, String kind, int position) {
    List<String> list = LIST.splitToList(words.getString(kind));
    return list.get(position);
  }
}
