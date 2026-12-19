package micropolisj.presentation.client.update;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.google.common.io.ByteStreams;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Duration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/**
 * Reads the latest release from the public GitHub API, which needs no token. The request carries
 * nothing but the generic name of the game. It uses {@link HttpURLConnection}, as the report
 * service does, because Android has no {@code java.net.http}.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class HttpReleaseSource implements ReleaseSource {

  /** The biggest answer that is read; the real one has a few kilobytes. */
  static final int MAX_BYTES = 64 * 1024;

  private static final URI LATEST =
      URI.create("https://api.github.com/repos/dheid/micropolis/releases/latest");
  private static final Duration TIMEOUT = Duration.ofSeconds(5);
  private static final int FORBIDDEN = 403;
  private static final int TOO_MANY_REQUESTS = 429;

  private final URI address;
  private final Duration timeout;

  /** The source of the game. */
  public static HttpReleaseSource ofGame() {
    return new HttpReleaseSource(LATEST, TIMEOUT);
  }

  @Override
  public String latestRelease() throws IOException {
    HttpURLConnection connection = (HttpURLConnection) address.toURL().openConnection();
    try {
      connection.setConnectTimeout(Math.toIntExact(timeout.toMillis()));
      connection.setReadTimeout(Math.toIntExact(timeout.toMillis()));
      // an answer from elsewhere is not the release list
      connection.setInstanceFollowRedirects(false);
      connection.setRequestProperty("User-Agent", "Micropolis");
      connection.setRequestProperty("Accept", "application/vnd.github+json");
      return read(connection);
    } finally {
      connection.disconnect();
    }
  }

  private static String read(HttpURLConnection connection) throws IOException {
    int status = connection.getResponseCode();
    if (status == FORBIDDEN || status == TOO_MANY_REQUESTS) {
      throw new RateLimitedException();
    }
    if (status != HttpURLConnection.HTTP_OK) {
      throw new IOException("The release server answered " + status);
    }
    try (InputStream in = connection.getInputStream()) {
      byte[] body = ByteStreams.toByteArray(ByteStreams.limit(in, MAX_BYTES + 1L));
      if (body.length > MAX_BYTES) {
        throw new IOException("The answer of the release server is too big");
      }
      return new String(body, UTF_8);
    }
  }
}
