package micropolisj.presentation.client.score.sector;

import java.util.List;
import java.util.Optional;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.RunOrigin;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;

/**
 * The courses that a run may be compared with: the results of other runs with the same start, mode,
 * level and aids, on whichever board they are. A scenario is compared with its own results only, a
 * map of the week with those on the same map.
 */
final class RivalCourses {

  private RivalCourses() {}

  /**
   * The courses.
   *
   * @param scenario the key of the scenario being played, empty for an ordinary city
   */
  static List<List<Integer>> among(LocalScores scores, RunState run, Optional<String> scenario) {
    return scores.boards().stream()
        .filter(board -> isSameKind(board, run))
        .flatMap(board -> scores.entries(board).stream())
        .filter(entry -> entry.runId() != run.id() && isSameStart(entry, run, scenario))
        .map(ScoreEntry::course)
        .toList();
  }

  // the three things that never mix on one board
  private static boolean isSameKind(ScoreBoard board, RunState run) {
    return board.mode() == run.mode()
        && board.level() == run.level()
        && board.aided() == run.hasAids();
  }

  // a challenge is played on an ordinary map
  private static RunStart sameAs(RunStart start) {
    return start == RunStart.CHALLENGE ? RunStart.NEW_MAP : start;
  }

  private static boolean isSameStart(ScoreEntry entry, RunState run, Optional<String> scenario) {
    RunOrigin origin = entry.origin();
    if (origin == null || sameAs(origin.start()) != sameAs(run.start())) {
      return false;
    }
    if (run.start() == RunStart.SCENARIO) {
      return scenario.filter(entry.board().subject()::equals).isPresent();
    }
    return run.start() != RunStart.WEEKLY || origin.seed() == run.seed();
  }
}
