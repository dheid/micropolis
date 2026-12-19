package micropolisj.presentation.client.report;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static java.nio.charset.StandardCharsets.UTF_8;

import com.google.common.io.BaseEncoding;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.time.Duration;
import java.util.Properties;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Sends reports to the report server of the project ({@code report-server/}), which files them for
 * the maintainer. This is the only network access of the game, and only a report the player sends
 * causes it. The class uses {@link HttpURLConnection}, because Android has no {@code
 * java.net.http}.
 */
@RequiredArgsConstructor
@EqualsAndHashCode
public final class HttpReportService implements ReportService {

  /** The system property with the address of another server, for trying one out. */
  static final String ADDRESS_PROPERTY = "micropolis.reportServer";

  private static final Logger LOG = LoggerFactory.getLogger(HttpReportService.class);
  private static final String SERVER = "https://micropolis-report.daniel-heid.de/";
  private static final Duration TIMEOUT = Duration.ofSeconds(30);

  private final URI address;
  private final Duration timeout;

  static HttpReportService ofGame(Properties system) {
    return new HttpReportService(URI.create(system.getProperty(ADDRESS_PROPERTY, SERVER)), TIMEOUT);
  }

  @Override
  public boolean deliver(ReportParcel parcel) {
    try {
      int status = post(bodyOf(parcel).getBytes(US_ASCII));
      if (status != HttpURLConnection.HTTP_NO_CONTENT) {
        LOG.warn("The report server answered {}", status);
      }
      return status == HttpURLConnection.HTTP_NO_CONTENT;
    } catch (IOException e) {
      LOG.warn("Cannot send the report", e);
      return false;
    }
  }

  private int post(byte[] body) throws IOException {
    HttpURLConnection connection = (HttpURLConnection) address.toURL().openConnection();
    try {
      connection.setConnectTimeout(Math.toIntExact(timeout.toMillis()));
      connection.setReadTimeout(Math.toIntExact(timeout.toMillis()));
      // a redirect would send the report somewhere the player was not told
      connection.setInstanceFollowRedirects(false);
      connection.setRequestMethod("POST");
      connection.setRequestProperty("X-Micropolis-Report", "1");
      connection.setRequestProperty("User-Agent", "Micropolis");
      connection.setDoOutput(true);
      connection.setFixedLengthStreamingMode(body.length);
      try (OutputStream out = connection.getOutputStream()) {
        out.write(body);
      }
      return connection.getResponseCode();
    } finally {
      connection.disconnect();
    }
  }

  private static String bodyOf(ReportParcel parcel) throws IOException {
    StringBuilder body = new StringBuilder();
    append(body, "title", parcel.report().title());
    append(body, "text", parcel.report().text());
    append(body, "reply", parcel.replyTo());
    for (ReportFile file : parcel.files()) {
      // letters, digits, - and _ stay as they are in a form
      append(
          body, file.field(), BaseEncoding.base64Url().omitPadding().encode(file.content().read()));
    }
    return body.toString();
  }

  private static void append(StringBuilder body, String name, String value) {
    if (!body.isEmpty()) {
      body.append('&');
    }
    body.append(name).append('=').append(URLEncoder.encode(value, UTF_8));
  }
}
