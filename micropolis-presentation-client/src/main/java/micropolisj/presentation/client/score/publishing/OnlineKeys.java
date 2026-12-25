package micropolisj.presentation.client.score.publishing;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.IOException;
import java.io.InputStream;
import java.security.PublicKey;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import micropolisj.presentation.client.score.online.ListKeys;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The public keys of the online lists that this game was built with: the build copies them from
 * {@code score-server/} next to this class. A game without any has no online part.
 */
public final class OnlineKeys {

  private static final Logger LOG = LoggerFactory.getLogger(OnlineKeys.class);

  private static final List<String> FILES = List.of("scores-public.pem", "scores-public-spare.pem");

  /** A PEM file of a P-256 key is under 200 bytes. */
  private static final int MAX_BYTES = 4 * 1024;

  private OnlineKeys() {}

  /** The keys of the game, none if it was built without the online part. */
  public static List<PublicKey> ofGame() {
    return read(OnlineKeys.class::getResourceAsStream);
  }

  static List<PublicKey> read(Function<String, @Nullable InputStream> resources) {
    return FILES.stream().flatMap(file -> key(file, resources.apply(file)).stream()).toList();
  }

  private static Optional<PublicKey> key(String file, @Nullable InputStream resource) {
    if (resource == null) {
      return Optional.empty();
    }
    try (resource) {
      String pem = new String(resource.readNBytes(MAX_BYTES), US_ASCII);
      return Optional.of(ListKeys.publicKey(pem));
    } catch (IOException | IllegalArgumentException e) {
      LOG.warn("Cannot read the key of the online lists in {}", file, e);
      return Optional.empty();
    }
  }
}
