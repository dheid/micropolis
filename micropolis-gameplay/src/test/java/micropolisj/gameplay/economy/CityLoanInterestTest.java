package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class CityLoanInterestTest {

  private final CityBudget budget = new CityBudget();
  private final CityLoan loan = new CityLoan(budget, () -> true, () -> {});

  private void weeks(int count) {
    IntStream.range(0, count).forEach(week -> loan.accrueWeek());
  }

  @Test
  void aDebtOfAWholeYearCostsTheYearlyRate() {
    loan.borrow(3_000);
    weeks(TaxCollector.TAXFREQ);

    assertThat(loan.chargeInterest(10_000)).isEqualTo(300);
  }

  @Test
  void aDebtOfHalfAYearCostsHalf() {
    loan.borrow(3_000);
    weeks(TaxCollector.TAXFREQ / 2);

    assertThat(loan.chargeInterest(10_000)).isEqualTo(150);
  }

  @Test
  void showsTheInterestThatAccruedSoFar() {
    loan.borrow(3_000);
    weeks(TaxCollector.TAXFREQ / 2);

    assertThat(loan.getInterestDue()).isEqualTo(150);
  }

  @Test
  void startsTheNextYearWithoutInterest() {
    loan.borrow(3_000);
    weeks(TaxCollector.TAXFREQ);
    loan.chargeInterest(10_000);

    assertThat(loan.getInterestDue()).isZero();
  }

  @Test
  void addsTheInterestTheFundsCannotPayToTheDebt() {
    loan.borrow(3_000);
    weeks(TaxCollector.TAXFREQ);

    loan.chargeInterest(100);

    assertThat(loan.getDebt()).isEqualTo(3_200);
  }

  @Test
  void paysOnlyWhatTheFundsCover() {
    loan.borrow(3_000);
    weeks(TaxCollector.TAXFREQ);

    assertThat(loan.chargeInterest(100)).isEqualTo(100);
  }

  @Test
  void keepsTheDebtWhenTheFundsPayTheInterest() {
    loan.borrow(3_000);
    weeks(TaxCollector.TAXFREQ);

    loan.chargeInterest(10_000);

    assertThat(loan.getDebt()).isEqualTo(3_000);
  }

  @Test
  void neverLetsTheDebtGrowPastTheMaximum() {
    loan.borrow(CityLoan.CREDIT_LIMIT);
    IntStream.range(0, 200)
        .forEach(year -> {
          weeks(TaxCollector.TAXFREQ);
          loan.chargeInterest(0);
        });

    assertThat(loan.getDebt()).isEqualTo(CityLoan.MAXIMUM_DEBT);
  }
}
