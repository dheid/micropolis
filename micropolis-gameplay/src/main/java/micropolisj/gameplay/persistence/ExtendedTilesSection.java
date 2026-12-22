package micropolisj.gameplay.persistence;

import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.PWRBIT;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

/**
 * The section {@code XTIL}, which keeps the tile numbers that the classic layout cannot hold: a
 * count and for each such cell its index in the order of the map data and its number. The classic
 * layout holds a stand-in for these cells, which older games load.
 */
final class ExtendedTilesSection {

  private static final int TAG = 0x5854494C; // "XTIL"

  /** The cells of the map, which the file format depends on ({@code CityMap}). */
  private static final int CELLS = 120 * 100;

  private static final int ENTRY_LENGTH = 2 * Short.BYTES;

  private ExtendedTilesSection() {}

  static boolean hasTag(int tag) {
    return tag == TAG;
  }

  /** Writes the section, or nothing if the classic layout holds every number of the map. */
  static void write(DataOutputStream out, char[]... map) throws IOException {
    List<ExtendedTile> tiles = tilesOf(map);
    if (tiles.isEmpty()) {
      return;
    }
    out.writeInt(TAG);
    out.writeInt(Integer.BYTES + tiles.size() * ENTRY_LENGTH);
    out.writeInt(tiles.size());
    for (ExtendedTile tile : tiles) {
      out.writeShort(tile.index());
      out.writeShort(tile.number());
    }
  }

  private static List<ExtendedTile> tilesOf(char[]... map) {
    List<ExtendedTile> tiles = new ArrayList<>();
    int width = map.length == 0 ? 0 : map[0].length;
    for (int x = 0; x < width; x++) {
      for (int y = 0; y < map.length; y++) {
        int number = map[y][x] & NUMBER_MASK;
        if (number > LOMASK) {
          add(tiles, x * map.length + y, number);
        }
      }
    }
    return tiles;
  }

  private static void add(List<ExtendedTile> tiles, int index, int number) {
    tiles.add(new ExtendedTile(index, number));
  }

  /**
   * Reads the section and returns the entries that lie on the map and name a tile of the modern
   * mode that this game knows; the other cells keep their stand-ins.
   *
   * @throws CityFileFormatException if the length does not fit the count of entries
   */
  static List<ExtendedTile> read(DataInputStream in, int length, IntPredicate knownTile)
      throws IOException {
    if (length < Integer.BYTES) {
      throw new CityFileFormatException("The tile section of the city file is too short");
    }
    int count = in.readInt();
    if (count < 0 || count > CELLS || length != Integer.BYTES + count * ENTRY_LENGTH) {
      throw new CityFileFormatException(
          "The length of the tile section of the city file does not fit its entries");
    }
    List<ExtendedTile> tiles = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      int index = in.readUnsignedShort();
      int number = in.readUnsignedShort();
      if (isAccepted(index, number, knownTile)) {
        add(tiles, index, number);
      }
    }
    return tiles;
  }

  private static boolean isAccepted(int index, int number, IntPredicate knownTile) {
    return index < CELLS && number > LOMASK && number <= NUMBER_MASK && knownTile.test(number);
  }

  /** Puts the numbers into their cells, which keep the power of their stand-ins. */
  static void apply(List<ExtendedTile> tiles, char[]... map) {
    for (ExtendedTile tile : tiles) {
      int height = map.length;
      if (height > 0 && tile.index() < height * map[0].length) {
        int x = tile.index() / height;
        int y = tile.index() % height;
        map[y][x] = (char) (tile.number() | (map[y][x] & PWRBIT));
      }
    }
  }
}
