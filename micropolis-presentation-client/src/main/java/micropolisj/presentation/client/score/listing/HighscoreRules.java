package micropolisj.presentation.client.score.listing;

import java.util.Arrays;
import java.util.List;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunYear;
import micropolisj.presentation.client.score.ScoreCategory;

/**
 * The rules of the highscores in words, as the window and the manual state them. The numbers come
 * from their constants, and each category and each aid is named by the word that the lists use.
 */
public final class HighscoreRules {

  /** The population of the example of the formula. */
  private static final int EXAMPLE_RESIDENTS = 5_000;

  /** The city score of the example of the formula. */
  private static final int EXAMPLE_SCORE = 600;

  private HighscoreRules() {}

  /** The eight sentences of the rules, in the order in which the window shows them. */
  public static List<String> sentences() {
    return List.of(
        HighscoreLabels.text(
            "highscore.rules.formula",
            RunYear.MAX_RATING,
            EXAMPLE_RESIDENTS,
            EXAMPLE_SCORE,
            new RunYear(EXAMPLE_RESIDENTS, EXAMPLE_SCORE).points()),
        HighscoreLabels.text(
            "highscore.rules.categories",
            joined(
                Arrays.stream(ScoreCategory.values()).map(HighscoreRules::categoryName).toList())),
        HighscoreLabels.text("highscore.rules.counting", ScoreCategory.WEEKLY.getYears()),
        HighscoreLabels.text("highscore.rules.separate"),
        HighscoreLabels.text(
            "highscore.rules.aids",
            joined(Arrays.stream(RunAid.values()).map(HighscoreRules::aidName).toList())),
        HighscoreLabels.text("highscore.rules.changed"),
        HighscoreLabels.text("highscore.rules.none"),
        HighscoreLabels.text("highscore.rules.loading"));
  }

  /** The word of an aid, the same one that the results name. */
  public static String aidName(RunAid aid) {
    return HighscoreLabels.text("highscore.aid." + aid.name());
  }

  /** The name of a category as the lists title it, without the subject of a scenario or a week. */
  public static String categoryName(ScoreCategory category) {
    return switch (category) {
      case SCENARIO, WEEKLY -> HighscoreLabels.text("highscore.rules.category." + category.name());
      default -> HighscoreLabels.text("highscore.category." + category.name());
    };
  }

  private static String joined(List<String> words) {
    return String.join(HighscoreLabels.text("highscore.rules.separator"), words);
  }
}
