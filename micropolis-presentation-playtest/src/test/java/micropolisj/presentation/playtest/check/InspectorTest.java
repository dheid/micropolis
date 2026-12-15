package micropolisj.presentation.playtest.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import micropolisj.gameplay.City;
import micropolisj.presentation.playtest.BrokenCities;
import org.junit.jupiter.api.Test;

class InspectorTest {

  /** The center of an empty residential zone. */
  private static final char EMPTY_ZONE = 244;

  private final Findings findings = new Findings();
  private final Inspector inspector = new Inspector(findings, () -> 0);
  private final City city = BrokenCities.empty();

  @Test
  void reportsABrokenStateWithTheTimeOfTheSimulation() {
    city.getBudget().setTotalFunds(-1);

    inspector.inspect(InspectedCities.from(city));

    assertThat(findings.all())
        .extracting(Finding::check, Finding::week)
        .containsExactly(tuple(Check.FUNDS, city.getSimulation().time().getCityTime()));
  }

  /** Takes steps of a city with two buildings that overlap. */
  private void stepWithOverlappingBuildings(Inspector stepped, int steps) {
    city.getCityMap().setTile(5, 5, EMPTY_ZONE);
    city.getCityMap().setTile(6, 5, EMPTY_ZONE);
    stepped.startSteps(InspectedCities.from(city));
    for (int step = 0; step < steps; step++) {
      stepped.stepped(InspectedCities.from(city), 0);
    }
  }

  private Inspector weekly() {
    return new Inspector(findings, () -> 0, 16);
  }

  @Test
  void leavesTheMapUncheckedWithinAWeek() {
    stepWithOverlappingBuildings(weekly(), 15);

    assertThat(findings.all()).isEmpty();
  }

  @Test
  void checksTheMapOnceAWeek() {
    stepWithOverlappingBuildings(weekly(), 16);

    assertThat(findings.all()).extracting(Finding::check).contains(Check.BUILDINGS);
  }

  @Test
  void checksTheMapAfterEveryStepByDefault() {
    stepWithOverlappingBuildings(inspector, 1);

    assertThat(findings.all()).extracting(Finding::check).contains(Check.BUILDINGS);
  }

  @Test
  void checksTheFundsAfterEveryStep() {
    city.getBudget().setTotalFunds(-1);
    inspector.startSteps(InspectedCities.from(city));

    inspector.stepped(InspectedCities.from(city), 0);

    assertThat(findings.all()).extracting(Finding::check).containsExactly(Check.FUNDS);
  }

  @Test
  void reportsACityThatDoesNotSurviveSaving() {
    city.getBudget().setTotalFunds(-1);

    inspector.inspectSaveAndLoad(InspectedCities.from(city));

    assertThat(findings.all()).extracting(Finding::check).containsExactly(Check.SAVE_AND_LOAD);
  }
}
