package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CityLoanRepayingTest {

  private final CityBudget budget = new CityBudget();
  private final AtomicBoolean rule = new AtomicBoolean(true);
  private final AtomicInteger notices = new AtomicInteger();
  private final CityLoan loan = new CityLoan(budget, rule::get, notices::incrementAndGet);

  @BeforeEach
  void borrow3000() {
    loan.borrow(3_000);
    notices.set(0);
  }

  @Test
  void takesTheRepaymentFromTheFunds() {
    loan.repay(1_000);

    assertThat(budget.getTotalFunds()).isEqualTo(2_000);
  }

  @Test
  void reducesTheDebt() {
    loan.repay(1_000);

    assertThat(loan.getDebt()).isEqualTo(2_000);
  }

  @Test
  void repaysNoMoreThanTheDebt() {
    budget.setTotalFunds(50_000);

    loan.repay(5_000);

    assertThat(budget.getTotalFunds()).isEqualTo(47_000);
  }

  @Test
  void repaysNoMoreThanTheFunds() {
    budget.setTotalFunds(400);

    loan.repay(3_000);

    assertThat(budget.getTotalFunds()).isZero();
  }

  @Test
  void keepsTheRestOfTheDebtWhenTheFundsFallShort() {
    budget.setTotalFunds(400);

    loan.repay(3_000);

    assertThat(loan.getDebt()).isEqualTo(2_600);
  }

  @Test
  void repaysNothingForANegativeAmount() {
    loan.repay(-100);

    assertThat(loan.getDebt()).isEqualTo(3_000);
  }

  @Test
  void repaysWhileTheRuleIsOff() {
    rule.set(false);

    loan.repay(1_000);

    assertThat(loan.getDebt()).isEqualTo(2_000);
  }

  @Test
  void tellsTheListenersThatTheFundsChanged() {
    loan.repay(1_000);

    assertThat(notices).hasValue(1);
  }
}
