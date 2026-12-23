package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The choices of the music in the classic mode and of its style, and how they are stored. */
class ClassicMusicOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();

  @Test
  void keepsTheClassicModeSilentByDefault() {
    assertThat(GameOptions.defaults().classicModeMusic()).isFalse();
  }

  @Test
  void playsTheModernStyleByDefault() {
    assertThat(GameOptions.defaults().musicStyle()).isEqualTo(MusicStyle.MODERN);
  }

  @Test
  void keepsTheClassicModeSilentForPlayersWithSettingsOfAnEarlierVersion() {
    store.storeBoolean("music", true);

    assertThat(StoredOptions.read(store).classicModeMusic()).isFalse();
  }

  @Test
  void keepsBothChoicesOverARestart() {
    StoredOptions.write(
        store,
        GameOptions.defaults().withClassicModeMusic(true).withMusicStyle(MusicStyle.CLASSIC));

    assertThat(new UserSettings(store).getOptions())
        .extracting(GameOptions::classicModeMusic, GameOptions::musicStyle)
        .containsExactly(true, MusicStyle.CLASSIC);
  }

  @Test
  void keepsTheOtherChoicesOverARestart() {
    StoredOptions.write(
        store,
        GameOptions.defaults().withClassicModeMusic(false).withMusicStyle(MusicStyle.MODERN));

    assertThat(new UserSettings(store).getOptions())
        .extracting(GameOptions::classicModeMusic, GameOptions::musicStyle)
        .containsExactly(false, MusicStyle.MODERN);
  }

  @Test
  void fallsBackToTheModernStyleForAnUnknownOne() {
    store.store("music_style", "POLKA");

    assertThat(StoredOptions.read(store).musicStyle()).isEqualTo(MusicStyle.MODERN);
  }

  @Test
  void switchesTheMusicOfTheClassicModeOnFromTheMenuAndStoresThat() {
    UserSettings settings = new UserSettings(store);
    settings.setOptions(settings.getOptions().withClassicModeMusic(false));
    SettingsActions actions =
        new SettingsActions(settings, new RecordingSettingsSurface(2, 32), () -> {});

    actions.toggle(AudioChannel.CLASSIC_MODE_MUSIC);

    assertThat(settings.getOptions().classicModeMusic()).isTrue();
  }
}
