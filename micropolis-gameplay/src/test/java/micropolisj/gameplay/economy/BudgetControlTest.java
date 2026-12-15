package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** What the budget view changes through {@link BudgetControl}, and what the budget then holds. */
class BudgetControlTest {

  private final CityBudget budget = new CityBudget();
  private final BudgetControl control = budget;

  @Test
  void choosingTheTaxSetsTheCityTax() {
    control.chooseCityTax(12);

    assertThat(budget.getCityTax()).isEqualTo(12);
  }

  @Test
  void fundingRoadsSetsTheirShare() {
    control.fundRoads(0.5);

    assertThat(budget.getRoadPercent()).isEqualTo(0.5);
  }

  @Test
  void fundingFireStationsSetsTheirShare() {
    control.fundFireStations(0.25);

    assertThat(budget.getFirePercent()).isEqualTo(0.25);
  }

  @Test
  void fundingPoliceStationsSetsTheirShare() {
    control.fundPoliceStations(0.75);

    assertThat(budget.getPolicePercent()).isEqualTo(0.75);
  }
}
