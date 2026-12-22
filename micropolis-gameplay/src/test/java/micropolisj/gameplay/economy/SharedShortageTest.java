package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SharedShortageTest {

  /** Roads 100 (100 tiles), fire 100 (one station), police 100 (one station), nothing taxed. */
  private static BudgetNumbers budget(int funds, int roadTiles, ShortageSharing sharing) {
    return BudgetCalculation.calculate(
        new BudgetBasis(0, 1.0, 1.0, 1.0, 0, 0, 1, roadTiles, 0, 1, 1, funds, sharing));
  }

  @Test
  void givesEachOfThreeTheSameShareOfAShortage() {
    BudgetNumbers b = budget(150, 111, ShortageSharing.SHARED);
    assertThat(new int[] {b.getRoadFunded(), b.getFireFunded(), b.getPoliceFunded()})
        .containsExactly(50, 50, 50);
  }

  @Test
  void setsThePercentagesToTheShare() {
    assertThat(budget(150, 111, ShortageSharing.SHARED).getPolicePercent()).isEqualTo(0.5);
  }

  @Test
  void paysNothingWithoutMoney() {
    BudgetNumbers b = budget(0, 111, ShortageSharing.SHARED);
    assertThat(b.getRoadFunded() + b.getFireFunded() + b.getPoliceFunded()).isZero();
  }

  @Test
  void keepsThePercentageOfARequestOfZero() {
    BudgetNumbers b =
        BudgetCalculation.calculate(
            new BudgetBasis(0, 1.0, 0.7, 1.0, 0, 0, 1, 0, 0, 0, 0, 0, ShortageSharing.SHARED));
    assertThat(b.getFirePercent()).isEqualTo(0.7);
  }

  @Test
  void changesNothingWhenTheMoneyIsEnough() {
    assertThat(budget(1000, 111, ShortageSharing.SHARED).getPoliceFunded()).isEqualTo(100);
  }

  @Test
  void paysRoadsFirstInOrder() {
    assertThat(budget(150, 111, ShortageSharing.IN_ORDER).getPoliceFunded()).isZero();
  }
}
