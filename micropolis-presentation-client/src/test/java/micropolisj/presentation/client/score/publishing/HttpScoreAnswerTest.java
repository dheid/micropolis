package micropolisj.presentation.client.score.publishing;

import static micropolisj.presentation.client.score.publishing.Samples.ID;
import static micropolisj.presentation.client.score.publishing.Samples.SECRET;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.concurrent.CompletionStage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class HttpScoreAnswerTest {

  private static final ScoreParcel PARCEL =
      new ScoreParcel(
          ID,
          "k",
          "3.1.0",
          "after-10-years/none/modern/medium",
          1554,
          "3-4-4821",
          "desktop",
          "DE",
          "g",
          "cnVu");

  private ScoreServer server;

  @BeforeEach
  void startServer() throws IOException {
    server = new ScoreServer();
  }

  @AfterEach
  void stopServer() {
    server.close();
  }

  private static <T> T await(CompletionStage<T> answer) {
    return answer.toCompletableFuture().join();
  }

  @ParameterizedTest
  @CsvSource({
    "204, TAKEN",
    "429, TRY_LATER",
    "503, TRY_LATER",
    "400, REFUSED",
    "403, REFUSED",
    "405, REFUSED",
    "413, REFUSED",
    "200, TRY_LATER",
    "302, TRY_LATER",
    "307, TRY_LATER",
    "500, TRY_LATER"
  })
  void answersEachStatusOfTheServer(int status, ServerAnswer answer) {
    server.setStatus(status);

    assertThat(await(server.service().submit(PARCEL))).isEqualTo(answer);
  }

  @ParameterizedTest
  @ValueSource(ints = {301, 302, 303, 307, 308})
  void followsNoRedirect(int status) {
    server.setStatus(status);

    await(server.service().submit(PARCEL));

    assertThat(server.getReceived()).hasSize(1);
  }

  @Test
  void isOfflineWhenNoAnswerComesInTime() {
    server.setSilent(true);

    assertThat(await(server.impatient().submit(PARCEL))).isEqualTo(ServerAnswer.OFFLINE);
  }

  @Test
  void isOfflineWithoutAServer() {
    HttpScoreService service = server.service();
    server.close();

    assertThat(await(service.delete(ID, SECRET))).isEqualTo(ServerAnswer.OFFLINE);
  }
}
