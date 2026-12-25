package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class UserSettingsTest {
  private static final GameOptions CUSTOM =
      new GameOptions(
          /* sound= */ false,
          /* toolSounds= */ false,
          /* interfaceSounds= */ true,
          /* effectsVolume= */ 35,
          /* ambience= */ false,
          /* ambienceVolume= */ 45,
          /* music= */ true,
          /* musicVolume= */ 60,
          /* classicModeMusic= */ true,
          MusicStyle.CLASSIC,
          2,
          "de",
          24,
          InterpolationMode.NEAREST_NEIGHBOR,
          /* reducedMotion= */ true,
          150,
          /* autosave= */ false,
          /* checkpoint= */ false,
          /* pauseInBackground= */ false,
          BatterySaver.ALWAYS,
          InterfaceTheme.HIGH_CONTRAST,
          WheelMode.PAN,
          /* resumeLastCity= */ true,
          /* praise= */ false,
          /* explanations= */ false,
          /* hints= */ false,
          /* undo= */ true,
          /* announceScenario= */ true,
          /* pieMenu= */ false,
          /* toolPreview= */ true,
          /* updateCheck= */ true,
          /* onlineScores= */ true,
          /* cityClassProgress= */ true,
          /* miniMapVehicles= */ true,
          /* compareWithBestCity= */ true,
          GameMode.MODERN,
          /* switchedOff= */ Set.of(DisplaySwitch.MESSAGES),
          EffectQuality.CUSTOM,
          /* effectsOn= */ Set.of(MapEffect.SMOG, MapEffect.FIREWORKS));

  private final FakePreferenceStore store = new FakePreferenceStore();

  private UserSettings reloaded(UserSettings settings) {
    settings.store();
    return new UserSettings(store);
  }

  @Test
  void emptyStoreYieldsDefaultOptions() {
    assertThat(new UserSettings(store).getOptions()).isEqualTo(GameOptions.defaults());
  }

  @Test
  void optionsSurviveRestart() {
    UserSettings settings = new UserSettings(store);

    settings.setOptions(CUSTOM);

    assertThat(reloaded(settings).getOptions()).isEqualTo(CUSTOM);
  }

  @Test
  void anUnknownThemeInTheStoreYieldsTheLightTheme() {
    store.store("theme", "PINK");

    assertThat(new UserSettings(store).getOptions().theme()).isEqualTo(InterfaceTheme.LIGHT);
  }

  @Test
  void windowBoundsSurviveRestart() {
    UserSettings settings = new UserSettings(store);

    settings.setWindowBounds(new WindowBounds(10, 20, 800, 600, /* maximized= */ false));

    assertThat(reloaded(settings).getWindowBounds())
        .isEqualTo(new WindowBounds(10, 20, 800, 600, /* maximized= */ false));
  }

  @Test
  void keepsSoundDisabledByAnEarlierVersion() {
    store.storeBoolean("enable_sounds", false);

    assertThat(new UserSettings(store).getOptions().sound()).isFalse();
  }

  @Test
  void keepsToolNamesSilentByDefault() {
    assertThat(new UserSettings(store).getOptions().toolSounds()).isFalse();
  }

  @Test
  void snapsStoredZoomToASupportedSize() {
    store.storeInt("zoom", 1000);

    assertThat(new UserSettings(store).getOptions().zoom()).isEqualTo(96);
  }

  @Test
  void clampsStoredDifficulty() {
    store.storeInt("difficulty", 9);

    assertThat(new UserSettings(store).getOptions().difficulty()).isEqualTo(2);
  }

  @Test
  void fallsBackToDefaultForAnUnknownInterpolationMode() {
    store.store("interpolation_mode", "BOGUS");

    assertThat(new UserSettings(store).getOptions().interpolation())
        .isEqualTo(InterpolationMode.BILINEAR);
  }
}
