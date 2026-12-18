package micropolisj.presentation.client.demand;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DemandBarsTest {
  @Test
  void residentialLevelIsLimited() {
    assertThat(DemandBars.level(DemandZone.RESIDENTIAL, 99_999)).isEqualTo(16);
  }

  @Test
  void otherLevelsAreNot() {
    assertThat(DemandBars.level(DemandZone.INDUSTRIAL, 2000)).isEqualTo(20);
  }

  @Test
  void aValveBelowOneHundredIsBalance() {
    assertThat(DemandBars.level(DemandZone.COMMERCIAL, 99)).isZero();
  }
}
