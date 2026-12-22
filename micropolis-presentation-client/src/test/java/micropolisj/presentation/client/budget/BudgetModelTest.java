package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class BudgetModelTest {
  private final RecordingBudget budget = new RecordingBudget();

  private BudgetModel model() {
    return new BudgetModel(
        budget, budget::forecast, new City(new Random(1)).getSettings()::getOptions);
  }

  @Test
  void startsWithTheTaxRateOfTheForecast() {
    assertThat(model().getTaxRate()).isEqualTo(7);
  }

  @Test
  void startsWithTheFundingInWholePercent() {
    budget.fundRoads(0.456);

    assertThat(model().getRoadPercent()).isEqualTo(46);
  }

  @Test
  void showingTheBudgetDoesNotRoundTheFundingOfTheCity() {
    budget.fundRoads(0.456);

    model();

    assertThat(budget.getRoadPercent()).isEqualTo(0.456);
  }

  @Test
  void choosingTheTaxRateUpdatesTheBudget() {
    model().chooseTaxRate(12);

    assertThat(budget.getCityTax()).isEqualTo(12);
  }

  @Test
  void fundingRoadsPassesTheShareToTheBudget() {
    model().fundRoads(40);

    assertThat(budget.getRoadPercent()).isEqualTo(0.4);
  }

  @Test
  void fundingFireStationsPassesTheShareToTheBudget() {
    model().fundFireStations(30);

    assertThat(budget.getFirePercent()).isEqualTo(0.3);
  }

  @Test
  void fundingPoliceStationsPassesTheShareToTheBudget() {
    model().fundPoliceStations(20);

    assertThat(budget.getPolicePercent()).isEqualTo(0.2);
  }
}
