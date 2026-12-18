package micropolisj.presentation.client.budget;

import static com.google.common.base.Preconditions.checkState;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.statistics.FinancialHistory;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

class BalanceTableTest {
  private static final int ROWS = 5;

  private static City cityWithHistory() {
    City city = new City(new Random(5));
    for (int i = 0; i < 200_000 && city.getBudget().getHistory().size() < 3; i++) {
      city.getSimulation().step().animate();
    }
    checkState(city.getBudget().getHistory().size() >= 3);
    return city;
  }

  @Test
  void aCityWithoutHistoryShowsOnlyTheRowNames() {
    BudgetControl budget = new City(new Random(5)).getBudget();

    assertThat(BalanceTable.from(budget).columns()).hasSize(1);
  }

  @Test
  void theFirstColumnNamesTheRows() {
    BalanceColumn names = BalanceTable.from(cityWithHistory().getBudget()).columns().get(0);

    assertThat(names.header()).isEqualTo(GuiStrings.STRINGS.getString("budgetdlg.period_ending"));
  }

  @Test
  void theRowNamesComeInOrder() {
    BalanceColumn names = BalanceTable.from(cityWithHistory().getBudget()).columns().get(0);

    assertThat(names.cells())
        .containsExactly(
            GuiStrings.STRINGS.getString("budgetdlg.cash_begin"),
            GuiStrings.STRINGS.getString("budgetdlg.taxes_collected"),
            GuiStrings.STRINGS.getString("budgetdlg.capital_expenses"),
            GuiStrings.STRINGS.getString("budgetdlg.operating_expenses"),
            GuiStrings.STRINGS.getString("budgetdlg.cash_end"));
  }

  @Test
  void showsTheLastTwoYears() {
    assertThat(BalanceTable.from(cityWithHistory().getBudget()).columns()).hasSize(3);
  }

  @Test
  void aYearIsHeadedByTheEndOfItsPeriod() {
    BudgetControl budget = cityWithHistory().getBudget();
    FinancialHistory latest = budget.getHistory().get(0);

    assertThat(BalanceTable.from(budget).columns().get(1).header())
        .isEqualTo(GameFormats.date(latest.getCityTime() - 1));
  }

  @Test
  void aYearHoldsTheOpeningTheTaxesAndTheClosingCash() {
    BudgetControl budget = cityWithHistory().getBudget();
    FinancialHistory year = budget.getHistory().get(0);
    FinancialHistory prior = budget.getHistory().get(1);

    BalanceColumn column = BalanceTable.from(budget).columns().get(1);

    assertThat(column.cells())
        .hasSize(ROWS)
        .containsSequence(
            GameFormats.funds(prior.getTotalFunds()), GameFormats.funds(year.getTaxIncome()))
        .endsWith(GameFormats.funds(year.getTotalFunds()));
  }

  @Test
  void aYearHoldsTheOperatingExpensesBeforeTheClosingCash() {
    BudgetControl budget = cityWithHistory().getBudget();
    FinancialHistory year = budget.getHistory().get(0);

    BalanceColumn column = BalanceTable.from(budget).columns().get(1);

    assertThat(column.cells().get(ROWS - 2))
        .isEqualTo(GameFormats.funds(year.getOperatingExpenses()));
  }

  @Test
  void capitalExpensesBalanceTheYear() {
    BudgetControl budget = cityWithHistory().getBudget();
    FinancialHistory year = budget.getHistory().get(0);
    FinancialHistory prior = budget.getHistory().get(1);
    int cashFlow = year.getTotalFunds() - prior.getTotalFunds();

    assertThat(BalanceTable.from(budget).columns().get(1).cells().get(2))
        .isEqualTo(
            GameFormats.funds(-(cashFlow - year.getTaxIncome() + year.getOperatingExpenses())));
  }
}
