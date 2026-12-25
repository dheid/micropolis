package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;
import static micropolisj.presentation.playtest.verify.Runs.YEAR;
import static micropolisj.presentation.playtest.verify.Runs.newMap;
import static micropolisj.presentation.playtest.verify.Submissions.FIRST;
import static micropolisj.presentation.playtest.verify.Submissions.SECOND;
import static micropolisj.presentation.playtest.verify.Submissions.refusal;
import static micropolisj.presentation.playtest.verify.Submissions.tenYears;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.online.RefusalReason;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Reading a folder of strangers' files. */
class VerifyRunsReadingTest {

  private static final String BOARD =
      "{\"board\":{\"category\":\"AFTER_10_YEARS\",\"subject\":\"\",\"mode\":\"MODERN\","
          + "\"level\":\"EASY\",\"aided\":false},";

  @TempDir private Path directory;

  private Submissions submissions() {
    return new Submissions(directory);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "null",
        "{\"value\":0}",
        "{\"board\":null,\"value\":0}",
        "{\"board\":{\"category\":\"AFTER_10_YEARS\",\"subject\":\"\",\"mode\":\"MODERN\","
            + "\"level\":\"EASY\"},\"value\":0}",
        "{\"board\":{\"category\":\"AFTER_10_YEARS\",\"mode\":\"MODERN\",\"level\":\"EASY\","
            + "\"aided\":false},\"value\":0}",
        "{\"board\":{\"category\":\"AFTER_10_YEARS\",\"subject\":\"\",\"mode\":\"MODERN\","
            + "\"level\":\"EASY\",\"aided\":false}}",
        BOARD + "\"value\":0,\"name\":\"x\"}",
        BOARD + "\"value\":0.5}",
        BOARD + "\"value\":\"0\"}",
        "{\"board\":{\"category\":0,\"subject\":\"\",\"mode\":\"MODERN\","
            + "\"level\":\"EASY\",\"aided\":false},\"value\":0}",
        BOARD + "\"value\":0,\"value\":0}",
        BOARD + "\"value\":0} {}"
      })
  void refusesWhatIsNoSubmission(String json) throws IOException {
    submissions().add(FIRST, json, newMap(YEAR));

    submissions().runCheck();

    assertThat(submissions().verdict(FIRST)).isEqualTo(refusal(RefusalReason.DAMAGED));
  }

  @Test
  void refusesASubmissionThatIsTooLarge() throws IOException {
    submissions().add(FIRST, tenYears(0) + " ".repeat(5000), newMap(YEAR));

    submissions().runCheck();

    assertThat(submissions().verdict(FIRST)).isEqualTo(refusal(RefusalReason.DAMAGED));
  }

  @Test
  void refusesARecordWithoutItsMoves() throws IOException {
    Files.writeString(directory.resolve(FIRST + ".json"), tenYears(0), UTF_8);

    submissions().runCheck();

    assertThat(submissions().verdict(FIRST)).isEqualTo(refusal(RefusalReason.DAMAGED));
  }

  @Test
  void followsNoSymbolicLink(@TempDir Path elsewhere) throws IOException {
    Path secret = Files.writeString(elsewhere.resolve("secret"), tenYears(0), UTF_8);
    submissions().add(FIRST, tenYears(0), newMap(YEAR));
    Files.delete(directory.resolve(FIRST + ".json"));
    Files.createSymbolicLink(directory.resolve(FIRST + ".json"), secret);

    submissions().runCheck();

    assertThat(submissions().verdict(FIRST)).isEqualTo(refusal(RefusalReason.DAMAGED));
  }

  @Test
  void leavesFilesWithOtherNamesAlone() throws IOException {
    Files.writeString(directory.resolve("notes.json"), "{}", UTF_8);
    Files.writeString(directory.resolve("ABCDEF00-0000-0000-0000-000000000000.json"), "{}", UTF_8);
    Files.createDirectory(directory.resolve(SECOND + ".moves"));

    submissions().runCheck();

    try (Stream<Path> files = Files.list(directory)) {
      assertThat(files).hasSize(3);
    }
  }

  @Test
  void keepsAVerdictThatIsThere() throws IOException {
    submissions().add(FIRST, tenYears(0), newMap(YEAR));
    Files.writeString(directory.resolve(FIRST + ".verdict.json"), "earlier", UTF_8);

    submissions().runCheck();

    assertThat(submissions().verdict(FIRST)).isEqualTo("earlier");
  }
}
