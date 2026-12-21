package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BudgetCalculationTest {

  private static BudgetNumbers budget(int funds) {
    return BudgetCalculation.calculate(
        new BudgetBasis(0, 1.0, 1.0, 1.0, 0, 0, 1, 100, 0, 2, 3, funds, ShortageSharing.IN_ORDER));
  }

  @Test
  void requestsMoneyForEveryFireStation() {
    assertThat(budget(10_000).getFireRequest()).isEqualTo(200);
  }

  @Test
  void paysRoadsFirstWhenMoneyIsShort() {
    assertThat(budget(50).getRoadFunded()).isEqualTo(50);
  }

  @Test
  void leavesNothingForThePoliceWhenRoadsAndFireUseItUp() {
    assertThat(budget(290).getPoliceFunded()).isZero();
  }
}
