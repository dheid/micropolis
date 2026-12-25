package micropolisj.presentation.client.score.publishing;

import static micropolisj.presentation.client.score.publishing.Samples.ID;
import static micropolisj.presentation.client.score.publishing.Samples.SECRET;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HttpScoreServiceTest {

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

  @Test
  void postsTheFieldsOfTheParcelAndNothingElse() {
    await(server.service().submit(PARCEL));

    assertThat(server.getReceived())
        .containsExactly(
            "POST /submit.php 1 Micropolis protocol=1&id="
                + ID
                + "&key=k&game=3.1.0&board=after-10-years%2Fnone%2Fmodern%2Fmedium&value=1554"
                + "&name=3-4-4821&platform=desktop&country=DE&group=g&moves=cnVu");
  }

  @Test
  void leavesOutTheCountryAndTheGroupThatAreNotGiven() {
    await(
        server
            .service()
            .submit(new ScoreParcel(ID, "k", "3.1.0", "b", 1, "n", "desktop", null, null, "cnVu")));

    assertThat(server.getReceived())
        .containsExactly(
            "POST /submit.php 1 Micropolis protocol=1&id="
                + ID
                + "&key=k&game=3.1.0&board=b&value=1&name=n&platform=desktop&moves=cnVu");
  }

  @Test
  void asksToRemoveARunWithItsKey() {
    await(server.service().delete(ID, SECRET));

    assertThat(server.getReceived())
        .containsExactly("POST /delete.php 1 Micropolis id=" + ID + "&secret=" + SECRET);
  }

  @Test
  void sendsNothingUntilTheExecutorRunsTheRequest() {
    Executor never = task -> {};

    new HttpScoreService(URI.create(server.address()), Duration.ofSeconds(1), List.of(), never)
        .submit(PARCEL);

    assertThat(server.getReceived()).isEmpty();
  }
}
