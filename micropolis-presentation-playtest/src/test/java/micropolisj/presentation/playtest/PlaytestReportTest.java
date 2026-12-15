package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import micropolisj.gameplay.build.BuildInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The report folder of a session. */
class PlaytestReportTest {

  @TempDir private Path folder;

  private SessionRun session;

  @BeforeEach
  void openSession() {
    session = new SessionRun(folder);
  }

  @Test
  void recordsVersionAndLimits() {
    session.run("", "--report", session.report().toString(), "--max-steps", "7");

    assertThat(session.report().resolve("session.json"))
        .content()
        .contains("\"version\":\"" + BuildInfo.current().version() + "\"", "\"maxSteps\":7");
  }

  @Test
  void keepsTheCityFromBeforeTheFinding() throws IOException {
    session.recordBroken();

    assertThat(session.report().resolve("before-2.cty")).isRegularFile();
  }

  @Test
  void namesThatCityInTheFinding() throws IOException {
    session.recordBroken();

    assertThat(session.report().resolve("findings.json"))
        .content()
        .contains("\"city\":\"before-2.cty\"");
  }

  @Test
  void keepsACopyOfALoadedCity() throws IOException {
    session.recordBroken();

    assertThat(session.report().resolve("city1.cty"))
        .hasSameBinaryContentAs(folder.resolve("broken.cty"));
  }

  @Test
  void recordsNoAbsolutePaths() throws IOException {
    session.recordBroken();

    assertThat(session.report().resolve("commands.jsonl"))
        .content()
        .doesNotContain(folder.toString());
  }

  @Test
  void writesNoAbsolutePathIntoTheResult() throws IOException {
    session.recordBroken();

    assertThat(session.report().resolve("result.json")).content().doesNotContain(folder.toString());
  }

  @Test
  void describesHowToReplay() throws IOException {
    session.recordBroken();

    assertThat(session.report().resolve("report.md"))
        .content()
        .contains(
            "micropolisj.presentation.playtest.Playtest --replay \"report\"",
            BuildInfo.current().version());
  }
}
