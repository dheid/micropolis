package micropolisj.presentation.client.score.reading;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.io.ByteSource;
import java.time.Duration;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.Test;

class HttpListSourceTest {

  private static final String PATH = "a/summary.json";

  @AutoClose private final ListServer server = new ListServer();

  private ListAnswer ask() {
    return server.source(Duration.ofSeconds(10)).fetch(PATH);
  }

  @Test
  void getsTheFileWithoutAnythingThatTellsPlayersApart() {
    ask();
    ask();

    assertThat(server.getReceived())
        .containsExactly(
            "GET /lists/a/summary.json Micropolis null",
            "GET /lists/a/summary.json Micropolis null");
  }

  @Test
  void givesTheFileAsItIs() {
    assertThat(ask())
        .extracting(answer -> String.valueOf(answer.file()))
        .isEqualTo(String.valueOf(ByteSource.wrap("a list".getBytes(US_ASCII))));
  }

  @Test
  void tellsThatThereIsNoFile() {
    server.setStatus(404);

    assertThat(ask()).isEqualTo(ListAnswer.missing());
  }

  @Test
  void isUnavailableForAnyOtherStatus() {
    server.setStatus(503);

    assertThat(ask()).isEqualTo(ListAnswer.failed(ListProblem.UNAVAILABLE));
  }

  @Test
  void followsNoRedirect() {
    server.setStatus(302);

    assertThat(ask()).isEqualTo(ListAnswer.failed(ListProblem.UNAVAILABLE));
  }

  @Test
  void readsNoFileThatIsTooLarge() {
    server.setAnswer(new byte[ListSource.MAX_BYTES + 1]);

    assertThat(ask()).isEqualTo(ListAnswer.failed(ListProblem.DAMAGED));
  }

  @Test
  void givesUpABodyThatTakesTooLong() {
    server.setTrickling(true);

    assertThat(server.source(Duration.ofMillis(300)).fetch(PATH))
        .isEqualTo(ListAnswer.failed(ListProblem.OFFLINE));
  }

  @Test
  void isOfflineWithoutAServer() {
    HttpListSource source = server.source(Duration.ofSeconds(10));
    server.close();

    assertThat(source.fetch(PATH)).isEqualTo(ListAnswer.failed(ListProblem.OFFLINE));
  }
}
