package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MapEffectDefaultTest {
  private static final Set<EffectSwitch> OFF_BY_DEFAULT = Set.of(MapEffect.NIGHT_LOOK);

  @Test
  void keepsOnlyTheNightLookOffByDefault() {
    assertThat(
            EffectSwitch.all().stream()
                .filter(effect -> !EffectPresets.isOnByDefault(effect))
                .toList())
        .containsExactlyInAnyOrderElementsOf(OFF_BY_DEFAULT);
  }

  @Test
  void switchesEveryOtherEffectOnInTheDefaultOptions() {
    Set<EffectSwitch> expected = new HashSet<>(EffectSwitch.all());
    expected.removeAll(OFF_BY_DEFAULT);

    assertThat(GameOptions.defaults().effectsOn()).containsExactlyInAnyOrderElementsOf(expected);
  }

  @Test
  void readsAnEffectWithoutStoredPreferenceAsOnByDefault() {
    assertThat(new UserSettings(new FakePreferenceStore()).getOptions().effectsOn())
        .contains(MapEffect.SMOG);
  }

  @Test
  void readsTheDayLightWithoutStoredPreferenceAsOn() {
    assertThat(new UserSettings(new FakePreferenceStore()).getOptions().effectsOn())
        .contains(MapEffect.DAY_LIGHT);
  }

  @Test
  void readsTheNightLookWithoutStoredPreferenceAsOff() {
    assertThat(new UserSettings(new FakePreferenceStore()).getOptions().effectsOn())
        .doesNotContain(MapEffect.NIGHT_LOOK);
  }

  @ParameterizedTest
  @EnumSource(
      value = MapEffect.class,
      names = {"SMOG", "GLOW"})
  void keepsAnEffectStoredAsOffAfterARestart(EffectSwitch effect) {
    FakePreferenceStore store = new FakePreferenceStore();
    store.storeBoolean("effect_" + effect.getKey(), false);

    assertThat(new UserSettings(store).getOptions().effectsOn()).doesNotContain(effect);
  }
}
