package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** What is stored of the quality of the map effects and how it comes back. */
class StoredEffectQualityTest {
  private static final String QUALITY_KEY = "effect_quality";
  private final FakePreferenceStore store = new FakePreferenceStore();

  private GameOptions reloaded(GameOptions options) {
    StoredOptions.write(store, options);
    return StoredOptions.read(store);
  }

  @Test
  void storesTheQualityUnderItsKey() {
    StoredOptions.write(store, GameOptions.defaults().withQuality(EffectQuality.LOW));

    assertThat(store.get(QUALITY_KEY, "")).isEqualTo("LOW");
  }

  @Test
  void keepsTheQualityAfterARestart() {
    assertThat(reloaded(GameOptions.defaults().withQuality(EffectQuality.LOW)).effectQuality())
        .isEqualTo(EffectQuality.LOW);
  }

  @Test
  void keepsACustomChoiceAfterARestart() {
    GameOptions custom = GameOptions.defaults().withEffect(MapEffect.SMOG, /* on= */ false);

    assertThat(reloaded(custom)).isEqualTo(custom);
  }

  @Test
  void startsWithTheHighQualityWithoutStoredPreferences() {
    assertThat(StoredOptions.read(store).effectQuality()).isEqualTo(EffectQuality.HIGH);
  }

  @Test
  void appliesTheStoredPresetToTheSwitchesWhenTheyDisagree() {
    store.store(QUALITY_KEY, "OFF");

    assertThat(StoredOptions.read(store).effectsOn()).containsExactly(MapEffect.DAY_LIGHT);
  }

  @Test
  void keepsTheNightLookOfAStoredPreset() {
    store.store(QUALITY_KEY, "OFF");
    store.storeBoolean("effect_night_look", true);
    store.storeBoolean("effect_day_light", false);

    assertThat(StoredOptions.read(store).effectsOn()).containsExactly(MapEffect.NIGHT_LOOK);
  }

  @Test
  void readsTheSwitchesOfAStoredCustomChoiceAsTheyAre() {
    store.store(QUALITY_KEY, "CUSTOM");
    store.storeBoolean("effect_smog", false);

    assertThat(StoredOptions.read(store).effectsOn()).doesNotContain(MapEffect.SMOG);
  }
}
