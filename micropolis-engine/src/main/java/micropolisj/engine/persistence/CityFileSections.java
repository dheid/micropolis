package micropolisj.engine.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;

/**
 * The part of a city file after the classic layout: a signature, the format version and sections of
 * tagged data, as {@code docs/SAVE_FORMAT.md} describes them. Files without it are classic cities
 * and load as before.
 */
final class CityFileSections {

  /** The version this game writes and the newest one it reads. */
  static final int FORMAT_VERSION = 1;

  /** The most bytes the sections may take, so that a file of untrusted size is never read whole. */
  static final int MAX_LENGTH = 65_536;

  private static final byte[] SIGNATURE = "SECTIONS".getBytes(US_ASCII);

  private static final int TAG_LENGTH = 4;

  private CityFileSections() {}

  /** Checks whether the sections start at the given offset of the content of a file. */
  static boolean startAt(byte[] content, int offset) {
    int end = offset + SIGNATURE.length;
    return end <= content.length
        && Arrays.equals(content, offset, end, SIGNATURE, 0, SIGNATURE.length);
  }

  static void write(DataOutput out) throws IOException {
    out.write(SIGNATURE);
    out.writeShort(FORMAT_VERSION);
  }

  /**
   * Reads the sections that follow the classic layout, if there are any. Sections this game does
   * not know are skipped: a change that older games must not ignore raises the format version.
   *
   * @throws NewerCityFileException if a newer game wrote the file
   * @throws CityFileFormatException if the sections are damaged
   */
  static void read(DataInputStream in) throws IOException {
    if (in.available() == 0) {
      return;
    }
    require(in, SIGNATURE.length + Short.BYTES);
    byte[] signature = new byte[SIGNATURE.length];
    in.readFully(signature);
    assert Arrays.equals(signature, SIGNATURE) : "CityFileBytes accepts sections only with it";
    int version = in.readUnsignedShort();
    if (version > FORMAT_VERSION) {
      throw new NewerCityFileException(version);
    }
    while (in.available() > 0) {
      skipSection(in);
    }
  }

  private static void skipSection(DataInputStream in) throws IOException {
    require(in, TAG_LENGTH + Integer.BYTES);
    in.skipNBytes(TAG_LENGTH);
    int length = in.readInt();
    if (length < 0 || length > in.available()) {
      throw new CityFileFormatException("A section is longer than the file");
    }
    in.skipNBytes(length);
  }

  private static void require(DataInputStream in, int length) throws IOException {
    if (in.available() < length) {
      throw new CityFileFormatException("The sections of the city file are cut off");
    }
  }
}
