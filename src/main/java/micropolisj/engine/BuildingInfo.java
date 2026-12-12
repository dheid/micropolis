package micropolisj.engine;

/** Footprint of a building; {@code members} are its tile numbers, row by row. */
public record BuildingInfo(int width, int height, short[] members) {

  public BuildingInfo {
    members = members.clone();
  }

  @Override
  public short[] members() {
    return members.clone();
  }

  /** Returns the number of member tiles. */
  int memberCount() {
    return members.length;
  }

  /** Returns one member tile without copying the array, for the simulation loop. */
  short member(int index) {
    return members[index];
  }
}
