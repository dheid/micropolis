package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The volume of the sound effects and how it is stored. */
class EffectsVolumeOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void playsTheEffectsAtAVolumeOf80ByDefault() {
    assertThat(GameOptions.defaults().effectsVolume()).isEqualTo(80);
  }

  @Test
  void givesPlayersWithSettingsOfAnEarlierVersionTheDefaultAndKeepsTheirSwitch() {
    store.storeBoolean("sound", false);

    assertThat(StoredOptions.read(store))
        .extracting(GameOptions::sound, GameOptions::effectsVolume)
        .containsExactly(false, 80);
  }

  @Test
  void keepsTheVolumeOverARestart() {
    StoredOptions.write(store, GameOptions.defaults().withEffectsVolume(35));

    assertThat(StoredOptions.read(store).effectsVolume()).isEqualTo(35);
  }

  @ParameterizedTest
  @CsvSource({"-5, 0", "250, 100"})
  void clampsAStoredVolumeOutsideTheRange(int stored, int read) {
    store.storeInt("effects_volume", stored);

    assertThat(StoredOptions.read(store).effectsVolume()).isEqualTo(read);
  }
}
