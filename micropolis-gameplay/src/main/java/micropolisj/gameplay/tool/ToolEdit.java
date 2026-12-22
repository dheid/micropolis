package micropolisj.gameplay.tool;

import micropolisj.foundation.map.CityRect;

/**
 * One stroke as the history keeps it: the tiles of its area before and after, and what it cost. It
 * is created before the stroke is applied and completed afterwards.
 */
final class ToolEdit {
  private final int left;
  private final int top;
  private final char[][] before;
  private final int fundsBefore;
  private char[][] after;
  private int cost;

  /** Remembers the tiles of the area and the funds before the stroke changes them. */
  ToolEdit(ToolTarget target, CityRect area) {
    left = area.getX();
    top = area.getY();
    before = new char[area.getHeight()][area.getWidth()];
    read(before, target);
    fundsBefore = target.getTotalFunds();
    after = before;
  }

  /** Remembers the tiles and the cost after the stroke was applied. */
  void complete(ToolTarget target) {
    after = new char[before.length][before[0].length];
    read(after, target);
    cost = fundsBefore - target.getTotalFunds();
  }

  /** Puts the tiles back as they were before the stroke and refunds its cost. */
  void undo(ToolTarget target) {
    restore(before, target);
    target.spend(-cost);
  }

  /**
   * Applies the stroke again, if the city can pay for it.
   *
   * @return whether it could
   */
  boolean redo(ToolTarget target) {
    if (target.getTotalFunds() < cost) {
      return false;
    }
    restore(after, target);
    target.spend(cost);
    return true;
  }

  private void read(char[][] tiles, ToolTarget target) {
    for (int y = 0; y < tiles.length; y++) {
      for (int x = 0; x < tiles[y].length; x++) {
        tiles[y][x] = target.getTile(left + x, top + y);
      }
    }
  }

  private void restore(char[][] tiles, ToolTarget target) {
    boolean gridTouched = false;
    for (int y = 0; y < tiles.length; y++) {
      for (int x = 0; x < tiles[y].length; x++) {
        gridTouched |= GridTiles.touchesGrid(target.getTile(left + x, top + y), tiles[y][x]);
        target.setTile(left + x, top + y, tiles[y][x]);
      }
    }
    if (gridTouched) {
      target.gridChanged();
    }
  }
}
