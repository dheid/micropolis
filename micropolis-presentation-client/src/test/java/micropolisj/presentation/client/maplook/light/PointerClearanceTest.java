package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class PointerClearanceTest {
  private static final float TOLERANCE = 1e-5f;

  @Test
  void theViewIsClearAtThePointer() {
    assertThat(Altitude.clearanceAt(0f)).isZero();
  }

  @Test
  void theViewIsClearNearThePointer() {
    assertThat(Altitude.clearanceAt(Altitude.CLEAR_CORE_TILES)).isZero();
  }

  @Test
  void theCloudsAreBackAtTheRadius() {
    assertThat(Altitude.clearanceAt(Altitude.CLEAR_RADIUS_TILES)).isEqualTo(1f);
  }

  @Test
  void theCloudsFadeInBetweenCoreAndRadius() {
    float middle = (Altitude.CLEAR_CORE_TILES + Altitude.CLEAR_RADIUS_TILES) / 2f;

    assertThat(Altitude.clearanceAt(middle)).isCloseTo(0.5f, within(TOLERANCE));
  }

  @Test
  void theCloudsStayFullFarFromThePointer() {
    assertThat(Altitude.clearanceAt(60f)).isEqualTo(1f);
  }
}
