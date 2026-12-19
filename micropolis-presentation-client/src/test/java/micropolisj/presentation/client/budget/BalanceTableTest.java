package micropolisj.presentation.client.budget;

import static com.google.common.base.Preconditions.checkState;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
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

  private static BalanceTable table(City city) {
    return BalanceTable.from(city.getBudget(), city.getBudgetNumbers().get());
  }

  @Test
  void aCityWithoutHistoryShowsTheExpectedYear() {
    assertThat(table(new City(new Random(5))).years()).hasSize(1);
  }

  @Test
  void theRowsAreTitledByThePeriod() {
    assertThat(table(new City(new Random(5))).title())
        .isEqualTo(GuiStrings.STRINGS.getString("budgetdlg.period_ending"));
  }

  @Test
  void theRowNamesComeInOrder() {
    assertThat(table(new City(new Random(5))).rows())
        .containsExactly(
            GuiStrings.STRINGS.getString("budgetdlg.cash_begin"),
            GuiStrings.STRINGS.getString("budgetdlg.taxes_collected"),
            GuiStrings.STRINGS.getString("budgetdlg.capital_expenses"),
            GuiStrings.STRINGS.getString("budgetdlg.operating_expenses"),
            GuiStrings.STRINGS.getString("budgetdlg.cash_end"));
  }

  @Test
  void showsTheExpectedAndTheLastTwoYears() {
    assertThat(table(cityWithHistory()).years()).hasSize(3);
  }

  @Test
  void aYearIsHeadedByTheEndOfItsPeriod() {
    City city = cityWithHistory();
    FinancialHistory latest = city.getBudget().getHistory().get(0);

    assertThat(table(city).years().get(1).header())
        .isEqualTo(GameFormats.date(latest.getCityTime() - 1));
  }

  @Test
  void aYearHoldsTheOpeningTheTaxesTheExpensesAndTheClosingCash() {
    City city = cityWithHistory();
    FinancialHistory year = city.getBudget().getHistory().get(0);
    FinancialHistory prior = city.getBudget().getHistory().get(1);

    assertThat(table(city).years().get(1).cells())
        .hasSize(ROWS)
        .startsWith(
            BalanceAmount.cash(prior.getTotalFunds()), BalanceAmount.income(year.getTaxIncome()))
        .endsWith(
            BalanceAmount.expense(year.getOperatingExpenses()),
            BalanceAmount.cash(year.getTotalFunds()));
  }

  @Test
  void capitalExpensesBalanceTheYear() {
    City city = cityWithHistory();
    FinancialHistory year = city.getBudget().getHistory().get(0);
    FinancialHistory prior = city.getBudget().getHistory().get(1);
    int cashFlow = year.getTotalFunds() - prior.getTotalFunds();

    assertThat(table(city).years().get(1).cells().get(2))
        .isEqualTo(
            BalanceAmount.expense(-(cashFlow - year.getTaxIncome() + year.getOperatingExpenses())));
  }
}
