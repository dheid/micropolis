package micropolisj.presentation.client.score;

import static micropolisj.presentation.client.score.ScoreSamples.TEN_YEARS;
import static micropolisj.presentation.client.score.ScoreSamples.entry;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SubmissionsFileTest {

  private static final String ID = "11111111-2222-3333-4444-555555555555";

  private static final String SECRET = "a".repeat(64);

  private static final Submission SUBMISSION =
      new Submission(1, TEN_YEARS, 100, ID, SECRET, SubmissionState.UNCONFIRMED);

  private static final String CONTENT =
      """
      {"version":1,"entries":[{"runId":1,"board":{"category":"AFTER_10_YEARS","subject":"",\
      "mode":"MODERN","level":"MEDIUM","aided":false},"value":100,"day":"2026-12-25",\
      "cityName":"Springfield","course":[100,100]}]%s}\
      """;

  private static final String KEPT =
      """
      {"runId":1,"board":{"category":"AFTER_10_YEARS","subject":"","mode":"MODERN",\
      "level":"MEDIUM","aided":false},"value":100,"id":"%s","deletionKey":"%s",\
      "state":"%s"}\
      """;

  @TempDir private Path folder;

  private ScoreFile file() {
    return new ScoreFile(folder, Clock.systemUTC());
  }

  private LocalScores readBack(String submissions) throws IOException {
    Files.writeString(
        folder.resolve("scores.json"), CONTENT.formatted(",\"submissions\":" + submissions));
    return file().read();
  }

  @Test
  void keepsAPublicationAfterItsResultIsRemoved() throws IOException {
    LocalScores scores = new LocalScores();
    scores.add(entry(1, 100));
    scores.getSubmissions().keep(SUBMISSION);
    scores.remove(entry(1, 100));
    file().write(scores);

    assertThat(file().read().getSubmissions().all()).containsExactly(SUBMISSION);
  }

  @Test
  void isWrittenWithItsKeyAndState() throws IOException {
    LocalScores scores = new LocalScores();
    scores.add(entry(1, 100));
    scores.getSubmissions().keep(SUBMISSION.withState(SubmissionState.TAKEN));
    file().write(scores);

    assertThat(Files.readString(folder.resolve("scores.json")))
        .isEqualTo(
            CONTENT.formatted(",\"submissions\":[" + KEPT.formatted(ID, SECRET, "TAKEN") + "]"));
  }

  @Test
  void keepsTheDayOfSendingAndTheReason() throws IOException {
    Submission refused =
        SUBMISSION
            .withState(SubmissionState.REFUSED)
            .withSent(LocalDate.of(2026, 12, 25))
            .withReason("VALUE_DIFFERS");
    LocalScores scores = new LocalScores();
    scores.getSubmissions().keep(refused);
    file().write(scores);

    assertThat(file().read().getSubmissions().all()).containsExactly(refused);
  }

  @Test
  void takesAStateOfANewerGameForUnconfirmedSoThatTheKeyStays() throws IOException {
    assertThat(readBack("[" + KEPT.formatted(ID, SECRET, "WITHDRAWN") + "]").getSubmissions().all())
        .containsExactly(SUBMISSION);
  }

  @ParameterizedTest
  @ValueSource(strings = {"null", "7", "{\"runId\":1}", "{\"id\":\"../x\"}"})
  void losesOnlyADamagedPublicationItself(String damaged) throws IOException {
    String submissions = "[" + damaged + "," + KEPT.formatted(ID, SECRET, "UNCONFIRMED") + "]";

    assertThat(readBack(submissions).getSubmissions().all()).containsExactly(SUBMISSION);
  }

  @ParameterizedTest
  @ValueSource(strings = {"[{\"runId\":1}]", "7", "{}"})
  void keepsTheResultsBesideDamagedPublications(String damaged) throws IOException {
    assertThat(readBack(damaged).entries(TEN_YEARS)).containsExactly(entry(1, 100));
  }
}
