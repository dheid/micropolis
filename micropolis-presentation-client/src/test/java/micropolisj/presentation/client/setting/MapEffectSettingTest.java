package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import micropolisj.presentation.client.settingspanel.SettingsModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class MapEffectSettingTest {
  private final FakePreferenceStore store = new FakePreferenceStore();
  private final UserSettings settings = new UserSettings(store);

  @Test
  void switchesTheNightLookOffAtFirst() {
    assertThat(GameOptions.defaults().effectsOn()).doesNotContain(MapEffect.NIGHT_LOOK);
  }

  @ParameterizedTest
  @MethodSource("micropolisj.presentation.client.setting.EffectSwitch#all")
  void keepsASwitchedOnEffectAfterARestart(EffectSwitch effect) {
    settings.setOptions(GameOptions.defaults().withEffects(Set.of(effect)));
    settings.store();

    assertThat(new UserSettings(store).getOptions().effectsOn()).containsExactly(effect);
  }

  @Test
  void keepsSeveralEffects() {
    settings.setOptions(GameOptions.defaults().withEffects(Set.of(MapEffect.SMOG, MapEffect.GLOW)));
    settings.store();

    assertThat(new UserSettings(store).getOptions().effectsOn())
        .containsExactlyInAnyOrder(MapEffect.SMOG, MapEffect.GLOW);
  }

  @Test
  void forgetsAnEffectSwitchedOffAgain() {
    settings.setOptions(GameOptions.defaults().withEffects(Set.of(MapEffect.SMOG)));
    settings.store();
    settings.setOptions(GameOptions.defaults().withEffects(Set.of()));
    settings.store();

    assertThat(new UserSettings(store).getOptions().effectsOn()).isEmpty();
  }

  @Test
  void storesEachEffectUnderItsOwnKey() {
    settings.setOptions(GameOptions.defaults().withEffects(Set.of(MapEffect.NIGHT_LOOK)));
    settings.store();

    assertThat(store.getBoolean("effect_night_look", false)).isTrue();
  }

  @Test
  void switchesAnEffectOnInTheSettingsForm() {
    SettingsModel model = new SettingsModel(GameOptions.defaults().withEffects(Set.of()));
    model.setEffect(MapEffect.TILT_SHIFT, /* on= */ true);

    assertThat(model.getOptions().effectsOn()).containsExactly(MapEffect.TILT_SHIFT);
  }

  @Test
  void switchesAnEffectOffInTheSettingsForm() {
    SettingsModel model =
        new SettingsModel(GameOptions.defaults().withEffects(Set.of(MapEffect.TILT_SHIFT)));
    model.setEffect(MapEffect.TILT_SHIFT, /* on= */ false);

    assertThat(model.getOptions().effectsOn()).isEmpty();
  }
}
