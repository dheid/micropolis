package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.collect.Sets;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EffectQualityOptionsTest {
  private final GameOptions defaults = GameOptions.defaults();

  @Test
  void startsWithTheHighQuality() {
    assertThat(defaults.effectQuality()).isEqualTo(EffectQuality.HIGH);
  }

  @Test
  void switchesTheEffectsOfAPresetOn() {
    assertThat(defaults.withQuality(EffectQuality.LOW).effectsOn())
        .containsExactlyInAnyOrderElementsOf(
            Sets.union(EffectPresets.effects(EffectQuality.LOW), Set.of(MapEffect.DAY_LIGHT)));
  }

  @Test
  void switchesEveryPresetEffectOffWithTheOffQuality() {
    assertThat(defaults.withQuality(EffectQuality.OFF).effectsOn())
        .containsExactly(MapEffect.DAY_LIGHT);
  }

  @Test
  void keepsTheNightLookWhenChoosingAQuality() {
    GameOptions withNightLook = defaults.withEffect(MapEffect.NIGHT_LOOK, /* on= */ true);

    assertThat(withNightLook.withQuality(EffectQuality.OFF).effectsOn())
        .containsExactly(MapEffect.NIGHT_LOOK);
  }

  @Test
  void keepsTheSwitchesOfACustomChoice() {
    GameOptions few = defaults.withEffects(Set.of(MapEffect.SMOG));

    assertThat(few.withQuality(EffectQuality.CUSTOM).effectsOn()).containsExactly(MapEffect.SMOG);
  }

  @Test
  void showsACustomChoiceAfterChangingASingleSwitch() {
    assertThat(defaults.withEffect(MapEffect.SMOG, /* on= */ false).effectQuality())
        .isEqualTo(EffectQuality.CUSTOM);
  }

  @Test
  void keepsTheQualityWhenTheNightLookIsSwitchedOn() {
    assertThat(defaults.withEffect(MapEffect.NIGHT_LOOK, /* on= */ true).effectQuality())
        .isEqualTo(EffectQuality.HIGH);
  }

  @Test
  void keepsTheQualityWhenTheDayLightIsSwitchedOn() {
    assertThat(
            defaults
                .withQuality(EffectQuality.LOW)
                .withEffect(MapEffect.DAY_LIGHT, /* on= */ true)
                .effectQuality())
        .isEqualTo(EffectQuality.LOW);
  }

  @Test
  void showsThePresetAgainWhenTheSwitchIsFlippedBack() {
    GameOptions flippedTwice =
        defaults
            .withEffect(MapEffect.SMOG, /* on= */ false)
            .withEffect(MapEffect.SMOG, /* on= */ true);

    assertThat(flippedTwice.effectQuality()).isEqualTo(EffectQuality.HIGH);
  }

  @Test
  void showsTheQualityThatTheGivenEffectsMatch() {
    assertThat(defaults.withEffects(Set.of()).effectQuality()).isEqualTo(EffectQuality.OFF);
  }
}
