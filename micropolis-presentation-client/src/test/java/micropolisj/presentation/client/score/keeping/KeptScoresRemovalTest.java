package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.ScoreFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Removing a result from the kept list. */
class KeptScoresRemovalTest {

  private static final ScoreBoard BOARD =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);

  @TempDir private Path folder;

  private static ScoreEntry entry(long runId) {
    return new ScoreEntry(runId, BOARD, 100, LocalDate.of(2026, 12, 25), "Springfield", List.of());
  }

  @Test
  void forgetsARemovedResultForTheNextStartToo() {
    KeptScores scores = new KeptScores(folder, Clock.systemUTC(), Runnable::run);
    scores.list().add(entry(1));
    scores.list().add(entry(2));
    scores.save();

    scores.remove(entry(1));

    assertThat(new ScoreFile(folder, Clock.systemUTC()).read().entries(BOARD))
        .containsExactly(entry(2));
  }
}
