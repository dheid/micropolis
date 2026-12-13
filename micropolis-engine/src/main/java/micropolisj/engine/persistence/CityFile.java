package micropolisj.engine.persistence;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import micropolisj.engine.statistics.History;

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
    DataInputStream in = new DataInputStream(new ByteArrayInputStream(CityFileBytes.read(file)));
    CityFileCodec.readHistory(history, in);
    CityRecord city = CityFileCodec.readRecord(in);
    CityFileCodec.readMap(map, in);
    CityRecord withSections = CityFileSections.read(in).map(city::withTaxYear).orElse(city);
    MapSanitizer.sanitize(map);
    return RecordSanitizer.sanitize(withSections);
  }

  /** Writes a city file; a failure leaves an existing file as it was. */
  public static void write(
      Path file, CityRecord city, History history, char[][] map, Dozeable dozeable)
      throws IOException {
    AtomicFile.write(file, out -> write(out, city, history, map, dozeable));
  }

  /** The bytes of the city file, as {@link #write} stores them. */
  public static byte[] toBytes(CityRecord city, History history, char[][] map, Dozeable dozeable) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try {
      write(bytes, city, history, map, dozeable);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write the city to memory", e);
    }
    return bytes.toByteArray();
  }

  private static void write(
      OutputStream target, CityRecord city, History history, char[][] map, Dozeable dozeable)
      throws IOException {
    DataOutputStream out = new DataOutputStream(target);
    CityFileCodec.writeHistory(history, out);
    CityFileCodec.writeRecord(city, out);
    CityFileCodec.writeMap(map, dozeable, out);
    CityFileSections.write(out, city.taxYear());
    out.flush();
  }
}
