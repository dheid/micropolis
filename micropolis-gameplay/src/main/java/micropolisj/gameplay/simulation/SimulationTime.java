package micropolisj.gameplay.simulation;

/** The simulated time of a city, to read only. */
public interface SimulationTime {

  /** Counts "weeks" (actually, 1/48'ths years). */
  int getCityTime();

  /** Animation cycle (mod 960). */
  int getAcycle();

  /** Checks whether the next animation frame collects taxes and processes the budget. */
  boolean isBudgetTime();
}
