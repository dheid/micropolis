package micropolisj.presentation.client.score;

import java.time.LocalDate;
import java.util.List;
import micropolisj.gameplay.setting.GameMode;

/** Boards and results for the tests of this package. */
final class ScoreSamples {

  static final LocalDate DAY = LocalDate.of(2026, 12, 25);

  static final ScoreBoard TEN_YEARS = board(ScoreCategory.AFTER_10_YEARS, "");

  static final ScoreBoard RACE = board(ScoreCategory.RACE_TO_10_000, "");

  private ScoreSamples() {}

  static ScoreBoard board(ScoreCategory category, String subject) {
    return new ScoreBoard(category, subject, GameMode.MODERN, 1, /* aided= */ false);
  }

  static ScoreEntry entry(long runId, int value) {
    return entry(runId, value, TEN_YEARS);
  }

  static ScoreEntry entry(long runId, int value, ScoreBoard board) {
    return new ScoreEntry(runId, board, value, DAY, "Springfield", List.of(100, value));
  }
}
