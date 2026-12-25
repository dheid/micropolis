package micropolisj.presentation.client.score.publishing;

import static micropolisj.presentation.client.score.publishing.Samples.ID;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.security.KeyPair;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SignedStatusTest {

  private final KeyPair keys = StatusFiles.pair();

  private ScoreServer server;

  @BeforeEach
  void startServer() throws IOException {
    server = new ScoreServer();
    server.setStatus(200);
  }

  @AfterEach
  void stopServer() {
    server.close();
  }

  private RunCheck ask() {
    return server.service(keys.getPublic()).status(ID).toCompletableFuture().join();
  }

  private static RunCheck only(CheckState state) {
    return new RunCheck(state, null);
  }

  @Test
  void tellsThatARunIsRefusedForAReasonOfANewerChecker() {
    server.setAnswer(
        StatusFiles.signed(StatusFiles.PATH, "\"state\":\"REFUSED\",\"reason\":\"NEW_ONE\"", keys));

    assertThat(ask()).isEqualTo(only(CheckState.REFUSED));
  }

  @Test
  void trustsNoFileThatAnotherKeySigned() {
    server.setAnswer(
        StatusFiles.signed(StatusFiles.PATH, "\"state\":\"LISTED\"", StatusFiles.pair()));

    assertThat(ask()).isEqualTo(only(CheckState.UNKNOWN));
  }

  @Test
  void trustsNoFileOfAnotherRun() {
    server.setAnswer(StatusFiles.signed("status/other.json", "\"state\":\"LISTED\"", keys));

    assertThat(ask()).isEqualTo(only(CheckState.UNKNOWN));
  }

  @Test
  void trustsNoSignedFileWithoutAState() {
    server.setAnswer(StatusFiles.signed(StatusFiles.PATH, "\"state\":\"SOMETHING\"", keys));

    assertThat(ask()).isEqualTo(only(CheckState.UNKNOWN));
  }

  @Test
  void readsNoMoreThanAStatusCanHold() {
    server.setAnswer(
        StatusFiles.signed(
            StatusFiles.PATH,
            "\"state\":\"LISTED\",\"more\":\"" + "x".repeat(20_000) + "\"",
            keys));

    assertThat(ask()).isEqualTo(only(CheckState.UNKNOWN));
  }

  @Test
  void followsNoRedirectToAStatus() {
    server.setStatus(302);

    assertThat(ask()).isEqualTo(only(CheckState.UNKNOWN));
  }
}
