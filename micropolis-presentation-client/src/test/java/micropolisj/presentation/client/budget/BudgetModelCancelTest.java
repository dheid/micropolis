package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class BudgetModelCancelTest {
  private final RecordingBudget budget = new RecordingBudget();

  private BudgetModel model() {
    return new BudgetModel(
        budget, budget::forecast, new City(new Random(1)).getSettings()::getOptions);
  }

  @Test
  void cancelTakesBackTheChosenTaxRate() {
    BudgetModel model = model();
    model.chooseTaxRate(12);

    model.cancel();

    assertThat(budget.getCityTax()).isEqualTo(7);
  }

  @Test
  void cancelTakesBackTheChosenFundingExactly() {
    budget.fundRoads(0.456);
    BudgetModel model = model();
    model.fundRoads(10);

    model.cancel();

    assertThat(budget.getRoadPercent()).isEqualTo(0.456);
  }

  @Test
  void resetShowsTheOriginalTaxRateAgain() {
    BudgetModel model = model();
    model.chooseTaxRate(12);

    model.reset();

    assertThat(model.getTaxRate()).isEqualTo(7);
  }

  @Test
  void resetKeepsTheFundingOfTheCityExact() {
    budget.fundRoads(0.456);
    BudgetModel model = model();
    model.fundRoads(10);

    model.reset();

    assertThat(budget.getRoadPercent()).isEqualTo(0.456);
  }
}
