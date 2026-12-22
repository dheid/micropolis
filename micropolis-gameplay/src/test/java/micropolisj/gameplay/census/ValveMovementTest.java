package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ValveMovementTest {

  @Test
  void aLowDemandRecoversThreeTimesAsFast() {
    assertThat(ValveMovement.turned(-2000, 1.25, 0)).isEqualTo(-1550);
  }

  @Test
  void aHighDemandEasesThreeTimesAsFast() {
    assertThat(ValveMovement.turned(1500, 0.75, 0)).isEqualTo(1050);
  }

  @Test
  void aTurningDemandStopsAtZero() {
    assertThat(ValveMovement.turned(-100, 1.25, 0)).isZero();
  }

  @Test
  void aDemandThatLeavesZeroMovesAsBefore() {
    assertThat(new int[] {ValveMovement.turned(500, 1.25, 0), ValveMovement.turned(-500, 0.75, 0)})
        .containsExactly(650, -650);
  }

  @Test
  void theTaxesCountLikeTheMarket() {
    assertThat(ValveMovement.turned(300, 1.0, -40)).isEqualTo(180);
  }
}
