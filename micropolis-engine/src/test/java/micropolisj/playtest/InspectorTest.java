package micropolisj.playtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import micropolisj.engine.Micropolis;
import org.junit.jupiter.api.Test;

class InspectorTest {

  private final Findings findings = new Findings();
  private final Inspector inspector = new Inspector(findings, () -> 0);
  private final Micropolis city = BrokenCities.empty();

  @Test
  void reportsABrokenStateWithTheTimeOfTheSimulation() {
    city.setFunds(-1);

    inspector.inspect(city);

    assertThat(findings.all())
        .extracting(Finding::check, Finding::week)
        .containsExactly(tuple(Check.FUNDS, city.getCityTime()));
  }

  @Test
  void reportsACityThatDoesNotSurviveSaving() {
    city.setFunds(-1);

    inspector.inspectSaveAndLoad(city);

    assertThat(findings.all()).extracting(Finding::check).containsExactly(Check.SAVE_AND_LOAD);
  }
}
