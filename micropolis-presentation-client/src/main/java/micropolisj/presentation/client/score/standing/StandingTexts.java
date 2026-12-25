package micropolisj.presentation.client.score.standing;

import static micropolisj.presentation.client.text.GameFormats.WEEKS_PER_YEAR;

import java.text.MessageFormat;
import java.util.Optional;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** The sentences that tell a player what a result means. */
public final class StandingTexts {

  /** With fewer results a share says nothing. */
  private static final int SHARE_FROM = 5;

  private static final double PERCENT = 100;

  private StandingTexts() {}

  /** A result or a distance: points, or for a race the time in years and weeks. */
  public static String value(int value, ScoreCategory category) {
    return switch (category) {
      case RACE_TO_10_000, RACE_TO_50_000, RACE_TO_100_000 -> time(value);
      case AFTER_10_YEARS, AFTER_25_YEARS, AFTER_50_YEARS, SCENARIO, WEEKLY ->
          text("highscore.points", value);
    };
  }

  public static String place(Standing standing) {
    return text("highscore.place", standing.rank(), standing.count());
  }

  /** What is missing to the next better place, and nothing for the first. */
  public static Optional<String> next(Standing standing, ScoreCategory category) {
    if (standing.nextRank() == 0) {
      return Optional.empty();
    }
    String missing = value(standing.toNext(), category);
    return Optional.of(text("highscore.next", missing, standing.nextRank()));
  }

  public static Optional<String> best(Standing standing) {
    return standing.best() ? Optional.of(text("highscore.best")) : Optional.empty();
  }

  public static Optional<String> share(Standing standing) {
    if (standing.count() < SHARE_FROM) {
      return Optional.empty();
    }
    String share = LocalizedNumbers.percent(standing.share() / PERCENT);
    return Optional.of(text("highscore.share", share));
  }

  private static String time(int weeks) {
    int years = weeks / WEEKS_PER_YEAR;
    int rest = weeks % WEEKS_PER_YEAR;
    if (years == 0) {
      return text("highscore.weeks", rest);
    }
    if (rest == 0) {
      return text("highscore.years", years);
    }
    return text(
        "highscore.years_and_weeks", text("highscore.years", years), text("highscore.weeks", rest));
  }

  private static String text(String key, Object... arguments) {
    return MessageFormat.format(GuiStrings.STRINGS.getString(key), arguments);
  }
}
