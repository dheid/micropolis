package micropolisj.presentation.client.score.keeping;

import static micropolisj.presentation.client.score.keeping.RecordSamples.TEN_YEARS;
import static micropolisj.presentation.client.score.keeping.RecordSamples.entry;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.OptionalInt;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RecordAtMarkTest {

  @TempDir private Path folder;

  private KeptScores scores() {
    return new KeptScores(folder, Clock.systemUTC(), Runnable::run);
  }

  private static void enter(KeptScores scores, ScoreEntry entry) {
    scores.add(entry);
    new RecordAtMark(scores, RecordSamples::open)
        .accept(new EnteredResult(entry, 1, OptionalInt.empty(), /* ownBest= */ false));
  }

  private Path file(long run) {
    return folder.resolve("scores/" + run + "-after-10-years.moves");
  }

  @Test
  void keepsTheRecordOfAResult() {
    enter(scores(), entry(1));

    assertThat(file(1)).exists();
  }

  @Test
  void keepsNoneForAnAidedResult() {
    enter(scores(), entry(1, 100, RecordSamples.board(/* aided= */ true)));

    assertThat(folder.resolve("scores")).doesNotExist();
  }

  @Test
  void goesWithItsResult() {
    KeptScores scores = scores();
    enter(scores, entry(1));

    scores.remove(entry(1));

    assertThat(file(1)).doesNotExist();
  }

  @Test
  void goesWithAResultThatItsBoardDrops() {
    KeptScores scores = scores();
    enter(scores, entry(1, 1, TEN_YEARS));

    for (int run = 2; run <= 101; run++) {
      scores.add(entry(run));
    }

    assertThat(file(1)).doesNotExist();
  }

  @Test
  void goesWithAResultThatABetterOneOfItsRunReplaces() {
    KeptScores scores = scores();
    enter(scores, entry(1));

    scores.add(entry(1, 200, TEN_YEARS));

    assertThat(file(1)).doesNotExist();
  }

  @Test
  void saysThatTheListIsWritten() {
    assertThat(scores().saveAndTell().toCompletableFuture().join()).isTrue();
  }

  @Test
  void saysThatTheListCannotBeWritten() throws IOException {
    Path file = Files.writeString(folder.resolve("not-a-folder"), "");

    KeptScores scores = new KeptScores(file, Clock.systemUTC(), Runnable::run);

    assertThat(scores.saveAndTell().toCompletableFuture().join()).isFalse();
  }
}
