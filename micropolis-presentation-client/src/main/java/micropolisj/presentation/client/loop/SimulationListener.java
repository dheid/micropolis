package micropolisj.presentation.client.loop;

/** What the loop tells the user interface. */
public interface SimulationListener {
  /** The budget year is over and the player has to decide about it. */
  void budgetDue();

  void stepped();

  /** Shows frame {@code step} of the screen shake; 0 is the unshaken picture. */
  void shake(int step);

  /**
   * The loop's repeating task now runs every {@code millis} milliseconds; 0 when it stopped. What
   * moves on the screen can follow its ticks instead of waking the processor with a timer.
   */
  default void tickPeriod(int millis) {
    // most listeners need no tick
  }

  /** The loop's task ran once, a step of the simulation or of the shake. */
  default void ticked() {
    // most listeners need no tick
  }
}
