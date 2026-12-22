package micropolisj.gameplay.persistence;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.foundation.map.Tiles;
import micropolisj.gameplay.statistics.History;

/**
 * Reads and writes whole city files: the history, the values of the city, its map and the format
 * version, in the layout of {@code docs/SAVE_FORMAT.md}. Loaded files are untrusted, so what is
 * read is made safe for the simulation; written files replace an existing one atomically.
 */
public final class CityFile {

  private CityFile() {}

  /**
   * Reads a city file into the map and the history and returns the other values of the city.
   *
   * @throws NewerCityFileException if a newer game wrote the file in a format this one cannot read
   * @throws CityFileFormatException if the file is not a city file
   * @throws IOException if the file cannot be read
   */
  public static CityRecord read(Path file, char[][] map, History history) throws IOException {
    try (InputStream in = Files.newInputStream(file)) {
      return read(in, map, history);
    }
  }

  /**
   * Reads a city file from a stream, for platforms that hand out no paths. Reads at most the size
   * of the largest city file; the caller closes the stream. Otherwise like {@link #read(Path,
   * char[][], History)}.
   */
  public static CityRecord read(InputStream source, char[][] map, History history)
      throws IOException {
    CityFileContent content = CityFileBytes.read(source);
    try (DataInputStream in = new DataInputStream(content.city())) {
      CityFileCodec.readHistory(history, in);
      CityRecord city = CityFileCodec.readRecord(in);
      CityFileCodec.readMap(map, in);
      CityRecord withSections =
          CityFileSections.read(in, city, history, map, number -> Tiles.get(number) != null);
      MapSanitizer.sanitize(map);
      return RecordSanitizer.sanitize(withSections).withFileHeader(content.header());
    }
  }

  /**
   * Writes a city file; a failure leaves an existing file as it was. A city with the header of a
   * classic edition is written for that edition: the header and the classic layout, no sections.
   */
  public static void write(
      Path file, CityRecord city, History history, char[][] map, Dozeable dozeable)
      throws IOException {
    AtomicFile.write(file, out -> writeTo(out, city, history, map, dozeable));
  }

  /** The bytes of the city file, as {@link #write} stores them. */
  public static byte[] toBytes(CityRecord city, History history, char[][] map, Dozeable dozeable) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try {
      writeTo(bytes, city, history, map, dozeable);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write the city to memory", e);
    }
    return bytes.toByteArray();
  }

  private static void writeTo(
      OutputStream target, CityRecord city, History history, char[][] map, Dozeable dozeable)
      throws IOException {
    DataOutputStream out = new DataOutputStream(target);
    city.fileHeader().copyTo(out);
    CityFileCodec.writeHistory(history, out);
    CityFileCodec.writeRecord(city, out);
    CityFileCodec.writeMap(map, dozeable, out);
    if (!city.fileHeader().isPresent()) {
      CityFileSections.write(out, city, history, map);
    }
    out.flush();
  }
}
