package micropolisj.presentation.client.score.listing;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import org.jspecify.annotations.Nullable;

/** Results with a story, for the tests of this package. */
final class Facts {

  private Facts() {}

  /** Everything is known. */
  static RunFacts full(int disasters, Set<RunAid> aids) {
    return new RunFacts(
        12_000, 640, 55, 3000, 0, 7, disasters, /* disastersOn= */ true, "TRAFFIC", aids, "3.11.0");
  }

  static ScoreEntry result(
      ScoreBoard board, long runId, int value, List<Integer> course, @Nullable RunFacts facts) {
    return new ScoreEntry(
        runId,
        board,
        value,
        LocalDate.of(2026, 12, 25),
        "City " + runId,
        course,
        /* origin= */ null,
        facts);
  }
}
