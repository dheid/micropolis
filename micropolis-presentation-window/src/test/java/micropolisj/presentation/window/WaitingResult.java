package micropolisj.presentation.window;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.keeping.KeptScores;

/** A result that was sent and waits to be checked. */
final class WaitingResult {
  private WaitingResult() {}

  static void keepIn(KeptScores scores) {
    ScoreBoard board =
        new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);
    ScoreEntry entry =
        new ScoreEntry(
            1,
            board,
            1554,
            LocalDate.of(2026, 12, 25),
            "Springfield",
            List.of(1554),
            /* origin= */ null,
            new RunFacts(
                2000, 500, 60, 100, 0, 7, 1, /* disastersOn= */ true, null, Set.of(), "3.1.0"));
    scores.add(entry);
    scores
        .list()
        .getSubmissions()
        .keep(
            new Submission(
                1,
                board,
                1554,
                "11111111-2222-3333-4444-555555555555",
                "a".repeat(64),
                SubmissionState.TAKEN,
                LocalDate.of(2026, 12, 25),
                /* reason= */ null));
  }
}
