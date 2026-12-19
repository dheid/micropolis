package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

/** The running year as the budget expects it to close, which a city shows from its first day. */
class ExpectedYearTest {
  private final City city = new City(new Random(5));
  private final int funds = city.getBudget().getTotalFunds();

  private BalanceColumn expectedYear() {
    BudgetNumbers numbers = new BudgetNumbers();
    numbers.setTaxIncome(900);
    numbers.setRoadFunded(300);
    numbers.setPoliceFunded(200);
    numbers.setFireFunded(100);
    return BalanceTable.from(city.getBudget(), numbers).years().get(0);
  }

  @Test
  void isHeadedAsExpected() {
    assertThat(expectedYear().header())
        .isEqualTo(GuiStrings.STRINGS.getString("budgetdlg.expected"));
  }

  @Test
  void opensWithTheFundsOfNow() {
    assertThat(expectedYear().cells().get(0)).isEqualTo(BalanceAmount.cash(funds));
  }

  @Test
  void collectsTheExpectedTaxes() {
    assertThat(expectedYear().cells().get(1)).isEqualTo(BalanceAmount.income(900));
  }

  @Test
  void paysTheFundedServices() {
    assertThat(expectedYear().cells().get(3)).isEqualTo(BalanceAmount.expense(600));
  }

  @Test
  void closesWithTheFundsAfterTaxesAndServices() {
    assertThat(expectedYear().cells().get(4)).isEqualTo(BalanceAmount.cash(funds + 300));
  }
}
