package micropolisj.gameplay.simulation;

/** The simulated time of a city, to read only. */
public interface SimulationTime {

  /** Counts "weeks" (actually, 1/48'ths years). */
  int getCityTime();

  /**
   * The animation frames of this city object so far. No city file and no checkpoint keeps them, so
   * they only ever grow; a run dates the moves of its player with them.
   */
  long getFrames();

  /** Animation cycle (mod 960). */
  int getAcycle();

  /** Checks whether the next animation frame collects taxes and processes the budget. */
  boolean isBudgetTime();
}
