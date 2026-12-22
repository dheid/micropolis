package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class LoanActionsTest {
  private final LoanFixture fixture = new LoanFixture();
  private final City city = fixture.getCity();

  @Test
  void borrowingTakesOneStepOfDebt() {
    fixture.modern(true);

    fixture.model().borrow();

    assertThat(city.getBudget().getLoan().getDebt()).isEqualTo(LoanModel.STEP);
  }

  @Test
  void borrowingAddsTheStepToTheFunds() {
    fixture.modern(true);
    int funds = city.getBudget().getTotalFunds();

    fixture.model().borrow();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds + LoanModel.STEP);
  }

  @Test
  void repayingLowersTheDebtByOneStep() {
    fixture.modern(true);
    city.getBudget().getLoan().borrow(3_000);

    fixture.model().repay();

    assertThat(city.getBudget().getLoan().getDebt()).isEqualTo(3_000 - LoanModel.STEP);
  }

  @Test
  void canBorrowWhileCreditIsLeft() {
    fixture.modern(true);

    assertThat(fixture.model().canBorrow()).isTrue();
  }

  @Test
  void cannotBorrowAtTheLimit() {
    fixture.modern(true);
    city.getBudget().getLoan().borrow(10_000);

    assertThat(fixture.model().canBorrow()).isFalse();
  }

  @Test
  void cannotBorrowWithTheRuleOff() {
    fixture.modern(true);
    city.getBudget().getLoan().borrow(2_000);
    fixture.modern(false);

    assertThat(fixture.model().canBorrow()).isFalse();
  }

  @Test
  void cannotRepayWithoutDebt() {
    fixture.modern(true);

    assertThat(fixture.model().canRepay()).isFalse();
  }

  @Test
  void canRepayWithDebtAndFunds() {
    fixture.modern(true);
    city.getBudget().getLoan().borrow(2_000);

    assertThat(fixture.model().canRepay()).isTrue();
  }

  @Test
  void cannotRepayWithoutFunds() {
    fixture.modern(true);
    city.getBudget().getLoan().borrow(2_000);
    city.getBudget().setTotalFunds(0);

    assertThat(fixture.model().canRepay()).isFalse();
  }
}
