package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import micropolisj.gameplay.statistics.FinancialHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TaxCollectorLoanTest {

  private final CityBudget budget = new CityBudget();
  private final CityLoan loan = new CityLoan(budget, () -> true, () -> {});
  private final TaxCollector collector = new TaxCollector(budget, loan);

  private static BudgetNumbers numbers(int roadFunded) {
    BudgetNumbers numbers = new BudgetNumbers();
    numbers.setTaxIncome(960);
    numbers.setRoadRequest(roadFunded);
    numbers.setRoadFunded(roadFunded);
    return numbers;
  }

  private void collectWeeks(int roadFunded) {
    IntStream.range(0, TaxCollector.TAXFREQ)
        .forEach(week -> collector.collectPartial(numbers(roadFunded)));
  }

  @BeforeEach
  void borrow3000() {
    loan.borrow(3_000);
  }

  @Test
  void paysTheInterestOutOfTheFundsAtTheSettlement() {
    collectWeeks(48);

    collector.collect(48);

    assertThat(budget.getTotalFunds()).isEqualTo(3_612);
  }

  @Test
  void countsTheInterestAsOperatingExpensesOfTheYear() {
    collectWeeks(48);

    FinancialHistory year = collector.collect(48);

    assertThat(year.getOperatingExpenses()).isEqualTo(348);
  }

  @Test
  void includesTheInterestInTheCashFlow() {
    collectWeeks(48);

    collector.collect(48);

    assertThat(budget.getCashFlow()).isEqualTo(612);
  }

  @Test
  void leavesTheFundsAtZeroWhenTheyCannotPayTheInterest() {
    budget.setTotalFunds(0);
    collectWeeks(4_800);

    collector.collect(48);

    assertThat(budget.getTotalFunds()).isZero();
  }

  @Test
  void addsTheUnpaidInterestToTheDebt() {
    budget.setTotalFunds(0);
    collectWeeks(4_800);

    collector.collect(48);

    assertThat(loan.getDebt()).isEqualTo(3_300);
  }
}
