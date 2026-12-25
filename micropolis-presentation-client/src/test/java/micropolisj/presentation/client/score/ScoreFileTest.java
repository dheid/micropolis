package micropolisj.presentation.client.score;

import static micropolisj.presentation.client.score.ScoreSamples.RACE;
import static micropolisj.presentation.client.score.ScoreSamples.TEN_YEARS;
import static micropolisj.presentation.client.score.ScoreSamples.board;
import static micropolisj.presentation.client.score.ScoreSamples.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIOException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScoreFileTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-25T10:00:00Z"), ZoneOffset.UTC);

  @TempDir private Path folder;

  @Test
  void readsBackWhatItWrote() throws IOException {
    ScoreBoard weekly = board(ScoreCategory.WEEKLY, "2026-W52");
    LocalScores scores = new LocalScores();
    scores.add(entry(1, 100, TEN_YEARS));
    scores.add(entry(2, 500, RACE));
    scores.add(entry(3, 300, weekly));
    file().write(scores);

    LocalScores read = file().read();

    assertThat(read.boards().stream().flatMap(board -> read.entries(board).stream()))
        .containsExactly(entry(1, 100, TEN_YEARS), entry(2, 500, RACE), entry(3, 300, weekly));
  }

  @Test
  void writesNamesAndDatesInsteadOfCodes() throws IOException {
    LocalScores scores = new LocalScores();
    scores.add(entry(1, 100));

    file().write(scores);

    assertThat(Files.readString(folder.resolve("scores.json")))
        .isEqualTo(
            """
            {"version":1,"entries":[{"runId":1,"board":{"category":"AFTER_10_YEARS",\
            "subject":"","mode":"MODERN","level":"MEDIUM","aided":false},"value":100,\
            "day":"2026-12-25","cityName":"Springfield","course":[100,100]}]}\
            """);
  }

  @Test
  void createsTheFolderOfTheGame() throws IOException {
    Path missing = folder.resolve("game");

    new ScoreFile(missing, CLOCK).write(new LocalScores());

    assertThat(missing.resolve("scores.json")).exists();
  }

  @Test
  void leavesTheFileRatherThanWritingOneItWouldNotReadAgain() throws IOException {
    LocalScores scores = new LocalScores();
    IntStream.range(0, 8000).forEach(week -> scores.add(entryOfAWeek(week)));

    assertThatIOException().isThrownBy(() -> file().write(scores));
  }

  private static ScoreEntry entryOfAWeek(int week) {
    ScoreBoard board = board(ScoreCategory.WEEKLY, "week " + week);
    return new ScoreEntry(
        week, board, 1, ScoreSamples.DAY, "Springfield", Collections.nCopies(100, 1_000_000));
  }

  private ScoreFile file() {
    return new ScoreFile(folder, CLOCK);
  }
}
