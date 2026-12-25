package micropolisj.gameplay;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.economy.TaxCollector;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The time of a city and the cycles that decide what happens in which frame and step. */
@Getter
public final class SimulationClock implements SimulationTime, Checkpointed {

  private static final int ANIMATION_CYCLE = 960;
  private static final int FRAMES_PER_STEP = 2;
  private static final int CYCLE_LENGTH = 1024;
  private static final int STEPS_PER_WEEK = 16;

  /** The step of a week in which taxes are collected. */
  private static final int TAX_STEP = 10;

  /** The step of a week in which the statistics are collected and a year is closed. */
  static final int STATISTICS_STEP = 9;

  /** Counts "weeks" (actually, 1/48'ths years). */
  @Setter(AccessLevel.PACKAGE)
  private int cityTime;

  /** Animation frames since the city was made, not part of its state. */
  private long frames;

  /** Animation cycle (mod 960). */
  private int acycle;

  /** Counts simulation steps (mod 1024). */
  private int fcycle;

  /** Same as cityTime, except mod 1024. */
  private int scycle;

  /** Advances one animation frame; true if the simulation takes a step in it. */
  boolean animate() {
    frames++;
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

  /**
   * The last week whose statistics have been collected: the current one only once its step has run.
   */
  public int getLastCollectedWeek() {
    return fcycle % STEPS_PER_WEEK >= STATISTICS_STEP ? cityTime : cityTime - 1;
  }

  @Override
  public boolean isBudgetTime() {
    return cityTime != 0
        && cityTime % TaxCollector.TAXFREQ == 0
        && (fcycle + 1) % STEPS_PER_WEEK == TAX_STEP
        && (acycle + 1) % FRAMES_PER_STEP == 0;
  }

  @Override
  public void sync(StateCursor state) {
    cityTime = state.sync(cityTime);
    acycle = state.sync(acycle);
    fcycle = state.sync(fcycle);
    scycle = state.sync(scycle);
  }
}
