package micropolisj.gameplay.route;

/**
 * A lower bound of the cost still ahead of each cell of a {@link RouteSearch}, not counting the
 * cell itself. It has to be consistent: at most the cost of entering a neighbor plus the bound of
 * that neighbor, and at a goal at most the cost of the walk from it.
 */
@FunctionalInterface
interface RemainingCosts {

  /** The bound of a cell from which no goal can be reached. */
  int UNREACHABLE = Integer.MAX_VALUE;

  /** No knowledge of the goals: every cell may be beside one. */
  RemainingCosts NONE = cell -> 0;

  /** The bound of the cell {@code y * width + x}. */
  int costFrom(int cell);
}
