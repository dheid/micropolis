package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Replaying the report folder of a session. */
class PlaytestReplayTest {

  @TempDir private Path folder;

  private SessionRun session;

  @BeforeEach
  void openSession() {
    session = new SessionRun(folder);
  }

  @Test
  void confirmsAFindingThatHappensAgain() throws IOException {
    session.recordBroken();

    session.replay();

    assertThat(session.output()).contains("\"verdict\":\"CONFIRMED\"");
  }

  @Test
  void aConfirmedDefectFailsTheReplay() throws IOException {
    session.recordBroken();

    assertThat(session.replay()).isEqualTo(1);
  }

  @Test
  void marksAFindingThatDoesNotHappenAgain() throws IOException {
    session.recordBroken();
    forgetTheLoading();

    session.replay();

    assertThat(session.output()).contains("\"verdict\":\"NOT_REPRODUCED\"");
  }

  @Test
  void anUnreproducedFindingIsNoDefect() throws IOException {
    session.recordBroken();
    forgetTheLoading();

    assertThat(session.replay()).isZero();
  }

  @Test
  void writesTheVerdictsIntoTheReport() throws IOException {
    session.recordBroken();

    session.replay();

    assertThat(session.report().resolve("report.md")).content().contains("CONFIRMED");
  }

  @Test
  void replaysWithoutTheOriginalFiles() throws IOException {
    session.recordBroken();
    Files.delete(folder.resolve("broken.cty"));

    assertThat(session.replay()).isEqualTo(1);
  }

  private void forgetTheLoading() throws IOException {
    Path commands = session.report().resolve("commands.jsonl");
    Files.writeString(commands, Files.readAllLines(commands).getFirst() + "\n");
  }
}
