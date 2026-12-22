package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import micropolisj.gameplay.statistics.History;

/**
 * The section {@code TRAF}, which keeps the traffic history of a city: one unsigned byte for each
 * of the 240 values of the series, the oldest first. The classic layout has no room for it.
 */
final class TrafficHistorySection {

  /** The tag of the section, read as one int. */
  private static final int TAG = ByteBuffer.wrap("TRAF".getBytes(US_ASCII)).getInt();

  private TrafficHistorySection() {}

  static boolean hasTag(int tag) {
    return tag == TAG;
  }

  /** Writes the section, unless the series is empty, so that such a city keeps its bytes. */
  static void write(DataOutputStream out, History history) throws IOException {
    int[] traffic = history.getTraffic();
    if (Arrays.stream(traffic).allMatch(value -> value == 0)) {
      return;
    }
    out.writeInt(TAG);
    out.writeInt(traffic.length);
    for (int value : traffic) {
      out.writeByte(value);
    }
  }

  /** Empties the series, for a file that has no section. */
  static void clear(History history) {
    Arrays.fill(history.getTraffic(), 0);
  }

  /**
   * Reads the series and skips what a newer game may have appended.
   *
   * @throws CityFileFormatException if the section holds fewer values than the series
   */
  static void read(DataInputStream in, int length, History history) throws IOException {
    int[] traffic = history.getTraffic();
    if (length < traffic.length) {
      throw new CityFileFormatException("The traffic section of the city file is too short");
    }
    for (int i = 0; i < traffic.length; i++) {
      traffic[i] = in.readUnsignedByte();
    }
    in.skipNBytes(length - traffic.length);
  }
}
