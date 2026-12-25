package micropolisj.presentation.client.score.publishing;

import static java.nio.charset.StandardCharsets.US_ASCII;

import com.google.common.util.concurrent.Uninterruptibles;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.security.PublicKey;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.score.server.ScoreAddress;

/** A score server inside the test, on the loopback interface. */
final class ScoreServer implements AutoCloseable {

  private static final int NO_BODY = -1;

  @Getter private final List<String> received = new ArrayList<>();
  @Setter private int status = 204;
  @Setter private byte[] answer = new byte[0];

  /** Answers only once the server is closed. */
  @Setter private boolean silent;

  private final CountDownLatch closed = new CountDownLatch(1);
  private final HttpServer server;

  ScoreServer() throws IOException {
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext("/", this::handle);
    server.start();
  }

  private void handle(HttpExchange exchange) throws IOException {
    received.add(
        String.join(
            " ",
            exchange.getRequestMethod(),
            exchange.getRequestURI().getPath(),
            exchange.getRequestHeaders().getFirst("X-Micropolis-Score"),
            exchange.getRequestHeaders().getFirst("User-Agent"),
            new String(exchange.getRequestBody().readAllBytes(), US_ASCII)));
    if (silent) {
      boolean unused = Uninterruptibles.awaitUninterruptibly(closed, 1, TimeUnit.MINUTES);
    }
    if (status >= HttpURLConnection.HTTP_MULT_CHOICE
        && status < HttpURLConnection.HTTP_BAD_REQUEST) {
      exchange.getResponseHeaders().add("Location", "/elsewhere");
    }
    exchange.sendResponseHeaders(status, answer.length == 0 ? NO_BODY : answer.length);
    exchange.getResponseBody().write(answer);
    exchange.close();
  }

  String address() {
    InetSocketAddress address = server.getAddress();
    return "http://" + address.getHostString() + ":" + address.getPort();
  }

  /** The service of the game, sent to this server. */
  HttpScoreService service(PublicKey... keys) {
    Properties system = new Properties();
    system.setProperty(ScoreAddress.PROPERTY, address());
    return HttpScoreService.ofGame(system, List.of(keys), Runnable::run);
  }

  /** A service that gives up after a moment. */
  HttpScoreService impatient() {
    return new HttpScoreService(
        URI.create(address()), Duration.ofMillis(200), List.of(), Runnable::run);
  }

  @Override
  public void close() {
    closed.countDown();
    server.stop(0);
  }
}
