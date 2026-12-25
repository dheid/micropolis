package micropolisj.presentation.client.score.weekly;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.standing.StandingTexts;

/** The texts about the map of a week, in one language. */
@RequiredArgsConstructor
public final class WeeklyTexts {

  private static final Pattern WEEK_NAME = Pattern.compile("(\\d{4})-W(\\d{2})");

  /** Some languages give the word of a difficulty the letter of its menu key, such as (M). */
  private static final Pattern MENU_KEY = Pattern.compile("\\s*\\([A-Z]\\)$");

  private final ResourceBundle texts;
  private final Locale locale;

  /**
   * The name of the ISO week, such as "Week 3 of 2027" for {@code 2027-W03}; a name that is none is
   * kept.
   */
  public String week(String week) {
    Matcher parts = WEEK_NAME.matcher(week);
    return parts.matches()
        ? format("highscore.week", Integer.valueOf(parts.group(2)), Integer.valueOf(parts.group(1)))
        : week;
  }

  /** What is the same for everybody who plays the map of the week. */
  public String sentence(String week, int level) {
    String difficulty =
        MENU_KEY.matcher(texts.getString("menu.difficulty." + level)).replaceFirst("");
    return format("welcome.weekly_sentence", week(week), difficulty.toLowerCase(locale));
  }

  /** The best points of the player on the map of the week. */
  public String best(int points) {
    return format("welcome.weekly_best", StandingTexts.value(points, ScoreCategory.WEEKLY));
  }

  private String format(String key, Object... arguments) {
    return new MessageFormat(texts.getString(key), locale).format(arguments);
  }
}
