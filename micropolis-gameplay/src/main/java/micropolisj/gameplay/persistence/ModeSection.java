package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.EnumSet;
import java.util.Set;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;

/**
 * The section of a city file that keeps the mode of the game and the rules of the modern mode that
 * are on. Every city writes it, because a file without it plays in the {@link GameMode#DEFAULT}
 * mode, so that a classic city stays classic.
 */
final class ModeSection {

  private static final int TAG = ByteBuffer.wrap("MODE".getBytes(US_ASCII)).getInt();

  /** The shortest section: the code of the mode, without rules. */
  private static final int MODE_LENGTH = Integer.BYTES;

  /** The code of the mode and one bit for each rule. */
  private static final int LENGTH = MODE_LENGTH + Long.BYTES;

  private ModeSection() {}

  static boolean hasTag(int tag) {
    return tag == TAG;
  }

  static void write(DataOutput out, CityRecord city) throws IOException {
    out.writeInt(TAG);
    out.writeInt(LENGTH);
    out.writeInt(city.mode().getCode());
    out.writeLong(toBits(city.rules()));
  }

  /** Reads the mode and the rules and skips the values that a newer game may have appended. */
  static CityRecord read(DataInputStream in, int length, CityRecord city) throws IOException {
    if (length < MODE_LENGTH) {
      throw new CityFileFormatException("The mode section of the city file is too short");
    }
    GameMode mode = GameMode.ofCode(in.readInt());
    boolean hasRules = length >= LENGTH;
    long bits = hasRules ? in.readLong() : 0;
    in.skipNBytes(length - (hasRules ? LENGTH : MODE_LENGTH));
    return city.withMode(mode).withRules(ofBits(bits));
  }

  /** One bit for each of the rules, which the run of a city keeps in the same way. */
  static long toBits(Set<CityRule> rules) {
    long bits = 0;
    for (CityRule rule : rules) {
      bits |= 1L << rule.getBit();
    }
    return bits;
  }

  /** The known rules of the bits of a city file; the others are dropped. */
  static Set<CityRule> ofBits(long bits) {
    Set<CityRule> rules = EnumSet.allOf(CityRule.class);
    rules.removeIf(rule -> (bits & 1L << rule.getBit()) == 0);
    return rules;
  }
}
