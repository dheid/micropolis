package micropolisj.presentation.client.score.keeping;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.replay.SimulationVersion;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;

/** Results and records for the tests of the kept records. */
final class RecordSamples {

  static final ScoreBoard TEN_YEARS = board(/* aided= */ false);

  private RecordSamples() {}

  static ScoreBoard board(boolean aided) {
    return new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, aided);
  }

  static ScoreEntry entry(long runId, int value, ScoreBoard board) {
    return new ScoreEntry(runId, board, value, LocalDate.of(2026, 12, 25), "Town", List.of());
  }

  static ScoreEntry entry(long runId) {
    return entry(runId, 100, TEN_YEARS);
  }

  static RunRecord record() {
    return new RunRecord(
        RunStart.NEW_MAP,
        /* scenario= */ null,
        /* seed= */ 5,
        /* id= */ 7,
        /* level= */ 1,
        GameMode.MODERN,
        Set.copyOf(GameMode.MODERN.startingRules()),
        List.of(),
        100);
  }

  /** The record as the server takes it. */
  static byte[] sent() throws IOException {
    return MoveCodec.encode(new SavedRun(SimulationVersion.CURRENT, record()));
  }

  static Optional<RunRecord> open() {
    return Optional.of(record());
  }
}
