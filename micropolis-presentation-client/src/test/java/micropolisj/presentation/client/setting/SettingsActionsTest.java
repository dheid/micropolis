package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.setting.InterpolationMode;
import org.junit.jupiter.api.Test;

class SettingsActionsTest {
  private final FakePreferenceStore store = new FakePreferenceStore();
  private final UserSettings settings = new UserSettings(store);
  private final RecordingSettingsSurface surface = new RecordingSettingsSurface(2, 32);
  private final AtomicInteger changed = new AtomicInteger();
  private final SettingsActions actions =
      new SettingsActions(settings, surface, changed::incrementAndGet);

  @Test
  void toggleSoundFlipsTheStoredOption() {
    actions.toggle(AudioChannel.SOUND);

    assertThat(settings.getOptions().sound()).isFalse();
  }

  @Test
  void toggleAnnounceScenarioFlipsTheStoredOption() {
    actions.change(options -> options.withAnnounceScenario(!options.announceScenario()));

    assertThat(settings.getOptions().announceScenario()).isTrue();
  }

  @Test
  void togglePieMenuSwitchesItOffAndStoresThat() {
    actions.change(options -> options.withPieMenu(!options.pieMenu()));

    assertThat(new UserSettings(store).getOptions().pieMenu()).isFalse();
  }

  @Test
  void toggleSoundNotifiesTheListener() {
    actions.toggle(AudioChannel.SOUND);

    assertThat(changed).hasValue(1);
  }

  @Test
  void smoothScalingOffSelectsNearestNeighbor() {
    actions.setSmoothScaling(false);

    assertThat(surface.getCalls()).containsExactly("interpolation NEAREST_NEIGHBOR");
  }

  @Test
  void smoothScalingIsStored() {
    actions.setSmoothScaling(false);

    assertThat(settings.getOptions().interpolation()).isEqualTo(InterpolationMode.NEAREST_NEIGHBOR);
  }

  @Test
  void currentOptionsTakeDifficultyAndZoomFromTheSurface() {
    assertThat(actions.currentOptions())
        .extracting(GameOptions::difficulty, GameOptions::zoom)
        .containsExactly(2, 32);
  }

  @Test
  void currentThemeIsTheStoredTheme() {
    assertThat(actions.currentTheme()).isEqualTo(settings.getOptions().theme());
  }

  @Test
  void applyTellsTheSurfaceEverythingToShow() {
    actions.apply(
        GameOptions.defaults()
            .withInterpolation(InterpolationMode.NEAREST_NEIGHBOR)
            .withReducedMotion(true));

    assertThat(surface.getCalls())
        .containsExactly(
            "difficulty 0",
            "zoom 16",
            "interpolation NEAREST_NEIGHBOR",
            "motion true",
            "effects chosen");
  }

  @Test
  void applyStoresTheOptions() {
    GameOptions options = GameOptions.defaults().withSound(false);

    actions.apply(options);

    assertThat(new UserSettings(store).getOptions()).isEqualTo(options);
  }
}
