package micropolisj.presentation.client.score.listing;

import java.util.Comparator;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;

/** The choices that lead to a board, in the order in which they narrow each other. */
public enum ScoreFilter {
  CATEGORY,
  MODE,
  DIFFICULTY,
  AIDS;

  /** Sorts boards by what this choice picks; equal ones share an option. */
  Comparator<ScoreBoard> order() {
    return switch (this) {
      case CATEGORY ->
          Comparator.comparing(ScoreBoard::category).thenComparing(ScoreFilter::compareSubjects);
      case MODE -> Comparator.comparing(ScoreBoard::mode);
      case DIFFICULTY -> Comparator.comparingInt(ScoreBoard::level);
      case AIDS -> Comparator.comparing(ScoreBoard::aided);
    };
  }

  /** The weeks are the newest first, any other subjects in the order of their names. */
  private static int compareSubjects(ScoreBoard first, ScoreBoard second) {
    return first.category() == ScoreCategory.WEEKLY
        ? second.subject().compareTo(first.subject())
        : first.subject().compareTo(second.subject());
  }

  /** Whether both boards are of the same option of this choice. */
  boolean isSame(ScoreBoard first, ScoreBoard second) {
    return order().compare(first, second) == 0;
  }
}
