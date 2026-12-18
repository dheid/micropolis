package micropolisj.presentation.client.demand;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DemandBarsTest {
  @Test
  void balancedDemandHasNoBars() {
    assertThat(DemandBars.barsOf(new FixedValves(0, 99, -99))).isEmpty();
  }

  @Test
  void demandGrowsUpwardFromTheUpperEdge() {
    assertThat(DemandBars.barsOf(new FixedValves(500, 0, 0)))
        .containsExactly(new DemandBar(DemandZone.RESIDENTIAL, 8, 14, 6, 5));
  }

  @Test
  void surplusGrowsDownwardFromTheLowerEdge() {
    assertThat(DemandBars.barsOf(new FixedValves(0, -300, 0)))
        .containsExactly(new DemandBar(DemandZone.COMMERCIAL, 17, 28, 6, 3));
  }

  @Test
  void residentialBarIsLimited() {
    assertThat(DemandBars.barsOf(new FixedValves(1500, 0, 0)).get(0).height()).isEqualTo(15);
  }

  @Test
  void residentialLevelIsLimited() {
    assertThat(DemandBars.level(DemandZone.RESIDENTIAL, 99_999)).isEqualTo(16);
  }

  @Test
  void otherLevelsAreNot() {
    assertThat(DemandBars.level(DemandZone.INDUSTRIAL, 2000)).isEqualTo(20);
  }

  @Test
  void barsOfAllZonesComeInTheOrderOfTheGauge() {
    assertThat(DemandBars.barsOf(new FixedValves(100, 100, 100)))
        .extracting(DemandBar::zone)
        .containsExactly(DemandZone.values());
  }
}
