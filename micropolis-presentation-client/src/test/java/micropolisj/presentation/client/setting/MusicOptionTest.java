package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The options of the music and how they are stored. */
class MusicOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void playsMusicByDefault() {
    assertThat(GameOptions.defaults().music()).isTrue();
  }

  @Test
  void playsItAtAVolumeOf60ByDefault() {
    assertThat(GameOptions.defaults().musicVolume()).isEqualTo(60);
  }

  @Test
  void startsItForPlayersWithSettingsOfAnEarlierVersion() {
    store.storeBoolean("sound", false);

    assertThat(StoredOptions.read(store))
        .extracting(GameOptions::music, GameOptions::musicVolume)
        .containsExactly(true, 60);
  }

  @Test
  void keepsBothChoicesOverARestart() {
    StoredOptions.write(store, GameOptions.defaults().withMusic(false).withMusicVolume(35));

    assertThat(StoredOptions.read(store))
        .extracting(GameOptions::music, GameOptions::musicVolume)
        .containsExactly(false, 35);
  }

  @ParameterizedTest
  @CsvSource({"-5, 0", "250, 100"})
  void clampsAStoredVolumeOutsideTheRange(int stored, int read) {
    store.storeInt("music_volume", stored);

    assertThat(StoredOptions.read(store).musicVolume()).isEqualTo(read);
  }

  @Test
  void switchesTheMusicOffFromTheMenuAndStoresThat() {
    UserSettings settings = new UserSettings(store);
    SettingsActions actions =
        new SettingsActions(settings, new RecordingSettingsSurface(2, 32), () -> {});

    actions.toggle(AudioChannel.MUSIC);

    assertThat(new UserSettings(store).getOptions().music()).isFalse();
  }
}
