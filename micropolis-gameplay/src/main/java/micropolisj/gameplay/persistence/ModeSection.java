package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.ByteBuffer;
import micropolisj.gameplay.setting.GameMode;

/** The section of a city file that keeps the mode of the game; a classic city writes none. */
final class ModeSection {

  private static final int TAG = ByteBuffer.wrap("MODE".getBytes(US_ASCII)).getInt();

  /** The value of the section: the code of the mode, which newer games may extend. */
  private static final int LENGTH = Integer.BYTES;

  private ModeSection() {}

  static boolean hasTag(int tag) {
    return tag == TAG;
  }

  static void write(DataOutput out, GameMode mode) throws IOException {
    if (mode != GameMode.CLASSIC) {
      out.writeInt(TAG);
      out.writeInt(LENGTH);
      out.writeInt(mode.getCode());
    }
  }

  /** Reads the mode and skips the values that a newer game may have appended. */
  static GameMode read(DataInputStream in, int length) throws IOException {
    if (length < LENGTH) {
      throw new CityFileFormatException("The mode section of the city file is too short");
    }
    GameMode mode = GameMode.ofCode(in.readInt());
    in.skipNBytes(length - LENGTH);
    return mode;
  }
}
