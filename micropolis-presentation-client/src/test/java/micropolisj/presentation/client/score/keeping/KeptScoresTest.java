package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.ScoreFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** When the list is read and written. */
class KeptScoresTest {

  private static final ScoreBoard BOARD =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);

  @TempDir private Path folder;

  private final Queue<Runnable> writer = new ArrayDeque<>();

  private static ScoreEntry entry(long runId) {
    return new ScoreEntry(runId, BOARD, 100, LocalDate.of(2026, 12, 25), "Springfield", List.of());
  }

  private ScoreFile file() {
    return new ScoreFile(folder, Clock.systemUTC());
  }

  private void write(ScoreEntry entry) throws IOException {
    LocalScores scores = new LocalScores();
    scores.add(entry);
    file().write(scores);
  }

  private void runWrites() {
    while (!writer.isEmpty()) {
      writer.remove().run();
    }
  }

  @Test
  void readsTheFileOnTheWriterAndNotAtOnce() throws IOException {
    new KeptScores(folder, Clock.systemUTC(), writer::add);
    Files.writeString(folder.resolve("scores.json"), "broken");

    runWrites();

    assertThat(folder.resolve("scores.json")).doesNotExist();
  }

  @Test
  void keepsWhatTheFileHeld() throws IOException {
    write(entry(1));

    KeptScores scores = new KeptScores(folder, Clock.systemUTC(), Runnable::run);

    assertThat(scores.list().entries(BOARD)).containsExactly(entry(1));
  }

  @Test
  void writesTheListAsItWasWhenItWasSaved() {
    KeptScores scores = new KeptScores(folder, Clock.systemUTC(), writer::add);
    runWrites();
    scores.list().add(entry(1));
    scores.save();
    scores.list().add(entry(2));

    runWrites();

    assertThat(file().read().entries(BOARD)).containsExactly(entry(1));
  }

  @Test
  void goesOnWhenTheFileCannotBeWritten() throws IOException {
    Path blocked = Files.writeString(folder.resolve("blocked"), "a file, no folder");
    KeptScores scores = new KeptScores(blocked, Clock.systemUTC(), Runnable::run);

    assertThatCode(scores::save).doesNotThrowAnyException();
  }

  @Test
  void handsOverTheListOnceItIsReadWithoutWaiting() throws IOException {
    write(entry(1));
    KeptScores scores = new KeptScores(folder, Clock.systemUTC(), writer::add);
    List<ScoreEntry> shown = new ArrayList<>();
    scores.whenRead(list -> shown.addAll(list.entries(BOARD)), Runnable::run);

    runWrites();

    assertThat(shown).containsExactly(entry(1));
  }

  @Test
  void waitsForWhatIsStillToBeWritten() {
    KeptScores scores =
        new KeptScores(
            folder,
            Clock.systemUTC(),
            CompletableFuture.delayedExecutor(100, TimeUnit.MILLISECONDS, Runnable::run));
    scores.list().add(entry(1));
    scores.save();

    scores.finish();

    assertThat(folder.resolve("scores.json")).exists();
  }
}
