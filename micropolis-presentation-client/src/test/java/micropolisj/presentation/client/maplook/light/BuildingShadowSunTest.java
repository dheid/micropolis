package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class BuildingShadowSunTest {
  @Test
  void theSunStandsAtTheUpperLeft() {
    assertThat(BuildingShadow.SUN_X).isNegative();
  }

  @Test
  void theSunIsAsHighAsItIsFarLeft() {
    assertThat(BuildingShadow.SUN_Y).isEqualTo(BuildingShadow.SUN_X);
  }

  @Test
  void theDirectionToTheSunIsAUnitVector() {
    float length = (float) Math.hypot(BuildingShadow.SUN_X, BuildingShadow.SUN_Y);

    assertThat(length).isCloseTo(1f, within(0.0001f));
  }
}
