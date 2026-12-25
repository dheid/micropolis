package micropolisj.presentation.client.score;

import static micropolisj.presentation.client.score.ScoreSamples.DAY;
import static micropolisj.presentation.client.score.ScoreSamples.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import micropolisj.gameplay.run.RunStart;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScoreOriginFileTest {

  @TempDir private Path folder;

  @Test
  void keepsWhereTheRunBegan() throws IOException {
    ScoreEntry entry =
        new ScoreEntry(
            1,
            TEN_YEARS,
            100,
            DAY,
            "Springfield",
            List.of(100),
            new RunOrigin(RunStart.NEW_MAP, -7));
    LocalScores scores = new LocalScores();
    scores.add(entry);
    file().write(scores);

    assertThat(file().read().entries(TEN_YEARS)).containsExactly(entry);
  }

  @Test
  void readsAResultThatDoesNotSayWhereItBegan() throws IOException {
    write("");

    assertThat(file().read().entries(TEN_YEARS))
        .containsExactly(new ScoreEntry(1, TEN_YEARS, 100, DAY, "Springfield", List.of(100)));
  }

  @Test
  void refusesABeginningWithoutASeed() throws IOException {
    write(",\"origin\":{\"start\":\"NEW_MAP\"}");

    assertThat(file().read().boards()).isEmpty();
  }

  private void write(String origin) throws IOException {
    Files.writeString(
        folder.resolve("scores.json"),
        """
        {"version":1,"entries":[{"runId":1,"board":{"category":"AFTER_10_YEARS","subject":"",\
        "mode":"MODERN","level":"MEDIUM","aided":false},"value":100,"day":"2026-12-25",\
        "cityName":"Springfield","course":[100]%s}]}\
        """
            .formatted(origin));
  }

  private ScoreFile file() {
    return new ScoreFile(folder, Clock.systemUTC());
  }
}
