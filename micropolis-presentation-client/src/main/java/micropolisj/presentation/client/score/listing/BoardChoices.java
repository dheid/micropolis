package micropolisj.presentation.client.score.listing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.ScoreBoard;

/**
 * The options of each choice among the boards that have results, so that every option leads to a
 * board: a choice only offers what goes with the choices above it.
 */
final class BoardChoices {

  private BoardChoices() {}

  /** One board for each option of the choice, in the order of the options. */
  static List<ScoreBoard> options(List<ScoreBoard> boards, ScoreBoard chosen, ScoreFilter filter) {
    NavigableSet<ScoreBoard> options = new TreeSet<>(filter.order());
    boards.stream().filter(board -> isUnder(board, chosen, filter)).forEach(options::add);
    return new ArrayList<>(options);
  }

  /**
   * The board of the option: among those that have it, the one that keeps most of the choices
   * below, the upper ones first.
   */
  static ScoreBoard choose(
      List<ScoreBoard> boards, ScoreBoard chosen, ScoreFilter filter, int option) {
    ScoreBoard wanted = options(boards, chosen, filter).get(option);
    Stream<Comparator<ScoreBoard>> below =
        Arrays.stream(ScoreFilter.values())
            .filter(other -> other.compareTo(filter) > 0)
            .map(other -> Comparator.comparing(board -> !other.isSame(board, chosen)));
    Comparator<ScoreBoard> likeness =
        Stream.concat(below, Arrays.stream(ScoreFilter.values()).map(ScoreFilter::order))
            .reduce(Comparator::thenComparing)
            .orElseThrow();
    return boards.stream()
        .filter(board -> isUnder(board, chosen, filter) && filter.isSame(board, wanted))
        .min(likeness)
        .orElseThrow();
  }

  /** Whether the board agrees with the chosen one in all choices above the given one. */
  private static boolean isUnder(ScoreBoard board, ScoreBoard chosen, ScoreFilter filter) {
    for (ScoreFilter above : ScoreFilter.values()) {
      if (above.compareTo(filter) < 0 && !above.isSame(board, chosen)) {
        return false;
      }
    }
    return true;
  }
}
