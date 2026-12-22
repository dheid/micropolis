package micropolisj.gameplay.persistence;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import micropolisj.gameplay.statistics.History;

/**
 * The values of a city on their own, as a city file stores them: the classic block and the
 * sections, without history, map and header. For files that keep many of them.
 */
public final class CityRecordBytes {

  private CityRecordBytes() {}

  public static byte[] write(CityRecord city) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    DataOutputStream out = new DataOutputStream(bytes);
    CityFileCodec.writeRecord(city, out);
    CityFileSections.write(out, city, new History(), new char[0][0]);
    out.flush();
    return bytes.toByteArray();
  }

  /**
   * Reads values of untrusted origin and makes them safe for the simulation.
   *
   * @throws CityFileFormatException if they are damaged
   */
  public static CityRecord read(byte[] content) throws IOException {
    if (!CityFileSections.startAt(content, CityFileCodec.RECORD_LENGTH)) {
      throw new CityFileFormatException("The values of a city have no sections");
    }
    try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(content))) {
      CityRecord city =
          CityFileSections.read(
              in, CityFileCodec.readRecord(in), new History(), new char[0][0], number -> false);
      return RecordSanitizer.sanitize(city);
    }
  }
}
