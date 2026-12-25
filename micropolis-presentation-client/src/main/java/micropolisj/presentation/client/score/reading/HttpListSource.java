package micropolisj.presentation.client.score.reading;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.time.Duration;
import java.util.Properties;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.server.ScoreAddress;
import micropolisj.presentation.client.score.server.ScoreConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The lists on the score server: a {@code GET} with nothing but the path of the file. */
@RequiredArgsConstructor
final class HttpListSource implements ListSource {

  private static final Logger LOG = LoggerFactory.getLogger(HttpListSource.class);

  private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);

  private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);

  private final ScoreAddress address;
  private final Duration connectTimeout;
  private final Duration readTimeout;

  /** The lists of the server of the game. */
  static HttpListSource ofGame(Properties system) {
    return new HttpListSource(ScoreAddress.ofGame(system), CONNECT_TIMEOUT, READ_TIMEOUT);
  }

  @Override
  public ListAnswer fetch(String path) {
    try (ScoreConnection connection =
        new ScoreConnection(address.resolve("lists/" + path), connectTimeout, readTimeout)) {
      return switch (connection.status()) {
        case HttpURLConnection.HTTP_OK -> found(connection.content(MAX_BYTES + 1));
        case HttpURLConnection.HTTP_NOT_FOUND -> ListAnswer.missing();
        default -> ListAnswer.failed(ListProblem.UNAVAILABLE);
      };
    } catch (IOException e) {
      if (LOG.isWarnEnabled()) {
        LOG.warn("Cannot read a list: {}", e.getClass().getSimpleName());
      }
      return ListAnswer.failed(ListProblem.OFFLINE);
    }
  }

  private static ListAnswer found(byte[] file) {
    return file.length > MAX_BYTES
        ? ListAnswer.failed(ListProblem.DAMAGED)
        : ListAnswer.found(file);
  }
}
