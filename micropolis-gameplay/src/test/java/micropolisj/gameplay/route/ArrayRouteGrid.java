package micropolisj.gameplay.route;

/** A grid written as rows of costs; a negative number is a goal with that cost. */
final class ArrayRouteGrid implements RouteGrid {

  private final int[][] rows;

  ArrayRouteGrid(int[]... rows) {
    this.rows = rows.clone();
  }

  @Override
  public int costOf(int x, int y) {
    return Math.abs(rows[y][x]);
  }

  @Override
  public boolean isGoal(int x, int y) {
    return rows[y][x] < 0;
  }
}
