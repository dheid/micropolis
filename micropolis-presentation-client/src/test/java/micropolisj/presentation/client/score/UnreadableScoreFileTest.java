package micropolisj.presentation.client.score;

import static micropolisj.presentation.client.score.ScoreSamples.TEN_YEARS;
import static micropolisj.presentation.client.score.ScoreSamples.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIOException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UnreadableScoreFileTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-25T10:00:00Z"), ZoneOffset.UTC);

  private static final String SCORES_JSON = "scores.json";

  private static final String ASIDE = "scores.json.unreadable-2026-12-25";

  private static final String ENTRY =
      """
      {"version":1,"entries":[{"runId":1,"board":{"category":"AFTER_10_YEARS","subject":"",\
      "mode":"MODERN","level":"MEDIUM","aided":false},"value":100,"day":"2026-12-25",\
      "cityName":"Springfield","course":[100,100]}]}\
      """;

  @TempDir private Path folder;

  @Test
  void savesAfterThereWasNoFile() throws IOException {
    ScoreFile file = file();
    file.read();

    file.write(new LocalScores());

    assertThat(folder.resolve(SCORES_JSON)).exists();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "null",
        "{\"version\":1,\"entries\":[",
        "{\"version\":2,\"entries\":[]}",
        "{\"version\":0,\"entries\":[]}",
        "{\"version\":1,\"entries\":[null]}",
        "{\"version\":1,\"entries\":[{}]}",
        "{\"version\":1,\"entries\":[]} trailing"
      })
  void keepsADamagedFileUnderAnotherName(String content) throws IOException {
    Files.writeString(folder.resolve(SCORES_JSON), content);

    file().read();

    assertThat(folder.resolve(ASIDE)).hasContent(content);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "\"value\":100 > \"value\":-1",
        "\"value\":100 > \"value\":99999999999",
        "\"value\":100 > \"value\":1.5",
        "\"value\":100 > \"value\":\"100\"",
        "\"value\":100, > ",
        "\"runId\":1, > ",
        ",\"aided\":false > ",
        ",\"level\":\"MEDIUM\" > ",
        "\"aided\":false > \"aided\":null",
        "\"level\":\"MEDIUM\" > \"level\":1",
        "\"mode\":\"MODERN\" > \"mode\":1",
        "\"2026-12-25\" > \"+999999999-01-01\"",
        "[100,100] > [null]"
      })
  void refusesAValueThatNoResultHas(String change) throws IOException {
    String[] parts = change.split(" > ", -1);
    Files.writeString(folder.resolve(SCORES_JSON), ENTRY.replace(parts[0], parts[1]));

    file().read();

    assertThat(folder.resolve(ASIDE)).exists();
  }

  @Test
  void ignoresMembersItDoesNotKnow() throws IOException {
    Files.writeString(
        folder.resolve(SCORES_JSON),
        ENTRY
            .replace("\"version\":1", "\"seen\":[1],\"version\":1")
            .replace("\"runId\":1", "\"later\":{\"a\":1},\"runId\":1"));

    assertThat(file().read().entries(TEN_YEARS)).containsExactly(entry(1, 100));
  }

  @Test
  void readsAFileWithoutVersionAndEntries() throws IOException {
    Files.writeString(folder.resolve(SCORES_JSON), "{}");

    file().read();

    assertThat(folder.resolve(SCORES_JSON)).exists();
  }

  @Test
  void setsAsideAFileLargerThanFiveMegabytes() throws IOException {
    Files.writeString(folder.resolve(SCORES_JSON), "{}" + " ".repeat(5 * 1024 * 1024));

    file().read();

    assertThat(folder.resolve(ASIDE)).exists();
  }

  @Test
  void neverReplacesAFileSetAsideEarlier() throws IOException {
    Files.writeString(folder.resolve(ASIDE), "first");
    Files.writeString(folder.resolve(SCORES_JSON), "second");

    file().read();

    assertThat(folder.resolve(ASIDE + "-2")).hasContent("second");
  }

  @Test
  @DisabledOnOs(OS.WINDOWS)
  void doesNotOverwriteAFileItCouldNotSetAside() throws IOException {
    Files.writeString(folder.resolve(SCORES_JSON), "damaged");
    ScoreFile file = file();
    Files.setPosixFilePermissions(folder, PosixFilePermissions.fromString("r-x------"));
    file.read();
    Files.setPosixFilePermissions(folder, PosixFilePermissions.fromString("rwx------"));

    assertThatIOException().isThrownBy(() -> file.write(new LocalScores()));
  }

  private ScoreFile file() {
    return new ScoreFile(folder, CLOCK);
  }
}
