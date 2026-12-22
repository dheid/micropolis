package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

class WaterfrontTest {

  /** Whether the square of 4 × 4 tiles from 3, 3 touches the water at {@code x}, {@code y}. */
  private static boolean touchesWaterAt(int x, int y) {
    return Waterfront.touches(new DryLandWithWater(Set.of(new CityLocation(x, y))), 3, 3, 4);
  }

  @Test
  void countsWaterBesideAnEdge() {
    assertThat(touchesWaterAt(7, 5)).isTrue();
  }

  @Test
  void countsWaterAtACorner() {
    assertThat(touchesWaterAt(2, 2)).isTrue();
  }

  @Test
  void ignoresWaterOneTileFurtherAway() {
    assertThat(touchesWaterAt(8, 5)).isFalse();
  }

  @Test
  void takesTheEdgeOfTheMapForNoWater() {
    assertThat(Waterfront.touches(new DryLandWithWater(Set.of()), 0, 0, 4)).isFalse();
  }
}
