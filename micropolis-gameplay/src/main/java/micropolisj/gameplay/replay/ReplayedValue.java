package micropolisj.gameplay.replay;

/**
 * A result that the run reached, as the game would have entered it in its list.
 *
 * @param value the weeks or the points
 * @param aided whether the run had used an aid by then, which decides the list it counts on
 */
public record ReplayedValue(int value, boolean aided) {}
