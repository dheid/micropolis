package micropolisj.presentation.client.score.listing;

import java.util.Comparator;
import micropolisj.presentation.client.score.ScoreBoard;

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
          Comparator.comparing(ScoreBoard::category).thenComparing(ScoreBoard::subject);
      case MODE -> Comparator.comparing(ScoreBoard::mode);
      case DIFFICULTY -> Comparator.comparingInt(ScoreBoard::level);
      case AIDS -> Comparator.comparing(ScoreBoard::aided);
    };
  }

  /** Whether both boards are of the same option of this choice. */
  boolean isSame(ScoreBoard first, ScoreBoard second) {
    return order().compare(first, second) == 0;
  }
}
