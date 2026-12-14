package micropolisj.foundation.map;

import lombok.Getter;
import lombok.experimental.Accessors;

/** Footprint of a building; {@code members} are its tile numbers, row by row. */
public final class BuildingInfo {
  /** Buildings from this size on have their special tile one column or row inside of them. */
  private static final int LARGE_SIZE = 3;

  @Getter
  @Accessors(fluent = true)
  private final int width;

  @Getter
  @Accessors(fluent = true)
  private final int height;

  private final short[] memberTiles;

  public BuildingInfo(int width, int height, short... members) {
    this.width = width;
    this.height = height;
    memberTiles = members.clone();
  }

  /** Reads a size like {@code 4x4} for the building whose special tile is given. */
  static BuildingInfo parse(String size, int tileNumber) {
    String[] dimensions = size.split("x", -1);
    int width = Integer.parseInt(dimensions[0]);
    int height = Integer.parseInt(dimensions[1]);

    short[] members = new short[width * height];
    int startTile = tileNumber + origin(width) + width * origin(height);
    for (int i = 0; i < members.length; i++) {
      members[i] = (short) (startTile + i);
    }
    return new BuildingInfo(width, height, members);
  }

  private static int origin(int size) {
    return size >= LARGE_SIZE ? -1 : 0;
  }

  /** Returns the column of a member tile, relative to the special tile. */
  int offsetX(int index) {
    return origin(width) + index % width;
  }

  /** Returns the row of a member tile, relative to the special tile. */
  int offsetY(int index) {
    return origin(height) + index / width;
  }

  public short[] members() {
    return memberTiles.clone();
  }

  /** Returns the number of member tiles. */
  public int memberCount() {
    return memberTiles.length;
  }

  /** Returns one member tile without copying the array, for the simulation loop. */
  public short member(int index) {
    return memberTiles[index];
  }
}
