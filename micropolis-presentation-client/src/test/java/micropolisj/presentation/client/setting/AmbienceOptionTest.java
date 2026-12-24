package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The ambience, its volume and how they are stored. */
class AmbienceOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void isOnForPlayersWithSettingsOfAnEarlierVersion() {
    store.storeBoolean("sound", false);

    assertThat(StoredOptions.read(store))
        .extracting(GameOptions::sound, GameOptions::ambience, GameOptions::ambienceVolume)
        .containsExactly(false, true, 80);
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
