package micropolisj.presentation.client.score.listing;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;

/**
 * The board the window opens on: the one asked for, else one with a result of the city being
 * played, else one that this city could reach, else any. Among several the latest result decides.
 */
final class OpeningBoard {

  private OpeningBoard() {}

  static Optional<ScoreBoard> pick(
      LocalScores scores, RunningCity city, Optional<ScoreBoard> asked) {
    List<ScoreBoard> boards = scores.boards();
    return asked
        .filter(boards::contains)
        .or(() -> latest(scores, board -> hasResultOf(scores, board, city)))
        .or(() -> latest(scores, board -> isLike(board, city)))
        .or(() -> latest(scores, board -> true));
  }

  private static Optional<ScoreBoard> latest(LocalScores scores, Predicate<ScoreBoard> fits) {
    Comparator<ScoreEntry> byDay = Comparator.comparing(ScoreEntry::day);
    return scores.boards().stream()
        .filter(fits)
        .flatMap(board -> scores.entries(board).stream())
        .max(byDay.thenComparing(entry -> entry.board().category()))
        .map(ScoreEntry::board);
  }

  private static boolean hasResultOf(LocalScores scores, ScoreBoard board, RunningCity city) {
    return city.run()
        .map(run -> scores.entries(board).stream().anyMatch(entry -> entry.runId() == run.id()))
        .orElse(false);
  }

  private static boolean isLike(ScoreBoard board, RunningCity city) {
    String scenario = city.scenario().map(Scenario::getKey).orElse("");
    boolean sameSubject =
        board.category() == ScoreCategory.SCENARIO
            ? board.subject().equals(scenario)
            : scenario.isEmpty() && board.subject().isEmpty();
    return sameSubject && city.run().map(run -> isPlayedLike(board, run)).orElse(false);
  }

  private static boolean isPlayedLike(ScoreBoard board, RunState run) {
    return board.mode() == run.mode()
        && board.level() == run.level()
        && board.aided() == run.hasAids();
  }
}
