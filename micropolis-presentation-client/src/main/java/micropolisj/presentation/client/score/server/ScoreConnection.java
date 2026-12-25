package micropolisj.presentation.client.score.server;

import com.google.common.base.Stopwatch;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.time.Duration;

/**
 * One request to the server of the lists. It follows no redirect, which would send a run somewhere
 * the player was not told, and names the game only. It uses {@link HttpURLConnection}, because
 * Android has no {@code java.net.http}.
 */
public final class ScoreConnection implements AutoCloseable {

  private static final int BUFFER_BYTES = 8 * 1024;

  private final HttpURLConnection connection;
  private final Duration readTimeout;

  public ScoreConnection(URI address, Duration timeout) throws IOException {
    this(address, timeout, timeout);
  }

  public ScoreConnection(URI address, Duration connectTimeout, Duration readTimeout)
      throws IOException {
    this.readTimeout = readTimeout;
    connection = (HttpURLConnection) address.toURL().openConnection();
    connection.setConnectTimeout(Math.toIntExact(connectTimeout.toMillis()));
    connection.setReadTimeout(Math.toIntExact(readTimeout.toMillis()));
    connection.setInstanceFollowRedirects(false);
    connection.setUseCaches(false);
    connection.setRequestProperty("User-Agent", "Micropolis");
  }

  /** Posts a form and returns the status of the answer. */
  public int post(byte[] form) throws IOException {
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

  public int status() throws IOException {
    return connection.getResponseCode();
  }

  /**
   * The content of the answer, at most the given number of bytes. The read timeout also limits the
   * whole body: that of the connection only limits the wait for each part of it, so a server that
   * sends a byte now and then could keep the game reading for days.
   */
  public byte[] content(int limit) throws IOException {
    Stopwatch taken = Stopwatch.createStarted();
    ByteArrayOutputStream content = new ByteArrayOutputStream();
    byte[] buffer = new byte[BUFFER_BYTES];
    try (InputStream in = connection.getInputStream()) {
      while (content.size() < limit) {
        int read = in.read(buffer, 0, Math.min(buffer.length, limit - content.size()));
        if (read < 0) {
          break;
        }
        if (taken.elapsed().compareTo(readTimeout) > 0) {
          throw new SocketTimeoutException("the answer takes too long");
        }
        content.write(buffer, 0, read);
      }
    }
    return content.toByteArray();
  }

  @Override
  public void close() {
    connection.disconnect();
  }
}
