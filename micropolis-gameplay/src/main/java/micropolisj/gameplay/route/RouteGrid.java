package micropolisj.gameplay.route;

/** The cells a {@link RouteSearch} walks over. */
public interface RouteGrid {

  /** The cost of entering the cell, or 0 when it is not passable. */
  int costOf(int x, int y);

  /** Whether a route may end in this cell. */
  boolean isGoal(int x, int y);
}
