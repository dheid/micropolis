package micropolisj.presentation.client.text;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/** The license shipped inside the game, so that it can be read offline. */
public final class LicenseText {

  private LicenseText() {}

  public static String read() {
    try (InputStream in =
        checkNotNull(LicenseText.class.getResourceAsStream("/LICENSE"), "/LICENSE")) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the license text", e);
    }
  }
}
