package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The light of the map as one of three choices. */
class MapLightTest {
  private final GameOptions defaults = GameOptions.defaults();

  @Test
  void isDayWhileNeitherLightEffectIsOn() {
    GameOptions neither =
        defaults
            .withEffect(MapEffect.DAY_LIGHT, /* on= */ false)
            .withEffect(MapEffect.NIGHT_LOOK, /* on= */ false);

    assertThat(MapLight.chosenIn(neither)).isEqualTo(MapLight.DAY);
  }

  @Test
  void followsTheTimeOfDayWhileTheDayLightIsOn() {
    GameOptions dayLight = defaults.withEffect(MapEffect.DAY_LIGHT, /* on= */ true);

    assertThat(MapLight.chosenIn(dayLight)).isEqualTo(MapLight.TIME_OF_DAY);
  }

  @Test
  void isNightWhileTheNightLookIsOn() {
    GameOptions nightLook = defaults.withEffect(MapEffect.NIGHT_LOOK, /* on= */ true);

    assertThat(MapLight.chosenIn(nightLook)).isEqualTo(MapLight.NIGHT);
  }

  @ParameterizedTest
  @EnumSource(MapLight.class)
  void isChosenAfterItWasApplied(MapLight light) {
    GameOptions night = MapLight.NIGHT.appliedTo(defaults);

    assertThat(MapLight.chosenIn(light.appliedTo(night))).isEqualTo(light);
  }

  @Test
  void keepsTheEffectsSwitchedByHand() {
    GameOptions byHand = defaults.withEffects(Set.of(MapEffect.SMOG));

    assertThat(MapLight.NIGHT.appliedTo(byHand).effectsOn())
        .containsExactlyInAnyOrder(MapEffect.SMOG, MapEffect.NIGHT_LOOK);
  }

  @Test
  void keepsACustomQualityThatMatchesAPreset() {
    GameOptions custom = defaults.withQuality(EffectQuality.CUSTOM);

    assertThat(MapLight.NIGHT.appliedTo(custom).effectQuality()).isEqualTo(EffectQuality.CUSTOM);
  }

  @Test
  void keepsAPresetQuality() {
    GameOptions low = defaults.withQuality(EffectQuality.LOW);

    assertThat(MapLight.NIGHT.appliedTo(low).effectQuality()).isEqualTo(EffectQuality.LOW);
  }
}
