package micropolisj.gui.dialog;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** The license shipped inside the game, so that it can be read offline. */
final class LicenseText {

  private LicenseText() {}

  static String read() {
    try (InputStream in =
        Objects.requireNonNull(LicenseText.class.getResourceAsStream("/LICENSE"), "/LICENSE")) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the license text", e);
    }
  }
}
