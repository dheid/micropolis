package micropolisj.gameplay.persistence;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import micropolisj.gameplay.statistics.Chronicle;
import micropolisj.gameplay.statistics.ChronicleContent;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.gameplay.statistics.ChronicleEvent;

/**
 * The section {@code CHRN}, which keeps the chronicle of a city: a bit per unique moment that
 * happened before the chronicle was kept, one for a budget in deficit, the number of entries and
 * for each the code of its kind and the city time.
 */
final class ChronicleSection {

  private static final int TAG = 0x4348524E; // "CHRN"

  /** The bit of the flags that says the budget lost money. */
  private static final int DEFICIT_BIT = 1 << 31;

  private static final int HEAD_LENGTH = Integer.BYTES + Short.BYTES;

  private static final int ENTRY_LENGTH = Byte.BYTES + Integer.BYTES;

  private static final int SECTION_HEAD_LENGTH = 2 * Integer.BYTES;

  /** The shortest length that releases without sections take for a classic file with a header. */
  private static final int SHORTEST_HEADER_FILE_LENGTH =
      CityFileBytes.CITY_LENGTH + ClassicHeader.LENGTH;

  private ChronicleSection() {}

  static boolean hasTag(int tag) {
    return tag == TAG;
  }

  /**
   * Writes the section, which has to be the last one: it is padded where the file would otherwise
   * have a length that older releases mistake for a city with a header.
   */
  static void write(DataOutputStream out, ChronicleContent chronicle) throws IOException {
    List<ChronicleEntry> entries = chronicle.entries();
    int length = HEAD_LENGTH + entries.size() * ENTRY_LENGTH;
    int fileLength = out.size() + SECTION_HEAD_LENGTH + length;
    int padding = 0;
    if (fileLength >= SHORTEST_HEADER_FILE_LENGTH
        && fileLength <= CityFileBytes.MAX_HEADER_FILE_LENGTH) {
      padding = CityFileBytes.MAX_HEADER_FILE_LENGTH + 1 - fileLength;
    }
    out.writeInt(TAG);
    out.writeInt(length + padding);
    out.writeInt(flags(chronicle));
    out.writeShort(entries.size());
    for (ChronicleEntry entry : entries) {
      out.writeByte(entry.event().getCode());
      out.writeInt(entry.cityTime());
    }
    out.write(new byte[padding]);
  }

  private static int flags(ChronicleContent chronicle) {
    int flags = chronicle.inDeficit() ? DEFICIT_BIT : 0;
    for (ChronicleEvent event : chronicle.past()) {
      flags |= 1 << event.getCode();
    }
    return flags;
  }

  /**
   * Reads the section and skips what follows its entries. Moments of kinds that only a newer game
   * knows are left out.
   *
   * @throws CityFileFormatException if the section is damaged or holds too many entries
   */
  static ChronicleContent read(DataInputStream in, int length) throws IOException {
    requireLength(length, HEAD_LENGTH);
    int flags = in.readInt();
    int count = in.readUnsignedShort();
    if (count > Chronicle.MAX_ENTRIES) {
      throw new CityFileFormatException("The chronicle of the city file has too many entries");
    }
    int used = HEAD_LENGTH + count * ENTRY_LENGTH;
    requireLength(length, used);
    List<ChronicleEntry> entries = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      readEntry(in).ifPresent(entries::add);
    }
    in.skipNBytes(length - used);
    return new ChronicleContent(entries, past(flags), (flags & DEFICIT_BIT) != 0);
  }

  private static Optional<ChronicleEntry> readEntry(DataInputStream in) throws IOException {
    int code = in.readUnsignedByte();
    int cityTime = Math.max(0, in.readInt());
    return ChronicleEvent.ofCode(code).map(event -> new ChronicleEntry(event, cityTime));
  }

  private static Set<ChronicleEvent> past(int flags) {
    Set<ChronicleEvent> past = EnumSet.noneOf(ChronicleEvent.class);
    Arrays.stream(ChronicleEvent.values())
        .filter(event -> event.isUnique() && (flags & 1 << event.getCode()) != 0)
        .forEach(past::add);
    return past;
  }

  private static void requireLength(int length, int needed) throws CityFileFormatException {
    if (length < needed) {
      throw new CityFileFormatException("The chronicle section of the city file is too short");
    }
  }
}
