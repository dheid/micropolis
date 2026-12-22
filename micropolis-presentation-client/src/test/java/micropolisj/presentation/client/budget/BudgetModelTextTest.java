package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.text.GameFormats;
import org.junit.jupiter.api.Test;

class BudgetModelTextTest {
  private final RecordingBudget budget = new RecordingBudget();

  private BudgetModel model() {
    return new BudgetModel(
        budget, budget::forecast, new City(new Random(1)).getSettings()::getOptions);
  }

  @Test
  void theExpectedYearCollectsTheTaxesOfTheChosenRate() {
    BudgetModel model = model();

    model.chooseTaxRate(12);

    assertThat(model.getBalance().years().get(0).cells().get(1))
        .isEqualTo(BalanceAmount.income(1200));
  }

  @Test
  void showsTheRevenueOfTheChosenTaxRate() {
    BudgetModel model = model();

    model.chooseTaxRate(12);

    assertThat(model.getTaxRevenueText()).isEqualTo(GameFormats.funds(1200));
  }

  @Test
  void showsTheAllocationOfTheChosenFunding() {
    BudgetModel model = model();

    model.fundRoads(50);

    assertThat(model.getRoadAllocationText()).isEqualTo(GameFormats.funds(150));
  }

  @Test
  void showsTheRequestOfTheRoads() {
    assertThat(model().getRoadRequestText()).isEqualTo(GameFormats.funds(300));
  }

  @Test
  void showsTheRequestOfThePoliceStations() {
    assertThat(model().getPoliceRequestText()).isEqualTo(GameFormats.funds(200));
  }

  @Test
  void showsTheAllocationOfThePoliceStations() {
    BudgetModel model = model();

    model.fundPoliceStations(50);

    assertThat(model.getPoliceAllocationText()).isEqualTo(GameFormats.funds(100));
  }

  @Test
  void showsTheRequestOfTheFireStations() {
    assertThat(model().getFireRequestText()).isEqualTo(GameFormats.funds(100));
  }

  @Test
  void showsTheAllocationOfTheFireStations() {
    BudgetModel model = model();

    model.fundFireStations(50);

    assertThat(model.getFireAllocationText()).isEqualTo(GameFormats.funds(50));
  }
}
