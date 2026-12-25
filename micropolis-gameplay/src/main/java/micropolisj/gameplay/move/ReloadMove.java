package micropolisj.gameplay.move;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.hash.Hashing;
import java.util.regex.Pattern;

/**
 * The city was saved and opened again, or a saved run went on.
 *
 * @param seed the new seed that chance follows from then on
 * @param citySha256 the SHA-256 of the city that was opened, in the form that {@code ReplayForm}
 *     gives it, as 64 hex digits
 */
public record ReloadMove(long seed, String citySha256) implements PlayerMove {

  private static final Pattern SHA_256_HEX = Pattern.compile("[0-9a-f]{64}");

  /** Refuses what is no SHA-256. */
  public ReloadMove {
    checkArgument(SHA_256_HEX.matcher(citySha256).matches(), "no SHA-256: %s", citySha256);
  }

  /**
   * The move of having opened a city of this form; the seed is planted after the city was opened.
   */
  public static ReloadMove opening(long seed, byte[] cityForm) {
    return new ReloadMove(seed, Hashing.sha256().hashBytes(cityForm).toString());
  }
}
