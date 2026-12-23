package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.MapEffect;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The shadows around the lots fit the classic pictures only; the modern ones draw their own. */
class EffectGateClassicTest {
  private static final boolean ON = true;
  private static final boolean OFF = false;
  private final EffectGate modern = EffectGates.allowed();
  private final EffectGate classic = modern.withModern(false);

  @ParameterizedTest
  @EnumSource(names = {"CONTACT_SHADOWS", "BUILDING_SHADOWS"})
  void showsTheShadowsOfBuildingsInTheClassicMode(MapEffect shadows) {
    assertThat(classic.shows(shadows, ON)).isTrue();
  }

  @ParameterizedTest
  @EnumSource(names = {"CONTACT_SHADOWS", "BUILDING_SHADOWS"})
  void showsNoShadowsOfBuildingsInTheModernMode(MapEffect shadows) {
    assertThat(modern.shows(shadows, ON)).isFalse();
  }

  @Test
  void leavesTheClassicShadowsOutWhenTheirSwitchIsOff() {
    assertThat(classic.shows(MapEffect.CONTACT_SHADOWS, OFF)).isFalse();
  }

  @Test
  void leavesTheClassicShadowsOutWithoutAGpu() {
    assertThat(classic.withGpu(false).shows(MapEffect.CONTACT_SHADOWS, ON)).isFalse();
  }
}
