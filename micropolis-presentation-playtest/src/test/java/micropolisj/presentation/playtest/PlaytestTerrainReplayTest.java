package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The report of a session that drew a city from a sketch. */
class PlaytestTerrainReplayTest {

  @TempDir private Path folder;

  private SessionRun session;

  @BeforeEach
  void recordATerrainCity() {
    session = new SessionRun(folder);
    session.record(
        "{\"command\":\"terrain\",\"seed\":1,\"file\":"
            + SessionRun.quoted(Path.of(PlaytestTerrainTest.SKETCH).toAbsolutePath())
            + "}\n{\"command\":\"funds\",\"amount\":100}\n");
  }

  @Test
  void theReportHoldsNoPathOfTheSketch() {
    assertThat(session.report().resolve("commands.jsonl")).content().doesNotContain("terrain.txt");
  }

  @Test
  void theReportAloneReplaysTheSession() {
    session.replay();

    assertThat(session.report().resolve("replay/result.json")).content().contains("\"rejected\":0");
  }
}
