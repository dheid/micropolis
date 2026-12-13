package micropolisj.playtest;

import java.util.List;
import java.util.function.LongSupplier;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.Micropolis;

/**
 * Looks for suspicious states of the played city, so that the tester need not. Only the time of the
 * computer tells how long a step took; it never reaches the city.
 */
@RequiredArgsConstructor
final class Inspector {

  @Getter(AccessLevel.PACKAGE)
  private final Findings findings;

  private final LongSupplier nanos;
  private final ChangeWatch changes = new ChangeWatch();

  /** The map is large, so that a tester may ask to check it less often; a command always does. */
  private final int stepsPerMapCheck;

  private int stepsSinceMapCheck;

  /** An inspector that checks everything after every step. */
  Inspector(Findings findings, LongSupplier nanos) {
    this(findings, nanos, 1);
  }

  /** The time of the computer, to measure steps with. */
  long nanoTime() {
    return nanos.getAsLong();
  }

  /** Remembers the city before steps, to compare the next one with. */
  void startSteps(Micropolis city) {
    changes.start(city.getBudget().getTotalFunds(), city.getCityPopulation());
  }

  /** Checks the city after a step that took the given time. */
  void stepped(Micropolis city, long duration) {
    report(
        changes.stepped(city.getBudget().getTotalFunds(), city.getCityPopulation(), duration),
        city);
    stepsSinceMapCheck++;
    if (stepsSinceMapCheck == stepsPerMapCheck) {
      inspect(city);
    } else {
      report(CityChecks.inspect(city), city);
    }
  }

  void inspect(Micropolis city) {
    stepsSinceMapCheck = 0;
    report(MapChecks.inspect(city), city);
    report(CityChecks.inspect(city), city);
  }

  void inspectSaveAndLoad(Micropolis city) {
    report(SaveLoadCheck.inspect(city), city);
  }

  private void report(List<Observation> seen, Micropolis city) {
    for (Observation observation : seen) {
      findings.report(observation, city.getCityTime());
    }
  }
}
