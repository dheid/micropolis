package micropolisj.engine.map;

import lombok.Getter;
import lombok.experimental.Accessors;

/** Footprint of a building; {@code members} are its tile numbers, row by row. */
public final class BuildingInfo {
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
