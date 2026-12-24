package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PlaytestSweepFailureTest {

  private static final String SEEDS = "--seeds";
  private static final String NO_CITY = "{\"command\":\"budget\"}\n";

  @TempDir private Path folder;

  /** A command that loads a city with a defect. */
  private String loadBroken() throws IOException {
    new SessionRun(folder).recordBroken();
    Path broken = folder.resolve("broken.cty");
    return "{\"command\":\"load\",\"seed\":1,\"file\":" + SessionRun.quoted(broken) + "}\n";
  }

  @Test
  void printsAnErrorForARejectedCommand() {
    SessionRun session = new SessionRun(folder);
    session.run(NO_CITY, SEEDS, "1-1");

    assertThat(session.output())
        .startsWith("{\"seed\":1,\"error\":\"Command rejected: no city yet");
  }

  @Test
  void endsWellAfterARejectedCommandAsASingleSessionDoes() {
    assertThat(new SessionRun(folder).run(NO_CITY, SEEDS, "1-2")).isZero();
  }

  @Test
  void printsTheDefectASessionFinds() throws IOException {
    String load = loadBroken();
    SessionRun session = new SessionRun(folder);
    session.run(load, SEEDS, "4-4");

    assertThat(session.output()).startsWith("{\"seed\":4,\"error\":\"");
  }

  @Test
  void endsWithTheExitCodeOfFindings() throws IOException {
    assertThat(new SessionRun(folder).run(loadBroken(), SEEDS, "4-4"))
        .isEqualTo(PlaytestRunner.FINDINGS);
  }

  @Test
  void endsWithAnErrorForAComparisonWithoutSeeds() {
    assertThat(new SessionRun(folder).run(NO_CITY, "--compare", "second.jsonl"))
        .isEqualTo(PlaytestRunner.INTERNAL_ERROR);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{\"command\":\"save\",\"file\":\"city.cty\"}\n",
        "{\"command\":\"screenshot\"}\n",
        "{\"command\":\"film\",\"steps\":1}\n"
      })
  void refusesAScriptThatWritesFilesBeforeItPlaysASeed(String command) {
    SessionRun session = new SessionRun(folder);
    int exitCode = session.run(command, SEEDS, "1-2");

    assertThat(exitCode + session.output()).isEqualTo("2");
  }
}
