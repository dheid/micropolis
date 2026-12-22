package micropolisj.presentation.client.maplook;

import static micropolisj.foundation.map.TileConstants.SOLAR_PLANT;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PanelGlintTest {
  private static final int DURING = 7400;

  @Test
  void showsNoGlintInThePause() {
    assertThat(PanelGlint.progress(0, 0, 3000, /* isNight= */ false)).isEqualTo(-1);
  }

  @Test
  void crossesThePlantAfterThePause() {
    assertThat(PanelGlint.progress(0, 0, DURING, /* isNight= */ false)).isBetween(0.4, 0.5);
  }

  @Test
  void showsNoGlintAtNight() {
    assertThat(PanelGlint.progress(0, 0, DURING, /* isNight= */ true)).isNegative();
  }

  @Test
  void comesAgainAfterTheWholeCycle() {
    assertThat(PanelGlint.progress(0, 0, DURING + PanelGlint.CYCLE_MILLIS, /* isNight= */ false))
        .isEqualTo(PanelGlint.progress(0, 0, DURING, /* isNight= */ false));
  }

  @Test
  void letsTwoPlantsGlintAtDifferentTimes() {
    assertThat(PanelGlint.millisUntilGlint(3, 0, 0))
        .isNotEqualTo(PanelGlint.millisUntilGlint(0, 0, 0));
  }

  @Test
  void saysHowLongThePauseStillLasts() {
    assertThat(PanelGlint.millisUntilGlint(0, 0, 3000)).isEqualTo(4000);
  }

  @Test
  void waitsNoLongerDuringAGlint() {
    assertThat(PanelGlint.millisUntilGlint(0, 0, DURING)).isZero();
  }

  @Test
  void knowsTheTileAtItsPlaceInThePlant() {
    assertThat(PanelGlint.isPlantTile(SOLAR_PLANT + 4, 2, 2)).isTrue();
  }

  @Test
  void rejectsAnotherTileAtThatPlace() {
    assertThat(PanelGlint.isPlantTile(SOLAR_PLANT, 2, 2)).isFalse();
  }
}
