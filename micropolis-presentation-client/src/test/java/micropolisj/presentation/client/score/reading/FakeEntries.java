package micropolisj.presentation.client.score.reading;

import java.security.InvalidAlgorithmParameterException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.spec.ECGenParameterSpec;
import java.time.LocalDate;
import java.util.Locale;
import micropolisj.presentation.client.score.online.ListRow;
import micropolisj.presentation.client.score.online.ListedName;
import micropolisj.presentation.client.score.online.Platform;

/** The entries of the made up lists and the keys that sign them. */
final class FakeEntries {

  private FakeEntries() {}

  /** The id of the entry at that rank of a published list. */
  static String entryId(int rank) {
    return String.format(Locale.ROOT, "00000000-0000-4000-8000-%012d", rank);
  }

  static ListRow row(int rank, int value) {
    return new ListRow(
        rank,
        entryId(rank),
        new ListedName(1, 2, 1234),
        value,
        LocalDate.of(2027, 1, 4),
        Platform.DESKTOP,
        "DE",
        "3.12.0",
        /* facts= */ null);
  }

  static KeyPair pair() {
    try {
      KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
      generator.initialize(new ECGenParameterSpec("secp256r1"));
      return generator.generateKeyPair();
    } catch (NoSuchAlgorithmException | InvalidAlgorithmParameterException e) {
      throw new IllegalStateException(e);
    }
  }
}
