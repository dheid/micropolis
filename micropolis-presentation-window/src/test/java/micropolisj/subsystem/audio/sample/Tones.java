package micropolisj.subsystem.audio.sample;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/** The short tones of {@code src/test/resources/music}, made by {@code generate-tones.sh} there. */
public final class Tones {

  private Tones() {}

  public static URL url(String name) {
    return checkNotNull(Tones.class.getResource("/music/" + name), name);
  }

  public static byte[] bytes(String name) throws IOException {
    try (InputStream stream = url(name).openStream()) {
      return stream.readAllBytes();
    }
  }
}
