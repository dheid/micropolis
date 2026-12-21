package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class CityLoanBorrowingTest {

  private final CityBudget budget = new CityBudget();
  private final AtomicBoolean rule = new AtomicBoolean(true);
  private final AtomicInteger notices = new AtomicInteger();
  private final CityLoan loan = new CityLoan(budget, rule::get, notices::incrementAndGet);

  CityBudget budgetWithFunds500() {
    budget.setTotalFunds(500);
    return budget;
  }

  @Test
  void addsTheBorrowedMoneyToTheFundsAndTheDebt() {
    budgetWithFunds500();

    loan.borrow(3_000);

    assertThat(budget.getTotalFunds()).isEqualTo(3_500);
  }

  @Test
  void remembersTheBorrowedMoneyAsDebt() {
    budgetWithFunds500();

    loan.borrow(3_000);

    assertThat(loan.getDebt()).isEqualTo(3_000);
  }

  @Test
  void lendsNoMoreThanTheCreditLimit() {
    loan.borrow(3_000);

    loan.borrow(20_000);

    assertThat(loan.getDebt()).isEqualTo(CityLoan.CREDIT_LIMIT);
  }

  @Test
  void offersTheRestOfTheLimitAsAvailableCredit() {
    loan.borrow(3_000);

    assertThat(loan.getAvailableCredit()).isEqualTo(7_000);
  }

  @Test
  void lendsNothingForANegativeAmount() {
    loan.borrow(-100);

    assertThat(loan.getDebt()).isZero();
  }

  @Test
  void tellsTheListenersThatTheFundsChanged() {
    loan.borrow(100);

    assertThat(notices).hasValue(1);
  }

  @Test
  void lendsNothingWhileTheRuleIsOff() {
    rule.set(false);

    loan.borrow(100);

    assertThat(loan.getDebt()).isZero();
  }

  @Test
  void offersNoCreditWhileTheRuleIsOff() {
    rule.set(false);

    assertThat(loan.getAvailableCredit()).isZero();
  }
}
