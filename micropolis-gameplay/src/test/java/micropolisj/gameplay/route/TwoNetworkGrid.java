package micropolisj.gameplay.route;

import lombok.RequiredArgsConstructor;

/**
 * A row of cells of two networks that a route cannot change between: {@code a} and {@code b} are a
 * cell of one network, {@code +} a crossing whose first way is of {@code a} and second of {@code
 * b}, {@code A} and {@code B} goals.
 */
@RequiredArgsConstructor
final class TwoNetworkGrid implements RouteGrid {

  private static final int COST = 10;
  private static final int SECOND_COST = 5;

  private final String row;

  @Override
  public int costOf(int x, int y) {
    return COST;
  }

  @Override
  public boolean isGoal(int x, int y) {
    return Character.isUpperCase(row.charAt(x));
  }

  @Override
  public boolean canStep(int from, int to) {
    return networkOf(from) == networkOf(to);
  }

  @Override
  public boolean isCrossing(int x, int y) {
    return row.charAt(x) == '+';
  }

  @Override
  public int secondCostOf(int x, int y) {
    return SECOND_COST;
  }

  private char networkOf(int node) {
    if (node >= row.length()) {
      return 'b';
    }
    char cell = row.charAt(node);
    return cell == '+' ? 'a' : Character.toLowerCase(cell);
  }
}
