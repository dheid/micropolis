package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EffectPresetsTest {
  /** The effects that run no loop of their own, plus the short burst after a build. */
  private static final Set<EffectSwitch> LOW =
      Set.of(
          MapEffect.SPRITE_SHADOWS,
          MapEffect.SMOG,
          MapEffect.TILT_SHIFT,
          MapEffect.GLOW,
          MapEffect.SMOOTH_OVERLAYS,
          MapEffect.GROUND_VARIATION,
          MapEffect.SOFT_BORDERS,
          MapEffect.SPRITE_HEIGHT_SCALE,
          MapEffect.NIGHT_LIGHTS,
          MapEffect.WATER_MIRROR,
          MapEffect.SURF,
          MapEffect.BUILD_FEEDBACK,
          MapEffect.BUILDING_SHADOWS,
          MapEffect.SHAPED_LIGHT,
          MapEffect.CONTACT_SHADOWS,
          MapEffect.PREVIEW_GLOW,
          MapEffect.VIEW_GLIDE,
          MapEffect.CALM_ZOOM_OUT,
          MapEffect.DARK_WITHOUT_POWER,
          MapEffect.GPU_MINI_MAP,
          MapEffect.MOOD_COLORS,
          MapEffect.HIGH_CLOUDS,
          MapEffect.SMOOTH_PIXEL_ART,
          MapEffect.FLOW_LINES);

  @Test
  void keepsNoEffectOnInTheOffPreset() {
    assertThat(EffectPresets.effects(EffectQuality.OFF)).isEmpty();
  }

  @Test
  void keepsEveryEffectThatIsOnByDefaultButTheDayLightOnInTheHighPreset() {
    Set<EffectSwitch> expected = new HashSet<>(EffectPresets.onByDefault());
    expected.remove(MapEffect.DAY_LIGHT);

    assertThat(EffectPresets.effects(EffectQuality.HIGH))
        .containsExactlyInAnyOrderElementsOf(expected);
  }

  @Test
  void keepsTheDayLightOnAfterChoosingTheOffPreset() {
    assertThat(EffectPresets.applying(EffectQuality.OFF, EffectPresets.onByDefault()))
        .containsExactly(MapEffect.DAY_LIGHT);
  }

  @Test
  void keepsTheEffectsWithoutALoopOfTheirOwnInTheLowPreset() {
    assertThat(EffectPresets.effects(EffectQuality.LOW)).containsExactlyInAnyOrderElementsOf(LOW);
  }

  @Test
  void keepsEveryEffectOfTheLowPresetInTheHighPreset() {
    assertThat(EffectPresets.effects(EffectQuality.HIGH))
        .containsAll(EffectPresets.effects(EffectQuality.LOW));
  }

  @Test
  void leavesOutTheNightLookAndTheDayLightFromEveryPreset() {
    assertThat(EffectPresets.effects(EffectQuality.HIGH))
        .doesNotContain(MapEffect.NIGHT_LOOK, MapEffect.DAY_LIGHT);
  }

  @Test
  void hasNoPresetForACustomChoice() {
    assertThatThrownBy(() -> EffectPresets.effects(EffectQuality.CUSTOM))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
