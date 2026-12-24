package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The ambience, its volume and how they are stored. */
class AmbienceOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void isOnForNewPlayers() {
    assertThat(StoredOptions.read(store).ambience()).isTrue();
  }

  @ParameterizedTest
  @CsvSource({"sound, false", "sound, true", "enable_sounds, false"})
  void followsTheSoundSettingOfAnEarlierVersion(String key, boolean sound) {
    store.storeBoolean(key, sound);

    assertThat(StoredOptions.read(store).ambience()).isEqualTo(sound);
  }

  @Test
  void keepsItsOwnStoredValueWhateverTheSoundIs() {
    store.storeBoolean("sound", false);
    store.storeBoolean("ambience", true);

    assertThat(StoredOptions.read(store).ambience()).isTrue();
  }

  @Test
  void keepsTheChoiceOverARestart() {
    StoredOptions.write(store, GameOptions.defaults().withAmbience(false).withAmbienceVolume(35));

    assertThat(StoredOptions.read(store))
        .extracting(GameOptions::ambience, GameOptions::ambienceVolume)
        .containsExactly(false, 35);
  }

  @ParameterizedTest
  @CsvSource({"-5, 0", "250, 100"})
  void clampsAStoredVolumeOutsideTheRange(int stored, int read) {
    store.storeInt("ambience_volume", stored);

    assertThat(StoredOptions.read(store).ambienceVolume()).isEqualTo(read);
  }
}
