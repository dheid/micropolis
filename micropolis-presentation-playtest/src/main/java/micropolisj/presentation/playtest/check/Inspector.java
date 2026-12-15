package micropolisj.presentation.playtest.check;

import java.util.List;
import java.util.function.LongSupplier;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Looks for suspicious states of the played city, so that the tester need not. Only the time of the
 * computer tells how long a step took; it never reaches the city.
 */
@RequiredArgsConstructor
public final class Inspector {

  @Getter private final Findings findings;

  private final LongSupplier nanos;
  private final ChangeWatch changes = new ChangeWatch();

  /** The map is large, so that a tester may ask to check it less often; a command always does. */
  private final int stepsPerMapCheck;

  private int stepsSinceMapCheck;

  /** An inspector that checks everything after every step. */
  public Inspector(Findings findings, LongSupplier nanos) {
    this(findings, nanos, 1);
  }

  /** The time of the computer, to measure steps with. */
  public long nanoTime() {
    return nanos.getAsLong();
  }

  /** Remembers the city before steps, to compare the next one with. */
  public void startSteps(InspectedCity city) {
    changes.start(city.budget().getTotalFunds(), city.population().getAsInt());
  }

  /** Checks the city after a step that took the given time. */
  public void stepped(InspectedCity city, long duration) {
    report(
        changes.stepped(city.budget().getTotalFunds(), city.population().getAsInt(), duration),
        city);
    stepsSinceMapCheck++;
    if (stepsSinceMapCheck == stepsPerMapCheck) {
      inspect(city);
    } else {
      report(CityChecks.inspect(city), city);
    }
  }

  public void inspect(InspectedCity city) {
    stepsSinceMapCheck = 0;
    report(MapChecks.inspect(city.map()), city);
    report(CityChecks.inspect(city), city);
  }

  public void inspectSaveAndLoad(InspectedCity city) {
    report(SaveLoadCheck.inspect(city), city);
  }

  private void report(List<Observation> seen, InspectedCity city) {
    for (Observation observation : seen) {
      findings.report(observation, city.time().get().getCityTime());
    }
  }
}
