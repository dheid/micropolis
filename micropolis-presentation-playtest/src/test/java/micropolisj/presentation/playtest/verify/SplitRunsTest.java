package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;
import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static micropolisj.presentation.playtest.verify.Runs.YEAR;
import static micropolisj.presentation.playtest.verify.Runs.newMap;
import static micropolisj.presentation.playtest.verify.Runs.pointsAfter;
import static micropolisj.presentation.playtest.verify.Runs.town;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.replay.SimulationVersion;
import micropolisj.presentation.client.score.online.ListRow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The splitting of submissions into the files of the check. */
class SplitRunsTest {

  private static final String SUBMISSION = SubmissionFolder.SUBMITTED_RUN;

  private static final String BOARD = "after-10-years/none/modern/easy";

  @TempDir private Path directory;

  private Path arrivals() {
    return directory.resolve("arrivals");
  }

  /** A submission of a run with real moves. */
  private static String submissionOf(int value, RunRecord record) throws CityFileFormatException {
    String moves =
        Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(MoveCodec.encode(new SavedRun(SimulationVersion.CURRENT, record)));
    return Arrival.of10Years(1, value).withBoard(BOARD).withMoves(moves).json();
  }

  private int split() {
    return SplitRuns.run(arrivals().toString());
  }

  private String read(String file) throws IOException {
    Path path = arrivals().resolve(file);
    return Files.exists(path) ? Files.readString(path, UTF_8) : "";
  }

  @Test
  void writesTheSubmissionAsTheCheckTakesIt() throws IOException {
    new Checker(directory).put(idOf(1) + SUBMISSION, Arrival.of10Years(1, 1554).json());

    split();

    assertThat(read(idOf(1) + ".json"))
        .isEqualTo(
            "{\"board\":{\"category\":\"AFTER_10_YEARS\",\"subject\":\"\",\"mode\":\"MODERN\","
                + "\"level\":\"MEDIUM\",\"aided\":false},\"value\":1554}");
  }

  @Test
  void writesTheMovesAsTheirBytes() throws IOException {
    Arrival arrival = Arrival.of10Years(1, 1554).withMoves("AAECAwQ");
    new Checker(directory).put(idOf(1) + SUBMISSION, arrival.json());

    split();

    assertThat(arrivals().resolve(idOf(1) + ".moves")).hasBinaryContent(new byte[] {0, 1, 2, 3, 4});
  }

  @Test
  void writesNothingOfADamagedSubmission() {
    new Checker(directory).put(idOf(1) + SUBMISSION, "{}");

    split();

    assertThat(arrivals()).isDirectoryNotContaining(file -> file.toString().endsWith(".moves"));
  }

  @Test
  void endsWellEvenWithADamagedSubmission() {
    new Checker(directory).put(idOf(1) + SUBMISSION, "{}");

    assertThat(split()).isZero();
  }

  @Test
  void leadsFromASubmissionToItsSignedList() throws IOException {
    RunRecord record = newMap(11 * YEAR, town());
    int points = pointsAfter(record, 10);
    Checker checker = new Checker(directory);
    checker.put(idOf(1) + SUBMISSION, submissionOf(points, record));
    split();
    VerifyRuns.run(new String[] {arrivals().toString()}, new TickingClock(Duration.ofMillis(2)));

    assertThat(checker.build().rows(BOARD + "/all/everyone", 1))
        .extracting(ListRow::value)
        .containsExactly(points);
  }
}
