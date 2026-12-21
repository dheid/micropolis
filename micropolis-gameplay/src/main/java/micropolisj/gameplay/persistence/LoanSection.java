package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.ByteBuffer;
import micropolisj.gameplay.economy.LoanBalance;

/**
 * The section of a city file that keeps the loan of the modern mode: the debt and the interest of
 * the running year. A city without a loan writes none, so that its file keeps the bytes it always
 * had, a classic city's included.
 */
final class LoanSection {

  private static final int TAG = ByteBuffer.wrap("LOAN".getBytes(US_ASCII)).getInt();

  /** The debt and the accrued interest. */
  private static final int LENGTH = 2 * Integer.BYTES;

  private LoanSection() {}

  static boolean hasTag(int tag) {
    return tag == TAG;
  }

  static void write(DataOutput out, CityRecord city) throws IOException {
    LoanBalance loan = city.loan();
    if (loan.isNone()) {
      return;
    }
    out.writeInt(TAG);
    out.writeInt(LENGTH);
    out.writeInt(loan.debt());
    out.writeInt(loan.accruedInterest());
  }

  /** Reads the loan and skips the values that a newer game may have appended. */
  static CityRecord read(DataInputStream in, int length, CityRecord city) throws IOException {
    if (length < LENGTH) {
      throw new CityFileFormatException("The loan section of the city file is too short");
    }
    LoanBalance loan = new LoanBalance(in.readInt(), in.readInt());
    in.skipNBytes(length - LENGTH);
    return city.withLoan(loan);
  }
}
