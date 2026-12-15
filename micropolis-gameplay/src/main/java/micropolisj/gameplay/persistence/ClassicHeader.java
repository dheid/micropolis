package micropolisj.gameplay.persistence;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

/**
 * The 128 bytes that some editions of the classic game write in front of a city. Their content is
 * unknown to this game, which keeps them so that the edition can read the saved city again.
 */
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class ClassicHeader {
  static final int LENGTH = 128;

  /** The header of a city that has none. */
  public static final ClassicHeader NONE = new ClassicHeader(new byte[0]);

  private final byte[] bytes;

  /** The header at the start of the content of a file. */
  static ClassicHeader startOf(byte[] content) {
    return new ClassicHeader(Arrays.copyOf(content, LENGTH));
  }

  boolean isPresent() {
    return bytes.length > 0;
  }

  void copyTo(OutputStream out) throws IOException {
    out.write(bytes);
  }
}
