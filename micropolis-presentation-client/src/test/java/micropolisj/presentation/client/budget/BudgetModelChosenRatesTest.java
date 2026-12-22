package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

/** The model shows the rates the player chose, because a front end without entries reads them. */
class BudgetModelChosenRatesTest {
  private final RecordingBudget budget = new RecordingBudget();
  private final BudgetModel model =
      new BudgetModel(budget, budget::forecast, new City(new Random(1)).getSettings()::getOptions);

  @Test
  void showsTheChosenTaxRate() {
    model.chooseTaxRate(12);

    assertThat(model.getTaxRate()).isEqualTo(12);
  }

  @Test
  void showsTheChosenRoadFunding() {
    model.fundRoads(40);

    assertThat(model.getRoadPercent()).isEqualTo(40);
  }

  @Test
  void showsTheChosenPoliceFunding() {
    model.fundPoliceStations(20);

    assertThat(model.getPolicePercent()).isEqualTo(20);
  }

  @Test
  void showsTheChosenFireFunding() {
    model.fundFireStations(30);

    assertThat(model.getFirePercent()).isEqualTo(30);
  }

  @Test
  void resetShowsTheOriginalRatesAgain() {
    model.fundRoads(10);

    model.reset();

    assertThat(model.getRoadPercent()).isEqualTo(100);
  }

  @Test
  void cancelKeepsTheShownRatesUntilReset() {
    model.fundRoads(10);

    model.cancel();

    assertThat(model.getRoadPercent()).isEqualTo(10);
  }
}
