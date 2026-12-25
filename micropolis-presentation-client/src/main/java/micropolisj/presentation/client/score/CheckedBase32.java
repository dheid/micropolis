package micropolisj.presentation.client.score;

import com.google.common.io.BaseEncoding;
import java.util.Optional;

/**
 * Bytes as text that a person can type: Crockford's Base32, which has no I, L, O and U, and one
 * check character at the end.
 *
 * <p>The check is the sum of all characters in the field GF(32), each weighted with another power
 * of its generator. Neighbors have different weights and no weight is zero, so every single wrong
 * character and every swap of two different neighbors changes the sum.
 */
public final class CheckedBase32 {

  private static final String ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";

  /** The same bit packing with another alphabet, which {@link BaseEncoding} cannot be given. */
  private static final BaseEncoding PACKING = BaseEncoding.base32Hex().omitPadding();

  private static final String PACKING_ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUV";

  /** The polynomial x^5 + x^2 + 1, which defines the field. */
  private static final int FIELD_POLYNOMIAL = 0b100101;

  private CheckedBase32() {}

  /** The characters of the bytes, followed by the check character. */
  public static String write(byte[] data) {
    String characters = translate(PACKING.encode(data), PACKING_ALPHABET, ALPHABET);
    // the check character is what makes the sum of the whole text zero
    return characters + ALPHABET.charAt(timesGenerator(sum(characters)));
  }

  /**
   * The bytes of a text of {@link #write}, in upper case and without separators; empty if a
   * character is wrong, missing or too much.
   */
  public static Optional<byte[]> read(String text) {
    if (text.isEmpty() || !text.chars().allMatch(c -> ALPHABET.indexOf(c) >= 0) || sum(text) != 0) {
      return Optional.empty();
    }
    String packed = translate(text.substring(0, text.length() - 1), ALPHABET, PACKING_ALPHABET);
    if (!PACKING.canDecode(packed)) {
      return Optional.empty();
    }
    byte[] data = PACKING.decode(packed);
    // unused bits at the end would give the same bytes a second spelling
    return write(data).equals(text) ? Optional.of(data) : Optional.empty();
  }

  private static String translate(String text, String from, String to) {
    StringBuilder translated = new StringBuilder(text.length());
    for (int index = 0; index < text.length(); index++) {
      translated.append(to.charAt(from.indexOf(text.charAt(index))));
    }
    return translated.toString();
  }

  private static int sum(String characters) {
    int sum = 0;
    for (int index = 0; index < characters.length(); index++) {
      sum = timesGenerator(sum) ^ ALPHABET.indexOf(characters.charAt(index));
    }
    return sum;
  }

  private static int timesGenerator(int value) {
    int shifted = value << 1;
    return shifted < ALPHABET.length() ? shifted : shifted ^ FIELD_POLYNOMIAL;
  }
}
