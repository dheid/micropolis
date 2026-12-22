package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;

/**
 * The section {@code POWR}, which keeps the history of the power use of a city of the modern mode:
 * one unsigned byte for each of the 240 percentages of the series, the newest first.
 */
final class PowerHistorySection {

  /** The tag of the section, read as one int. */
  private static final int TAG = ByteBuffer.wrap("POWR".getBytes(US_ASCII)).getInt();

  private static final int MAX_PERCENT = 100;

  private PowerHistorySection() {}

  static boolean hasTag(int tag) {
    return tag == TAG;
  }

  /**
   * Writes the section of a modern city, unless the series is empty, so that a classic city keeps
   * its bytes.
   */
  static void write(DataOutputStream out, GameMode mode, History history) throws IOException {
    int[] power = history.getPower();
    if (mode != GameMode.MODERN || Arrays.stream(power).allMatch(value -> value == 0)) {
      return;
    }
    out.writeInt(TAG);
    out.writeInt(power.length);
    for (int value : power) {
      out.writeByte(value);
    }
  }

  /** Empties the series, for a file that has no section. */
  static void clear(History history) {
    Arrays.fill(history.getPower(), 0);
  }

  /**
   * Reads the series, clamps it to 100 percent and skips what a newer game may have appended.
   *
   * @throws CityFileFormatException if the section holds fewer values than the series
   */
  static void read(DataInputStream in, int length, History history) throws IOException {
    int[] power = history.getPower();
    if (length < power.length) {
      throw new CityFileFormatException("The power section of the city file is too short");
    }
    for (int i = 0; i < power.length; i++) {
      power[i] = Math.min(MAX_PERCENT, in.readUnsignedByte());
    }
    in.skipNBytes(length - power.length);
  }
}
