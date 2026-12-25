package micropolisj.presentation.client.score.sector;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.RunOrigin;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;

/** Runs and results with known points. */
final class RivalFixtures {

  static final long RUN_ID = 5;
  static final long SEED = 99;

  private RivalFixtures() {}

  /** A run of level 1 in the modern mode whose years have these points. */
  static RunState run(RunStart start, List<Integer> points, Set<RunAid> aids) {
    return new RunState(
        RUN_ID,
        start,
        SEED,
        0,
        1,
        GameMode.MODERN,
        Set.of(),
        points.stream().map(value -> new RunYear(value, 1000)).toList(),
        aids,
        0);
  }

  /** A result on the ten-year board of an ordinary map, reached by another run. */
  static ScoreEntry rival(long runId, Integer... course) {
    return entry(runId, board(ScoreCategory.AFTER_10_YEARS, ""), RunStart.NEW_MAP, SEED, course);
  }

  static ScoreBoard board(ScoreCategory category, String subject) {
    return new ScoreBoard(category, subject, GameMode.MODERN, 1, /* aided= */ false);
  }

  static ScoreEntry entry(
      long runId, ScoreBoard board, RunStart start, long seed, Integer... course) {
    return new ScoreEntry(
        runId,
        board,
        1,
        LocalDate.of(2026, 12, 25),
        "Springfield",
        List.of(course),
        new RunOrigin(start, seed));
  }
}
