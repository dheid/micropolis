package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

class LightEffectsExcludeEachOtherTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void switchingTheDayLightOnSwitchesTheNightLookOff() {
    GameOptions nightLook = GameOptions.defaults().withEffect(MapEffect.NIGHT_LOOK, /* on= */ true);

    assertThat(nightLook.withEffect(MapEffect.DAY_LIGHT, /* on= */ true).effectsOn())
        .contains(MapEffect.DAY_LIGHT)
        .doesNotContain(MapEffect.NIGHT_LOOK);
  }

  @Test
  void switchingTheNightLookOnSwitchesTheDayLightOff() {
    GameOptions dayLight = GameOptions.defaults().withEffect(MapEffect.DAY_LIGHT, /* on= */ true);

    assertThat(dayLight.withEffect(MapEffect.NIGHT_LOOK, /* on= */ true).effectsOn())
        .contains(MapEffect.NIGHT_LOOK)
        .doesNotContain(MapEffect.DAY_LIGHT);
  }

  @Test
  void switchingTheDayLightOffLeavesTheNightLookAlone() {
    GameOptions options = GameOptions.defaults().withEffect(MapEffect.NIGHT_LOOK, /* on= */ true);

    assertThat(options.withEffect(MapEffect.DAY_LIGHT, /* on= */ false).effectsOn())
        .contains(MapEffect.NIGHT_LOOK);
  }

  @Test
  void keepsTheQualityWhenTheLightSwitchesChange() {
    GameOptions options = GameOptions.defaults().withEffect(MapEffect.NIGHT_LOOK, /* on= */ true);

    assertThat(options.withEffect(MapEffect.DAY_LIGHT, /* on= */ true).effectQuality())
        .isEqualTo(EffectQuality.HIGH);
  }

  @Test
  void keepsOnlyTheDayLightOfStoredSettingsWithBoth() {
    GameOptions both =
        GameOptions.defaults()
            .withEffects(Set.of(MapEffect.NIGHT_LOOK, MapEffect.DAY_LIGHT, MapEffect.SMOG));
    UserSettings settings = new UserSettings(store);
    settings.setOptions(both);
    settings.store();

    assertThat(new UserSettings(store).getOptions().effectsOn())
        .contains(MapEffect.DAY_LIGHT)
        .doesNotContain(MapEffect.NIGHT_LOOK);
  }
}
