package micropolisj.presentation.client.score.publishing;

import static micropolisj.presentation.client.score.publishing.Samples.ID;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.security.KeyPair;
import micropolisj.presentation.client.score.online.RefusalReason;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HttpScoreStatusTest {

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
  void asksForTheFileOfTheRun() {
    ask();

    assertThat(server.getReceived())
        .singleElement()
        .asString()
        .startsWith("GET /lists/status/" + ID + ".json ");
  }

  @Test
  void tellsThatARunIsListed() {
    server.setAnswer(StatusFiles.signed(StatusFiles.PATH, "\"state\":\"LISTED\"", keys));

    assertThat(ask()).isEqualTo(only(CheckState.LISTED));
  }

  @Test
  void tellsWhyARunIsRefused() {
    server.setAnswer(
        StatusFiles.signed(StatusFiles.PATH, "\"state\":\"REFUSED\",\"reason\":\"AIDED\"", keys));

    assertThat(ask()).isEqualTo(new RunCheck(CheckState.REFUSED, RefusalReason.AIDED));
  }

  @Test
  void isBeingCheckedWhileThereIsNoFile() {
    server.setStatus(404);

    assertThat(ask()).isEqualTo(only(CheckState.BEING_CHECKED));
  }

  @Test
  void isOfflineWithoutAServer() {
    HttpScoreService service = server.service();
    server.close();

    assertThat(service.status(ID).toCompletableFuture().join()).isEqualTo(only(CheckState.OFFLINE));
  }

  @Test
  void asksNothingAboutSomethingThatIsNoId() {
    server.service().status("../store.php").toCompletableFuture().join();

    assertThat(server.getReceived()).isEmpty();
  }
}
