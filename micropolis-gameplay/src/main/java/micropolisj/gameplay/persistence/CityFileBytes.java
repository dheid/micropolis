package micropolisj.gameplay.persistence;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Reads the bytes of a city from a file of untrusted origin and size. */
final class CityFileBytes {
  /** The length of a city in the classic layout, without the sections that may follow it. */
  static final int CITY_LENGTH = 27_120;

  /**
   * The length of a city saved by the C++ engine of the GPL release: the classic layout followed by
   * a map overlay of 24,000 bytes, which is scratch data that the simulation ignores.
   */
  private static final int OVERLAY_FILE_LENGTH = CITY_LENGTH + 24_000;

  /** Room for the header and for padding to a multiple of 128 bytes, as Mac file transfers add. */
  private static final int MAX_HEADER_FILE_LENGTH = 27_264;

  /** The classic layout followed by the longest sections. */
  private static final int MAX_FILE_LENGTH = CITY_LENGTH + CityFileSections.MAX_LENGTH;

  private CityFileBytes() {}

  /**
   * Returns the city stored in a file with the sections that follow it, and apart from it the
   * header of the classic editions, without the map overlay of the C++ engine. Never reads more
   * than the largest city file, whatever the size of the file is.
   *
   * @throws CityFileFormatException if the file does not have the size of a city file
   */
  static CityFileContent read(Path file) throws IOException {
    try (InputStream in = Files.newInputStream(file)) {
      return read(in);
    }
  }

  /**
   * Returns the city read from a stream, like {@link #read(Path)}. Never reads more than the
   * largest city file; the caller closes the stream.
   *
   * @throws CityFileFormatException if the stream does not have the size of a city file
   */
  static CityFileContent read(InputStream in) throws IOException {
    byte[] content = in.readNBytes(MAX_FILE_LENGTH + 1);
    if (content.length == CITY_LENGTH || hasSections(content)) {
      return contentOf(ClassicHeader.NONE, content);
    }
    if (content.length == OVERLAY_FILE_LENGTH) {
      return contentOf(ClassicHeader.NONE, Arrays.copyOf(content, CITY_LENGTH));
    }
    if (content.length < ClassicHeader.LENGTH + CITY_LENGTH
        || content.length > MAX_HEADER_FILE_LENGTH) {
      throw new CityFileFormatException(
          "Not the size of a city file: " + content.length + " bytes");
    }
    return contentOf(
        ClassicHeader.startOf(content),
        Arrays.copyOfRange(content, ClassicHeader.LENGTH, ClassicHeader.LENGTH + CITY_LENGTH));
  }

  private static CityFileContent contentOf(ClassicHeader header, byte[] city) {
    return new CityFileContent(header, new ByteArrayInputStream(city));
  }

  private static boolean hasSections(byte[] content) {
    return content.length <= MAX_FILE_LENGTH && CityFileSections.startAt(content, CITY_LENGTH);
  }
}
