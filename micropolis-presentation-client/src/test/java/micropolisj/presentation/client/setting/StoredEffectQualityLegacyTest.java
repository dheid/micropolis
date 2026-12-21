package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Players of earlier versions have every switch stored but no quality. */
class StoredEffectQualityLegacyTest {
  private static final String SMOG_KEY = "effect_smog";
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void readsStoredSwitchesThatMatchNoPresetAsACustomChoiceWithoutAKey() {
    store.storeBoolean(SMOG_KEY, false);

    assertThat(StoredOptions.read(store).effectQuality()).isEqualTo(EffectQuality.CUSTOM);
  }

  @Test
  void leavesTheSwitchesOfAnExistingPlayerAloneWithoutAKey() {
    store.storeBoolean(SMOG_KEY, false);

    assertThat(StoredOptions.read(store).effectsOn()).doesNotContain(MapEffect.SMOG);
  }

  @Test
  void readsStoredSwitchesThatMatchThePresetAsThatPresetWithoutAKey() {
    StoredOptions.write(store, GameOptions.defaults().withQuality(EffectQuality.LOW));
    store.forget("effect_quality");

    assertThat(StoredOptions.read(store).effectQuality()).isEqualTo(EffectQuality.LOW);
  }

  @Test
  void followsTheSwitchesWhenTheStoredQualityIsUnknown() {
    store.store("effect_quality", "ULTRA");
    store.storeBoolean(SMOG_KEY, false);

    assertThat(StoredOptions.read(store).effectQuality()).isEqualTo(EffectQuality.CUSTOM);
  }
}
