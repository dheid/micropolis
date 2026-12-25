package micropolisj.presentation.client.score.profile;

import static java.nio.charset.StandardCharsets.US_ASCII;

import com.google.common.base.Ascii;
import com.google.common.base.CharMatcher;
import com.google.common.base.Splitter;
import com.google.common.hash.Hashing;
import java.security.SecureRandom;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.CheckedBase32;

/**
 * The secret code of a group of friends: 80 bits from a secure random source as characters of
 * {@link CheckedBase32} with its check character. The game makes it, so that nobody can guess one,
 * and only its {@link #hash() hash} leaves the computer. Its {@code toString} does not show it, so
 * that no log does.
 */
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class GroupCode {

  private static final int DATA_BYTES = 10;

  /** The characters of the data and the check character. */
  private static final int LENGTH = 17;

  private static final int CHARACTERS_PER_GROUP = 4;

  /** More than a code with any spacing needs. */
  private static final int MAX_TYPED = 100;

  private static final CharMatcher SEPARATORS = CharMatcher.whitespace().or(CharMatcher.is('-'));

  /** The capitals without hyphens. */
  @Getter(AccessLevel.PACKAGE)
  private final String characters;

  /** A new code. */
  public static GroupCode create(SecureRandom random) {
    byte[] data = new byte[DATA_BYTES];
    random.nextBytes(data);
    return new GroupCode(CheckedBase32.write(data));
  }

  /**
   * The code of a typed or pasted text, in small or capital letters and with or without spaces and
   * hyphens, where O counts as 0 and I and L count as 1; empty if it is mistyped or made up.
   */
  public static Optional<GroupCode> read(String typed) {
    String characters = canonical(typed);
    return Optional.of(characters)
        .filter(text -> text.length() == LENGTH && CheckedBase32.read(text).isPresent())
        .map(GroupCode::new);
  }

  /** Whether the text has as many characters as a code. */
  public static boolean isComplete(String typed) {
    return canonical(typed).length() == LENGTH;
  }

  /** The code as the player sees and passes it on. */
  public String written() {
    return String.join("-", Splitter.fixedLength(CHARACTERS_PER_GROUP).split(characters));
  }

  /** The SHA-256 of the characters as hex digits, by which server and lists know the group. */
  public String hash() {
    return Hashing.sha256().hashString(characters, US_ASCII).toString();
  }

  @Override
  public String toString() {
    return "GroupCode";
  }

  private static String canonical(String typed) {
    if (typed.length() > MAX_TYPED) {
      return "";
    }
    return Ascii.toUpperCase(SEPARATORS.removeFrom(typed))
        .replace('O', '0')
        .replace('I', '1')
        .replace('L', '1');
  }
}
