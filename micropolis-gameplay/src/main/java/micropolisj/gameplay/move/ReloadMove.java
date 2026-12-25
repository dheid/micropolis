package micropolisj.gameplay.move;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.hash.Hashing;
import java.util.regex.Pattern;

/**
 * The city was saved and opened again, or a saved run went on.
 *
 * @param seed the new seed that chance follows from then on
 * @param citySha256 the SHA-256 of the bytes of the city file that was opened, as 64 hex digits
 */
public record ReloadMove(long seed, String citySha256) implements PlayerMove {

  private static final Pattern SHA_256_HEX = Pattern.compile("[0-9a-f]{64}");

  /** Refuses what is no SHA-256. */
  public ReloadMove {
    checkArgument(SHA_256_HEX.matcher(citySha256).matches(), "no SHA-256: %s", citySha256);
  }

  /** The move of opening the city file of these bytes. */
  public static ReloadMove opening(long seed, byte[] cityFile) {
    return new ReloadMove(seed, Hashing.sha256().hashBytes(cityFile).toString());
  }
}
