package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.HHTHR;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.RZB;
import static micropolisj.foundation.map.TileConstants.WOODS;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TileHeightsTreesAndHousesTest {
  @Test
  void raisesTreesOverTheGround() {
    assertThat(TileHeights.heightOf(WOODS)).isPositive();
  }

  @Test
  void raisesAHouseOverTheTrees() {
    assertThat(TileHeights.heightOf(HOUSE)).isGreaterThan(TileHeights.heightOf(WOODS));
  }

  @Test
  void raisesEveryHouseTheSame() {
    assertThat(TileHeights.heightOf(HHTHR)).isEqualTo(TileHeights.heightOf(HOUSE));
  }

  @Test
  void raisesAResidentialZoneOverAHouse() {
    assertThat(TileHeights.heightOf(RZB)).isGreaterThan(TileHeights.heightOf(HOUSE));
  }

  @Test
  void stopsAtTheTopOfTheRange() {
    assertThat(TileHeights.heightOf(NUCLEAR)).isLessThanOrEqualTo(TileHeights.MAX_HEIGHT);
  }

  @Test
  void answersZeroForANumberWithoutATile() {
    assertThat(TileHeights.heightOf(-1)).isZero();
  }
}
