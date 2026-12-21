package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import micropolisj.presentation.client.maplook.light.DayPhase;
import micropolisj.presentation.client.maplook.light.LightMix;
import org.junit.jupiter.api.Test;

class MiniMapLookTest {
  private static final float TOLERANCE = 0.01f;

  @Test
  void leavesTheColorsAsTheyAreByDay() {
    assertThat(MiniMapLook.ofMix(new LightMix(DayPhase.DAY, DayPhase.DAY, 0)))
        .isEqualTo(MiniMapLook.neutral());
  }

  @Test
  void keepsSixtyPercentOfTheDarkeningOfTheLargeMapAtNight() {
    // the night tint of the large map keeps 35 % of the red channel: 1 - 0.6 * (1 - 0.35)
    assertThat(MiniMapLook.night().red()).isCloseTo(0.61f, within(TOLERANCE));
  }

  @Test
  void darkensBlueLessThanRedAtNight() {
    assertThat(MiniMapLook.night().blue()).isGreaterThan(MiniMapLook.night().red());
  }

  @Test
  void blendsTwoPhasesByTheirShare() {
    LightMix halfway = new LightMix(DayPhase.DAY, DayPhase.NIGHT, 500);

    assertThat(MiniMapLook.ofMix(halfway).red())
        .isCloseTo((1f + MiniMapLook.night().red()) / 2, within(TOLERANCE));
  }

  @Test
  void standsStillUnlessTheMapMoves() {
    assertThat(MiniMapLook.night().isMoving()).isFalse();
  }

  @Test
  void movesWhenToldTo() {
    assertThat(MiniMapLook.night().withMoving(true).isMoving()).isTrue();
  }

  @Test
  void movingChangesNoColor() {
    assertThat(MiniMapLook.night().withMoving(true).red()).isEqualTo(MiniMapLook.night().red());
  }
}
