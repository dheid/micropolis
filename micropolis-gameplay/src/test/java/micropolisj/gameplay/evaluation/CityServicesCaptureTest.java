package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.economy.CityBudget;
import org.junit.jupiter.api.Test;

class CityServicesCaptureTest {

  @Test
  void readsTheTaxRateTheWorkplacesAndTheHomes() {
    Census census = new Census();
    census.add(CensusCounter.RESIDENTIAL_ZONE, 5);
    census.add(CensusCounter.COMMERCIAL_ZONE, 3);
    census.add(CensusCounter.INDUSTRIAL_ZONE, 4);
    CityBudget budget = new CityBudget();
    budget.setCityTax(9);

    CityServices services =
        CityServices.capture(
            new CityReadings(
                census, new FlatAverages(), new Demand(), budget, () -> 0, () -> 0, rule -> false));

    assertThat(services)
        .extracting(CityServices::taxRate, CityServices::workplaces, CityServices::residentialZones)
        .containsExactly(9, 7, 5);
  }
}
