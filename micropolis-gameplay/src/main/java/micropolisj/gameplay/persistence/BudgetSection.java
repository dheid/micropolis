package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.ByteBuffer;
import micropolisj.gameplay.economy.TaxYear;

/** The section {@code BDGT}, which keeps the running tax year of the budget. */
final class BudgetSection {

  /** The tag of the section, read as one int. */
  private static final int TAG = ByteBuffer.wrap("BDGT".getBytes(US_ASCII)).getInt();

  /** The values of the section: nine ints, which newer games may extend. */
  private static final int LENGTH = 9 * Integer.BYTES;

  private BudgetSection() {}

  static boolean hasTag(int tag) {
    return tag == TAG;
  }

  static void write(DataOutput out, TaxYear year) throws IOException {
    out.writeInt(TAG);
    out.writeInt(LENGTH);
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

  /** Reads the section and skips the values that a newer game may have appended. */
  static TaxYear read(DataInputStream in, int length) throws IOException {
    if (length < LENGTH) {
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
    in.skipNBytes(length - LENGTH);
    return year;
  }
}
