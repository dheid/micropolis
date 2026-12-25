package micropolisj.presentation.client.score.publishing;

import com.google.common.io.ByteStreams;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Duration;

/**
 * One request to the server of the lists. It follows no redirect, which would send a run somewhere
 * the player was not told, and names the game only. It uses {@link HttpURLConnection}, because
 * Android has no {@code java.net.http}.
 */
final class ScoreConnection implements AutoCloseable {

  private final HttpURLConnection connection;

  ScoreConnection(URI address, Duration timeout) throws IOException {
    connection = (HttpURLConnection) address.toURL().openConnection();
    connection.setConnectTimeout(Math.toIntExact(timeout.toMillis()));
    connection.setReadTimeout(Math.toIntExact(timeout.toMillis()));
    connection.setInstanceFollowRedirects(false);
    connection.setUseCaches(false);
    connection.setRequestProperty("User-Agent", "Micropolis");
  }

  /** Posts a form and returns the status of the answer. */
  int post(byte[] form) throws IOException {
    connection.setRequestMethod("POST");
    // no web page can send this header through the browser of a visitor
    connection.setRequestProperty("X-Micropolis-Score", "1");
    connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
    connection.setDoOutput(true);
    connection.setFixedLengthStreamingMode(form.length);
    try (OutputStream out = connection.getOutputStream()) {
      out.write(form);
    }
    return connection.getResponseCode();
  }

  int status() throws IOException {
    return connection.getResponseCode();
  }

  /** The content of the answer, at most the given number of bytes. */
  byte[] content(int limit) throws IOException {
    try (InputStream in = connection.getInputStream()) {
      return ByteStreams.toByteArray(ByteStreams.limit(in, limit));
    }
  }

  @Override
  public void close() {
    connection.disconnect();
  }
}
