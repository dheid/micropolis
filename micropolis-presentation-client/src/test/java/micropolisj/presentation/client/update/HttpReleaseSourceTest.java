package micropolisj.presentation.client.update;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HttpReleaseSourceTest {
  private final List<String> agents = new ArrayList<>();
  private HttpServer server;
  private int status;
  private byte[] body;

  @BeforeEach
  void startServer() throws IOException {
    status = 200;
    body = "{}".getBytes(StandardCharsets.UTF_8);
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext(
        "/",
        exchange -> {
          agents.add(exchange.getRequestHeaders().getFirst("User-Agent"));
          exchange.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
          if (body.length > 0) {
            exchange.getResponseBody().write(body);
          }
          exchange.close();
        });
    server.start();
  }

  @AfterEach
  void stopServer() {
    server.stop(0);
  }

  private HttpReleaseSource source() {
    InetSocketAddress address = server.getAddress();
    URI uri = URI.create("http://" + address.getHostString() + ":" + address.getPort() + "/");
    return new HttpReleaseSource(uri, Duration.ofSeconds(5));
  }

  @Test
  void returnsTheBodyOfTheAnswer() throws IOException {
    assertThat(source().latestRelease()).isEqualTo("{}");
  }

  @Test
  void callsItselfOnlyMicropolis() throws IOException {
    source().latestRelease();

    assertThat(agents).containsExactly("Micropolis");
  }

  @Test
  void recognizesTheRateLimit() {
    status = 403;
    body = new byte[0];

    assertThatThrownBy(() -> source().latestRelease()).isInstanceOf(RateLimitedException.class);
  }

  @Test
  void refusesOtherErrorStatus() {
    status = 500;
    body = new byte[0];

    assertThatThrownBy(() -> source().latestRelease())
        .isInstanceOf(IOException.class)
        .isNotInstanceOf(RateLimitedException.class);
  }

  @Test
  void refusesAnswersAboveTheSizeLimit() {
    body = new byte[HttpReleaseSource.MAX_BYTES + 1];

    assertThatThrownBy(() -> source().latestRelease()).isInstanceOf(IOException.class);
  }
}
