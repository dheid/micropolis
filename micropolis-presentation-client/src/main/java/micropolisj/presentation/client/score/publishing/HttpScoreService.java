package micropolisj.presentation.client.score.publishing;

import static com.google.common.base.Preconditions.checkArgument;
import static java.nio.charset.StandardCharsets.US_ASCII;
import static java.nio.charset.StandardCharsets.UTF_8;

import com.google.common.net.InetAddresses;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.security.PublicKey;
import java.time.Duration;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;
import lombok.EqualsAndHashCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The server of the online lists ({@code score-server/}) over HTTPS; only a server on this computer
 * may be asked without it, for trying one out. The log never names anything of a request.
 */
@EqualsAndHashCode
public final class HttpScoreService implements ScoreService {

  /** The system property with the address of another server, for trying one out. */
  static final String ADDRESS_PROPERTY = "micropolis.scoreServer";

  private static final Logger LOG = LoggerFactory.getLogger(HttpScoreService.class);

  private static final String SERVER = "https://micropolis-scores.daniel-heid.de/";

  private static final Duration TIMEOUT = Duration.ofSeconds(30);

  /** A status file is a few hundred bytes. */
  private static final int MAX_STATUS_BYTES = 8 * 1024;

  private static final Pattern ID = Pattern.compile("[0-9a-f-]{36}");

  private final URI address;
  private final Duration timeout;
  private final List<PublicKey> keys;
  private final Executor executor;

  HttpScoreService(URI address, Duration timeout, Collection<PublicKey> keys, Executor executor) {
    checkArgument(isSafe(address), "neither HTTPS nor this computer: %s", address);
    this.address = address;
    this.timeout = timeout;
    this.keys = List.copyOf(keys);
    this.executor = executor;
  }

  /**
   * The server of the game. Nothing is sent or asked until a method is called.
   *
   * @param keys the public keys that sign the answers
   * @param executor runs the requests, away from the user interface
   */
  public static HttpScoreService ofGame(
      Properties system, Collection<PublicKey> keys, Executor executor) {
    URI address = URI.create(system.getProperty(ADDRESS_PROPERTY, SERVER));
    return new HttpScoreService(address, TIMEOUT, keys, executor);
  }

  @Override
  public CompletionStage<ServerAnswer> submit(ScoreParcel parcel) {
    return post("submit.php", parcel.fields());
  }

  @Override
  public CompletionStage<ServerAnswer> delete(String id, String deletionKey) {
    Map<String, String> fields = new LinkedHashMap<>();
    fields.put("id", id);
    fields.put("secret", deletionKey);
    return post("delete.php", fields);
  }

  @Override
  public CompletionStage<RunCheck> status(String id) {
    return CompletableFuture.supplyAsync(() -> statusNow(id), executor);
  }

  private CompletionStage<ServerAnswer> post(String script, Map<String, String> fields) {
    return CompletableFuture.supplyAsync(() -> postNow(script, fields), executor);
  }

  private ServerAnswer postNow(String script, Map<String, String> fields) {
    StringJoiner form = new StringJoiner("&");
    fields.forEach((name, value) -> form.add(name + "=" + URLEncoder.encode(value, UTF_8)));
    try (ScoreConnection connection = new ScoreConnection(address.resolve(script), timeout)) {
      int status = connection.post(form.toString().getBytes(US_ASCII));
      ServerAnswer answer = answerFor(status);
      if (answer != ServerAnswer.TAKEN && LOG.isWarnEnabled()) {
        LOG.warn("The score server answered {}", status);
      }
      return answer;
    } catch (IOException e) {
      if (LOG.isWarnEnabled()) {
        LOG.warn("Cannot reach the score server: {}", e.getClass().getSimpleName());
      }
      return ServerAnswer.OFFLINE;
    }
  }

  private RunCheck statusNow(String id) {
    // an id from a damaged file must not name another file of the server
    if (!ID.matcher(id).matches()) {
      return new RunCheck(CheckState.UNKNOWN, null);
    }
    String path = "status/" + id + ".json";
    try (ScoreConnection connection =
        new ScoreConnection(address.resolve("lists/" + path), timeout)) {
      return switch (connection.status()) {
        case HttpURLConnection.HTTP_OK ->
            SignedStatus.read(connection.content(MAX_STATUS_BYTES), path, keys);
        case HttpURLConnection.HTTP_NOT_FOUND -> new RunCheck(CheckState.BEING_CHECKED, null);
        default -> new RunCheck(CheckState.UNKNOWN, null);
      };
    } catch (IOException e) {
      if (LOG.isWarnEnabled()) {
        LOG.warn("Cannot reach the score server: {}", e.getClass().getSimpleName());
      }
      return new RunCheck(CheckState.OFFLINE, null);
    }
  }

  private static ServerAnswer answerFor(int status) {
    return switch (status) {
      case HttpURLConnection.HTTP_NO_CONTENT -> ServerAnswer.TAKEN;
      case HttpURLConnection.HTTP_BAD_REQUEST,
          HttpURLConnection.HTTP_FORBIDDEN,
          HttpURLConnection.HTTP_BAD_METHOD,
          HttpURLConnection.HTTP_ENTITY_TOO_LARGE ->
          ServerAnswer.REFUSED;
      // busy or closed (429, 503), and anything unexpected, such as a redirect: the run may
      // still be taken another time, and its key must be kept
      default -> ServerAnswer.TRY_LATER;
    };
  }

  private static boolean isSafe(URI address) {
    String host = address.getHost();
    if (host == null) {
      return false;
    }
    boolean local =
        "localhost".equals(host)
            || (InetAddresses.isUriInetAddress(host)
                && InetAddresses.forUriString(host).isLoopbackAddress());
    return "https".equals(address.getScheme()) || (local && "http".equals(address.getScheme()));
  }
}
