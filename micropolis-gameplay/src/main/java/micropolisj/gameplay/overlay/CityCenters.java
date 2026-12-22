package micropolisj.gameplay.overlay;

import lombok.Getter;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * What decides which places count as central beside the center of mass of the city: how far that
 * center can be trusted and the city halls with power that the map scan found (#397). A checkpoint
 * keeps the two apart, because the trust came with an earlier layout.
 */
public final class CityCenters implements Checkpointed {

  @Getter private final CityCenterTrust trust = new CityCenterTrust();

  /** The halls; a hall has no strength, so each is added with 0. */
  private final StationList halls = new StationList();

  /** Takes a city hall with power, which the next scans count as a center of the city. */
  public void addHall(int xpos, int ypos) {
    halls.add(xpos, ypos, 0);
  }

  void clearHalls() {
    halls.clear();
  }

  /**
   * The distance of a block to the nearest center, both in units of two tiles and measured along
   * the grid.
   *
   * @param centerDistance the distance to the center of mass, which a hall may undercut
   */
  int distance(int column, int row, int centerDistance) {
    int distance = centerDistance;
    for (int hall = 0; hall < halls.getSize(); hall++) {
      distance =
          Math.min(
              distance,
              Math.abs(column - halls.getColumn(hall) / 2)
                  + Math.abs(row - halls.getRow(hall) / 2));
    }
    return distance;
  }

  @Override
  public void sync(StateCursor state) {
    halls.sync(state);
  }
}
