package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Which tiles glow and how strongly the glow pulses. */
class RadiationGlowTest {
  @Test
  void aRadioactiveTileGlows() {
    assertThat(RadiationGlow.isRadioactive(TileConstants.RADTILE)).isTrue();
  }

  @Test
  void dirtDoesNotGlow() {
    assertThat(RadiationGlow.isRadioactive(TileConstants.DIRT)).isFalse();
  }

  @Test
  void theTileBesideTheRadioactiveOneDoesNotGlow() {
    assertThat(RadiationGlow.isRadioactive(TileConstants.RADTILE + 1)).isFalse();
  }

  @Test
  void theGlowReachesOnePointTwoTiles() {
    assertThat(RadiationGlow.GLOW_TILES).isEqualTo(1.2f);
  }

  @Test
  void thePulseTakesTwoPointFourSeconds() {
    assertThat(RadiationGlow.PULSE_MILLIS).isEqualTo(2400);
  }

  @Test
  void thePulseIsStrongestAfterAQuarterOfAPeriod() {
    assertThat(RadiationGlow.strengthAt(RadiationGlow.PULSE_MILLIS / 4))
        .isCloseTo(0.5f + 0.5f, within(0.001f));
  }

  @Test
  void thePulseIsWeakestAfterThreeQuartersOfAPeriod() {
    assertThat(RadiationGlow.strengthAt(3 * RadiationGlow.PULSE_MILLIS / 4))
        .isCloseTo(0.5f, within(0.001f));
  }

  @ParameterizedTest
  @ValueSource(longs = {0, 100, 777, 1200, 1800, 2399, 2400, 1_000_000})
  void thePulseStaysBetweenHalfAndFull(long millis) {
    assertThat(RadiationGlow.strengthAt(millis)).isBetween(0.5f - 0.001f, 1.0f + 0.001f);
  }

  @Test
  void thePulseComesRoundAfterAPeriod() {
    assertThat(RadiationGlow.strengthAt(500 + RadiationGlow.PULSE_MILLIS))
        .isCloseTo(RadiationGlow.strengthAt(500), within(0.001f));
  }

  @Test
  void thePulseIsSlowerThanThreeFlashesASecond() {
    // WCAG 2.3.1: fewer than three flashes in any second
    assertThat(RadiationGlow.PULSE_MILLIS).isGreaterThan(2 * 333);
  }
}
