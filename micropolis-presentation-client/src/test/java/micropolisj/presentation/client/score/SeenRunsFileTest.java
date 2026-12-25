package micropolisj.presentation.client.score;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The runs seen in the file of the highscores. */
class SeenRunsFileTest {

  @TempDir private Path folder;

  private ScoreFile file() {
    return new ScoreFile(folder, Clock.systemUTC());
  }

  private LocalScores readWith(String seenRuns) throws IOException {
    LocalScores scores = new LocalScores();
    scores.add(ScoreSamples.entry(1, 500));
    file().write(scores);
    Path stored = folder.resolve("scores.json");
    String content = Files.readString(stored).strip();
    Files.writeString(
        stored, content.substring(0, content.lastIndexOf('}')) + ",\"seenRuns\":" + seenRuns + "}");
    return file().read();
  }

  @Test
  void keepsTheRunsBesideTheResults() throws IOException {
    LocalScores scores = new LocalScores();
    scores.getSeenRuns().keep(7, 8);

    file().write(scores);

    assertThat(file().read().getSeenRuns().isBehind(7, 7)).isTrue();
  }

  @Test
  void keepsTheRunsInACopy() {
    LocalScores scores = new LocalScores();
    scores.getSeenRuns().keep(7, 8);

    assertThat(scores.copy().getSeenRuns().isBehind(7, 7)).isTrue();
  }

  @Test
  void doesNotSetAsideAFileWithDamagedRuns() throws IOException {
    readWith("[{\"runId\":\"seven\"}]");

    assertThat(folder.resolve("scores.json")).exists();
  }

  @Test
  void refusesARunWithMoreYearsThanOneCanHave() throws IOException {
    LocalScores read = readWith("[{\"runId\":7,\"years\":101}]");

    assertThat(read.getSeenRuns().isBehind(7, 7)).isFalse();
  }
}
