package micropolisj.engine.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Reads the bytes of a city from a file of untrusted origin and size. */
public final class CityFileBytes {
  private static final int CITY_LENGTH = 27_120;

  /** Some editions of the classic game start the file with a header. */
  private static final int HEADER_LENGTH = 128;

  /** Room for the header and for padding to a multiple of 128 bytes, as Mac file transfers add. */
  private static final int MAX_HEADER_FILE_LENGTH = 27_264;

  private CityFileBytes() {}

  /**
   * Returns the city stored in a file, without the header of the classic editions. Never reads more
   * than the largest city file, whatever the size of the file is.
   *
   * @throws CityFileFormatException if the file does not have the size of a city file
   */
  public static byte[] read(Path file) throws IOException {
    byte[] content;
    try (InputStream in = Files.newInputStream(file)) {
      content = in.readNBytes(MAX_HEADER_FILE_LENGTH + 1);
    }
    if (content.length == CITY_LENGTH) {
      return content;
    }
    if (content.length < HEADER_LENGTH + CITY_LENGTH || content.length > MAX_HEADER_FILE_LENGTH) {
      throw new CityFileFormatException("Not the size of a city file: " + file);
    }
    return Arrays.copyOfRange(content, HEADER_LENGTH, HEADER_LENGTH + CITY_LENGTH);
  }
}
