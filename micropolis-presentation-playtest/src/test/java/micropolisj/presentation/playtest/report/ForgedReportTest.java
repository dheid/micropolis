package micropolisj.presentation.playtest.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.presentation.playtest.SessionRun;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** A report folder comes from anyone, so a wrong one is rejected. */
class ForgedReportTest {

  private static final System.Logger LOG = System.getLogger(ForgedReportTest.class.getName());

  @TempDir private Path folder;

  @ParameterizedTest
  @CsvSource(
      delimiter = ';',
      value = {
        "session.json; null",
        "session.json; {}",
        "session.json; {\"protocol\":4,\"version\":\"1\",\"build\":\"1\",\"maxSteps\":-1,\"maxCommands\":1}",
        "findings.json; null",
        "findings.json; [null]",
        "findings.json; [{}]",
        "findings.json; {",
      })
  void rejectsWrongContent(String file, String content) throws IOException {
    SessionRun session = new SessionRun(folder);
    session.recordBroken();
    Files.writeString(session.report().resolve(file), content);

    assertThat(session.replay()).isEqualTo(2);
  }

  @FuzzTest(maxDuration = "5m")
  void readsOrRejectsAnyFindings(byte[] content) throws IOException {
    Files.writeString(
        folder.resolve("session.json"),
        "{\"protocol\":4,\"version\":\"1\",\"build\":\"1\",\"maxSteps\":1,\"maxCommands\":1}");
    Files.write(folder.resolve("findings.json"), content);
    assertThatCode(this::readOrReject).doesNotThrowAnyException();
  }

  private void readOrReject() throws IOException {
    try {
      RecordedReport.read(folder);
    } catch (CommandException | CharacterCodingException rejected) {
      LOG.log(System.Logger.Level.DEBUG, "Rejected", rejected);
    }
  }
}
