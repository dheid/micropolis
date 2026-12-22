package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.HTRFBASE;
import static micropolisj.foundation.map.TileConstants.LTRFBASE;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static micropolisj.foundation.map.TileConstants.getPollutionValue;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** A busy wide road pollutes as a normal road with the same traffic does (#1144). */
class WideRoadFumesTest {

  private final OverlayGrid traffic = new OverlayGrid(8, 8, OverlayGrid.HALF);
  private final WideRoadFumes fumes = new WideRoadFumes(traffic);

  private int fumesAtDensity(int tile, int density) {
    traffic.setValue(2, 2, density);
    return fumes.pollutionOf(tile, 2, 2);
  }

  @Test
  void isCleanWithLittleTraffic() {
    assertThat(fumesAtDensity(WIDE_ROADS, 63)).isZero();
  }

  @Test
  void emitsAsARoadOfLightTraffic() {
    assertThat(fumesAtDensity(WIDE_ROADS, 64)).isEqualTo(getPollutionValue(LTRFBASE));
  }

  @Test
  void emitsAsARoadOfHeavyTraffic() {
    assertThat(fumesAtDensity(WIDE_ROADS, 192)).isEqualTo(getPollutionValue(HTRFBASE));
  }

  @Test
  void addsNothingToANormalRoad() {
    assertThat(fumesAtDensity(HTRFBASE, 200)).isZero();
  }
}
