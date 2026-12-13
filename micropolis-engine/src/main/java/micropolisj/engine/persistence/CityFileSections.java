package micropolisj.engine.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Optional;
import micropolisj.engine.economy.TaxYear;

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

  /** The tag of the section that keeps the running tax year of the budget, read as one int. */
  private static final int BUDGET_TAG = ByteBuffer.wrap("BDGT".getBytes(US_ASCII)).getInt();

  /** The values of the budget section: nine ints, which newer games may extend. */
  private static final int BUDGET_LENGTH = 9 * Integer.BYTES;

  private CityFileSections() {}

  /** Checks whether the sections start at the given offset of the content of a file. */
  static boolean startAt(byte[] content, int offset) {
    int end = offset + SIGNATURE.length;
    return end <= content.length
        && Arrays.equals(content, offset, end, SIGNATURE, 0, SIGNATURE.length);
  }

  static void write(DataOutput out, TaxYear year) throws IOException {
    out.write(SIGNATURE);
    out.writeShort(FORMAT_VERSION);
    writeBudget(out, year);
  }

  private static void writeBudget(DataOutput out, TaxYear year) throws IOException {
    out.writeInt(BUDGET_TAG);
    out.writeInt(BUDGET_LENGTH);
    out.writeInt(year.taxFund());
    out.writeInt(year.roadFundEscrow());
    out.writeInt(year.fireFundEscrow());
    out.writeInt(year.policeFundEscrow());
    out.writeInt(year.cashFlow());
    out.writeInt(year.taxEffect());
    out.writeInt(year.roadEffect());
    out.writeInt(year.policeEffect());
    out.writeInt(year.fireEffect());
  }

  /**
   * Reads the sections that follow the classic layout, if there are any, and returns the tax year
   * they keep. Sections this game does not know are skipped: a change that older games must not
   * ignore raises the format version.
   *
   * @throws NewerCityFileException if a newer game wrote the file
   * @throws CityFileFormatException if the sections are damaged
   */
  static Optional<TaxYear> read(DataInputStream in) throws IOException {
    if (in.available() == 0) {
      return Optional.empty();
    }
    require(in, SIGNATURE.length + Short.BYTES);
    byte[] signature = new byte[SIGNATURE.length];
    in.readFully(signature);
    assert Arrays.equals(signature, SIGNATURE) : "CityFileBytes accepts sections only with it";
    int version = in.readUnsignedShort();
    if (version > FORMAT_VERSION) {
      throw new NewerCityFileException(version);
    }
    Optional<TaxYear> year = Optional.empty();
    while (in.available() > 0) {
      require(in, TAG_LENGTH + Integer.BYTES);
      int tag = in.readInt();
      int length = in.readInt();
      if (length < 0 || length > in.available()) {
        throw new CityFileFormatException("A section is longer than the file");
      }
      if (tag == BUDGET_TAG) {
        year = Optional.of(readBudget(in, length));
      } else {
        in.skipNBytes(length);
      }
    }
    return year;
  }

  /** Reads the budget section and skips the values that a newer game may have appended. */
  private static TaxYear readBudget(DataInputStream in, int length) throws IOException {
    if (length < BUDGET_LENGTH) {
      throw new CityFileFormatException("The budget section of the city file is too short");
    }
    TaxYear year =
        new TaxYear(
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt());
    in.skipNBytes(length - BUDGET_LENGTH);
    return year;
  }

  private static void require(DataInputStream in, int length) throws IOException {
    if (in.available() < length) {
      throw new CityFileFormatException("The sections of the city file are cut off");
    }
  }
}
