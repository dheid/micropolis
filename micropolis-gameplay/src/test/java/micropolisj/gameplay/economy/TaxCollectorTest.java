package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.statistics.FinancialHistory;
import org.junit.jupiter.api.Test;

class TaxCollectorTest {

  private final CityBudget budget = new CityBudget();
  private final CityLoan loan = new CityLoan(budget, () -> true, () -> {});
  private final TaxCollector collector = new TaxCollector(budget, loan);

  private static BudgetNumbers numbers() {
    BudgetNumbers numbers = new BudgetNumbers();
    numbers.setTaxRate(9);
    numbers.setTaxIncome(960);
    numbers.setRoadRequest(96);
    numbers.setRoadFunded(48);
    return numbers;
  }

  @Test
  void savesUpTheIncomeAndTheExpensesOfAWeek() {
    collector.collectPartial(numbers());

    assertThat(budget)
        .extracting(CityBudget::getTaxFund, CityBudget::getRoadFundEscrow)
        .containsExactly(960, -48);
  }

  @Test
  void remembersHowWellTheServicesAreFunded() {
    collector.collectPartial(numbers());

    assertThat(budget)
        .extracting(
            CityBudget::getTaxEffect,
            CityBudget::getRoadEffect,
            CityBudget::getPoliceEffect,
            CityBudget::getFireEffect)
        .containsExactly(9, 16, 1000, 1000);
  }

  @Test
  void paysOutTheYearIntoTheFunds() {
    budget.setTotalFunds(100);
    collector.collectPartial(numbers());
    collector.collect(48);

    assertThat(budget)
        .extracting(CityBudget::getTotalFunds, CityBudget::getCashFlow, CityBudget::getTaxFund)
        .containsExactly(119, 19, 0);
  }

  @Test
  void writesTheYearIntoTheFinancialHistory() {
    collector.collectPartial(numbers());

    FinancialHistory year = collector.collect(48);

    assertThat(year)
        .extracting(
            FinancialHistory::getCityTime,
            FinancialHistory::getTaxIncome,
            FinancialHistory::getOperatingExpenses,
            FinancialHistory::getTotalFunds)
        .containsExactly(48, 20, 1, 19);
  }

  private static BudgetNumbers costlyNumbers() {
    BudgetNumbers numbers = numbers();
    numbers.setRoadFunded(4800);
    return numbers;
  }

  @Test
  void neverTakesMoreThanTheCityHas() {
    budget.setTotalFunds(10);
    collector.collectPartial(costlyNumbers());

    collector.collect(48);

    assertThat(budget.getTotalFunds()).isZero();
  }

  @Test
  void recordsOnlyTheExpensesThatWerePaid() {
    budget.setTotalFunds(10);
    collector.collectPartial(costlyNumbers());

    FinancialHistory year = collector.collect(48);

    assertThat(year.getOperatingExpenses()).isEqualTo(30);
  }
}
