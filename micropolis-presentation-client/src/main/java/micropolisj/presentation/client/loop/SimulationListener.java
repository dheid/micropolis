package micropolisj.presentation.client.loop;

/** What the loop tells the user interface. */
public interface SimulationListener {
  /** The budget year is over and the player has to decide about it. */
  void budgetDue();

  void stepped();

  /** Shows frame {@code step} of the screen shake; 0 is the unshaken picture. */
  void shake(int step);
}
