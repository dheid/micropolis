package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.WIND_PLANT;
import static micropolisj.foundation.map.TileConstants.WIND_TOWER;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RotorSpinTest {
  private static final int MINUTE = 60_000;

  @Test
  void turnsFourteenTimesInAMinute() {
    double phase = RotorSpin.degrees(3, 4, 0);

    assertThat(RotorSpin.degrees(3, 4, MINUTE)).isEqualTo(14 * 360 + phase);
  }

  @Test
  void turnsNeighborsInARowOutOfStep() {
    assertThat(RotorSpin.degrees(4, 4, 1000)).isNotEqualTo(RotorSpin.degrees(3, 4, 1000));
  }

  @Test
  void turnsNeighborsInAColumnOutOfStep() {
    assertThat(RotorSpin.degrees(3, 5, 1000)).isNotEqualTo(RotorSpin.degrees(3, 4, 1000));
  }

  @Test
  void showsTheTowerOfAPoweredPlant() {
    assertThat(RotorSpin.shownTile(WIND_PLANT, /* isPowered= */ true)).isEqualTo(WIND_TOWER);
  }

  @Test
  void keepsThePaintedPictureOfAPlantWithoutPower() {
    assertThat(RotorSpin.shownTile(WIND_PLANT, /* isPowered= */ false)).isEqualTo(WIND_PLANT);
  }

  @Test
  void keepsEveryOtherTile() {
    assertThat(RotorSpin.shownTile(DIRT, /* isPowered= */ true)).isEqualTo(DIRT);
  }
}
