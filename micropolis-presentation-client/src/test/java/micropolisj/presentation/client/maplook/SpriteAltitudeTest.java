package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SpriteAltitudeTest {
  @Test
  void holdsAHelicopterEightUnitsAboveTheGround() {
    assertThat(SpriteAltitude.altitudeOf(SpriteKind.COP, 1)).isEqualTo(8);
  }

  @ParameterizedTest
  @CsvSource({"1, 12", "3, 12", "8, 12"})
  void holdsAFlyingAirplaneHigherThanAHelicopter(int frame, int altitude) {
    assertThat(SpriteAltitude.altitudeOf(SpriteKind.AIR, frame)).isEqualTo(altitude);
  }

  @ParameterizedTest
  @CsvSource({"11, 3", "10, 6", "9, 9"})
  void climbsThroughTheFramesOfTheTakeOff(int frame, int altitude) {
    assertThat(SpriteAltitude.altitudeOf(SpriteKind.AIR, frame)).isEqualTo(altitude);
  }

  @Test
  void leavesATrainOnTheGround() {
    assertThat(SpriteAltitude.altitudeOf(SpriteKind.TRA, 3)).isZero();
  }

  @Test
  void keepsASpriteOnTheGroundAtScaleOne() {
    assertThat(SpriteAltitude.scaleOf(0)).isEqualTo(1f);
  }

  @Test
  void growsASpriteToTheHighestScaleAtTheHighestAltitude() {
    assertThat(SpriteAltitude.scaleOf(12)).isEqualTo(SpriteAltitude.HIGHEST_SCALE);
  }

  @Test
  void growsASpriteHalfwayAtHalfTheHighestAltitude() {
    assertThat(SpriteAltitude.scaleOf(6)).isEqualTo(1.125f);
  }

  @Test
  void neverGrowsASpriteBeyondTheHighestScale() {
    assertThat(SpriteAltitude.scaleOf(100)).isEqualTo(SpriteAltitude.HIGHEST_SCALE);
  }
}
