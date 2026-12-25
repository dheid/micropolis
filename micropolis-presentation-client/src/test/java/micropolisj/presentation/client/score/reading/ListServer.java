package micropolisj.presentation.client.score.reading;

import static java.nio.charset.StandardCharsets.US_ASCII;

import com.google.common.util.concurrent.Uninterruptibles;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.score.server.ScoreAddress;

/** A score server inside the test, on the loopback interface. */
final class ListServer implements AutoCloseable {

  @Getter private final List<String> received = new ArrayList<>();
  @Setter private int status = 200;
  @Setter private byte[] answer = "a list".getBytes(US_ASCII);

  /** Sends the body a byte at a time, with a pause between two that no read timeout notices. */
  @Setter private boolean trickling;

  private final CountDownLatch closed = new CountDownLatch(1);
  private final HttpServer server;

  ListServer() {
    try {
      server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    server.createContext("/", this::handle);
    server.start();
  }

  private void handle(HttpExchange exchange) throws IOException {
    received.add(
        String.join(
            " ",
            exchange.getRequestMethod(),
            exchange.getRequestURI().toString(),
            exchange.getRequestHeaders().getFirst("User-Agent"),
            String.valueOf(exchange.getRequestHeaders().getFirst("Cookie"))));
    exchange.getResponseHeaders().add("Set-Cookie", "visitor=1");
    if (status == HttpURLConnection.HTTP_MOVED_TEMP) {
      exchange.getResponseHeaders().add("Location", "/elsewhere");
    }
    exchange.sendResponseHeaders(status, trickling ? 0 : answer.length);
    try (OutputStream body = exchange.getResponseBody()) {
      if (trickling) {
        trickle(body);
      } else {
        body.write(answer);
      }
    }
  }

  private void trickle(OutputStream body) throws IOException {
    // ends by itself after some seconds, so that a reader without a limit fails instead of hanging
    for (int sent = 0; sent < 100; sent++) {
      body.write(' ');
      body.flush();
      if (Uninterruptibles.awaitUninterruptibly(closed, 50, TimeUnit.MILLISECONDS)) {
        return;
      }
    }
  }

  HttpListSource source(Duration readTimeout) {
    InetSocketAddress address = server.getAddress();
    URI root = URI.create("http://" + address.getHostString() + ":" + address.getPort() + "/");
    return new HttpListSource(new ScoreAddress(root), Duration.ofSeconds(5), readTimeout);
  }

  @Override
  public void close() {
    closed.countDown();
    server.stop(0);
  }
}
