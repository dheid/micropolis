package micropolisj.engine;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/** The time of a city and the cycles that decide what happens in which frame and step. */
@Getter(AccessLevel.PACKAGE)
final class SimulationClock {

  private static final int ANIMATION_CYCLE = 960;
  private static final int FRAMES_PER_STEP = 2;
  private static final int CYCLE_LENGTH = 1024;
  private static final int STEPS_PER_WEEK = 16;

  /** The step of a week in which taxes are collected. */
  private static final int TAX_STEP = 10;

  /** Counts "weeks" (actually, 1/48'ths years). */
  @Setter(AccessLevel.PACKAGE)
  private int cityTime;

  /** Animation cycle (mod 960). */
  private int acycle;

  /** Counts simulation steps (mod 1024). */
  private int fcycle;

  /** Same as cityTime, except mod 1024. */
  private int scycle;

  /** Advances one animation frame; true if the simulation takes a step in it. */
  boolean animate() {
    acycle = (acycle + 1) % ANIMATION_CYCLE;
    return acycle % FRAMES_PER_STEP == 0;
  }

  /** Advances one simulation step and returns its number within the week. */
  int step() {
    fcycle = (fcycle + 1) % CYCLE_LENGTH;
    return fcycle % STEPS_PER_WEEK;
  }

  void beginWeek() {
    scycle = (scycle + 1) % CYCLE_LENGTH;
    cityTime++;
  }

  /** Checks whether the next animation frame collects the taxes. */
  boolean isBudgetTime(int taxFrequency) {
    return cityTime != 0
        && cityTime % taxFrequency == 0
        && (fcycle + 1) % STEPS_PER_WEEK == TAX_STEP
        && (acycle + 1) % FRAMES_PER_STEP == 0;
  }
}
