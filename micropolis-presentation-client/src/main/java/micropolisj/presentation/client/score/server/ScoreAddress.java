package micropolisj.presentation.client.score.server;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.net.InetAddresses;
import java.net.URI;
import java.util.Properties;

/**
 * Where the server of the online lists ({@code score-server/}) is: over HTTPS, and only a server on
 * this computer may be asked without it, for trying one out.
 *
 * @param uri the root of the server, ending in {@code /}
 */
public record ScoreAddress(URI uri) {

  /** The system property with the address of another server, for trying one out. */
  public static final String PROPERTY = "micropolis.scoreServer";

  private static final String SERVER = "https://micropolis-scores.daniel-heid.de/";

  /** Refuses an address that could be read or changed on the way. */
  public ScoreAddress {
    checkArgument(isSafe(uri), "neither HTTPS nor this computer: %s", uri);
  }

  /** The server of the game, or the one that the system property names. */
  public static ScoreAddress ofGame(Properties system) {
    return new ScoreAddress(URI.create(system.getProperty(PROPERTY, SERVER)));
  }

  /** The address of a file or script of the server. */
  public URI resolve(String path) {
    return uri.resolve(path);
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
