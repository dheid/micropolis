package micropolisj.presentation.playtest.check;

import java.util.ArrayList;
import java.util.List;

/**
 * Flags changes from one step to the next that are too large to be expected, and steps that take
 * much longer than any machine should need.
 */
final class ChangeWatch {

  private static final int MIN_FUNDS_JUMP = 10_000;
  private static final int MIN_POPULATION_JUMP = 2_000;

  /** Far above the 2 ms budget of a step, so that a busy machine stays quiet. */
  private static final long SLOW_STEP_NANOS = 500_000_000L;

  private static final long NANOS_PER_MILLI = 1_000_000L;

  private int funds;
  private int population;

  /** Remembers the city before steps, because the player may have changed it since the last one. */
  void start(int currentFunds, int currentPopulation) {
    funds = currentFunds;
    population = currentPopulation;
  }

  List<Observation> stepped(int newFunds, int newPopulation, long nanos) {
    List<Observation> seen = new ArrayList<>();
    compare(Check.FUNDS_JUMP, funds, newFunds, MIN_FUNDS_JUMP, seen);
    compare(Check.POPULATION_JUMP, population, newPopulation, MIN_POPULATION_JUMP, seen);
    if (nanos > SLOW_STEP_NANOS) {
      seen.add(
          Observation.ofCity(
              Check.SLOW_STEP, "SLOW_STEP", "a step took " + nanos / NANOS_PER_MILLI + " ms"));
    }
    start(newFunds, newPopulation);
    return seen;
  }

  /** A jump is large in itself and more than half of what there was. */
  private static void compare(
      Check check, int before, int after, int minimum, List<Observation> seen) {
    long change = (long) after - before;
    if (Math.abs(change) >= minimum && Math.abs(change) > before / 2) {
      seen.add(
          Observation.ofCity(check, change > 0 ? "RISE" : "DROP", before + " became " + after));
    }
  }
}
