package micropolisj.presentation.client.score.announcing;

import java.util.Optional;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.keeping.EnteredResult;

/** What the player can reach after a result, if there is anything. */
final class NextMark {

  private NextMark() {}

  /** The sentence about the result, followed by the next mark where there is one. */
  static String after(EnteredResult result, String sentence, String gap) {
    return markOf(result.entry().board().category())
        .map(next -> sentence + gap + next)
        .orElse(sentence);
  }

  private static Optional<String> markOf(ScoreCategory category) {
    return switch (category) {
      case AFTER_10_YEARS -> years(25);
      case AFTER_25_YEARS -> years(50);
      case RACE_TO_10_000 -> population(50_000);
      case RACE_TO_50_000 -> population(100_000);
      case AFTER_50_YEARS, RACE_TO_100_000, SCENARIO, WEEKLY -> Optional.empty();
    };
  }

  private static Optional<String> years(int years) {
    return Optional.of(BoardTexts.text("highscore.news.next_years", years));
  }

  private static Optional<String> population(int residents) {
    return Optional.of(BoardTexts.text("highscore.news.next_population", residents));
  }
}
