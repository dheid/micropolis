package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The city files of a replay. */
class PlaytestReplayFilesTest {

  @TempDir private Path folder;

  private SessionRun session;

  @BeforeEach
  void openSession() {
    session = new SessionRun(folder);
  }

  @Test
  void aReplaySavesIntoItsOwnFolder() {
    Path saved = folder.resolve("mine.cty");
    String save = "{\"command\":\"save\",\"file\":" + SessionRun.quoted(saved) + "}\n";
    session.record("{\"command\":\"new\",\"seed\":1}\n" + save);

    session.replay();

    assertThat(session.report().resolve("replay/city1.cty")).isRegularFile();
  }

  @Test
  void aCityLoadedAfterSavingItIsReplayedFromTheSavedOne() {
    String file = "\"file\":" + SessionRun.quoted(folder.resolve("mine.cty")) + "}\n";
    session.record(
        "{\"command\":\"new\",\"seed\":1}\n{\"command\":\"save\","
            + file
            + "{\"command\":\"load\",\"seed\":1,"
            + file);

    session.replay();

    assertThat(session.report().resolve("replay/result.json")).content().contains("\"rejected\":0");
  }

  @Test
  void aReplayReadsNothingOutsideItsFolder() throws IOException {
    session.recordBroken();
    Files.writeString(
        session.report().resolve("commands.jsonl"),
        "{\"command\":\"load\",\"seed\":1,\"file\":\"../broken.cty\"}\n");

    session.replay();

    assertThat(session.report().resolve("replay/result.json")).content().contains("\"rejected\":1");
  }
}
