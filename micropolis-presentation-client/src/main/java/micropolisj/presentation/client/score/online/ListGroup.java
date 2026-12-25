package micropolisj.presentation.client.score.online;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Whose results a list holds.
 *
 * @param pathPart its name on the server
 */
public record ListGroup(String pathPart) {

  private static final Pattern COUNTRY_CODE = Pattern.compile("[A-Z]{2}");

  private static final Pattern CODE_HASH = Pattern.compile("[0-9a-f]{64}");

  /** A group is named after the first digits of the hash of its code. */
  private static final int GROUP_DIGITS = 32;

  private static final Pattern PATH_PART =
      Pattern.compile("everyone|platform-(desktop|android)|country-[a-z]{2}|group-[0-9a-f]{32}");

  /** Refuses a name that is no list of the server, as it becomes part of a path. */
  public ListGroup {
    checkArgument(PATH_PART.matcher(pathPart).matches(), "no such group: %s", pathPart);
  }

  public static ListGroup everyone() {
    return new ListGroup("everyone");
  }

  public static ListGroup platform(Platform platform) {
    return new ListGroup("platform-" + platform.name().toLowerCase(Locale.ROOT));
  }

  /**
   * The list of a country, named by its ISO 3166 code. Any two capital letters count, because the
   * server takes them, whether or not this Java knows the country.
   */
  public static ListGroup country(String code) {
    checkArgument(COUNTRY_CODE.matcher(code).matches(), "no such country: %s", code);
    return new ListGroup("country-" + code.toLowerCase(Locale.ROOT));
  }

  /** The list of friends with a common code, named by the SHA-256 of that code as hex digits. */
  public static ListGroup friends(String codeHash) {
    checkArgument(CODE_HASH.matcher(codeHash).matches(), "no hash of a code");
    return new ListGroup("group-" + codeHash.substring(0, GROUP_DIGITS));
  }
}
