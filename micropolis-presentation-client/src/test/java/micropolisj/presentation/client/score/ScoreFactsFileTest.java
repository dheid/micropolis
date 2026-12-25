package micropolisj.presentation.client.score;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.presentation.client.score.ScoreSamples.DAY;
import static micropolisj.presentation.client.score.ScoreSamples.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScoreFactsFileTest {

  private static final RunFacts FACTS =
      new RunFacts(
          12_000,
          640,
          55,
          300,
          5_000,
          7,
          2,
          /* disastersOn= */ true,
          "TRAFFIC",
          Set.of(RunAid.WENT_BACK),
          "3.11.0");

  @TempDir private Path folder;

  @Test
  void keepsTheFactsOfAResult() throws IOException {
    ScoreEntry entry = entry(FACTS);
    LocalScores scores = new LocalScores();
    scores.add(entry);
    file().write(scores);

    assertThat(file().read().entries(TEN_YEARS)).containsExactly(entry);
  }

  @Test
  void readsAResultWithoutFacts() throws IOException {
    write("");

    assertThat(file().read().entries(TEN_YEARS)).containsExactly(entry(/* facts= */ null));
  }

  @Test
  void readsFactsOfWhichEveryMemberIsMissing() throws IOException {
    write(",\"facts\":{}");

    assertThat(file().read().entries(TEN_YEARS))
        .containsExactly(
            entry(new RunFacts(null, null, null, null, null, null, null, null, null, null, null)));
  }

  @Test
  void leavesOutAnAidThatOnlyANewerGameKnows() throws IOException {
    write(",\"facts\":{\"aids\":[\"WENT_BACK\",\"TIME_TRAVEL\"]}");

    assertThat(file().read().entries(TEN_YEARS))
        .singleElement()
        .extracting(result -> checkNotNull(result.facts()).aids())
        .isEqualTo(Set.of(RunAid.WENT_BACK));
  }

  @Test
  void refusesANegativeCount() throws IOException {
    write(",\"facts\":{\"disasters\":-1}");

    assertThat(file().read().boards()).isEmpty();
  }

  private static ScoreEntry entry(@Nullable RunFacts facts) {
    return new ScoreEntry(
        1, TEN_YEARS, 100, DAY, "Springfield", List.of(100), /* origin= */ null, facts);
  }

  private void write(String facts) throws IOException {
    Files.writeString(
        folder.resolve("scores.json"),
        """
        {"version":1,"entries":[{"runId":1,"board":{"category":"AFTER_10_YEARS","subject":"",\
        "mode":"MODERN","level":"MEDIUM","aided":false},"value":100,"day":"2026-12-25",\
        "cityName":"Springfield","course":[100]%s}]}\
        """
            .formatted(facts));
  }

  private ScoreFile file() {
    return new ScoreFile(folder, Clock.systemUTC());
  }
}
