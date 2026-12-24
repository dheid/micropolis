package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The option that forecasts buildings before they are built. */
class ToolPreviewOptionTest {
  private final FakePreferenceStore store = new FakePreferenceStore();
  private final UserSettings settings = new UserSettings(store);

  @Test
  void isOffByDefault() {
    assertThat(GameOptions.defaults().toolPreview()).isFalse();
  }

  @Test
  void worksInTheModernModeOnly() {
    GameOptions options = GameOptions.defaults().withToolPreview(true);

    assertThat(Arrays.stream(GameMode.values()).filter(options::isPreviewOn))
        .containsExactly(GameMode.MODERN);
  }

  @Test
  void survivesARestart() {
    settings.setOptions(settings.getOptions().withToolPreview(true));
    settings.store();

    assertThat(new UserSettings(store).getOptions().toolPreview()).isTrue();
  }

  @Test
  void isStoredWhenThePlayerSwitchesItOn() {
    settings.setOptions(settings.getOptions().withToolPreview(false));

    new SettingsActions(settings, new RecordingSettingsSurface(0, 16), () -> {})
        .change(options -> options.withToolPreview(!options.toolPreview()));

    assertThat(store.getBoolean("tool_preview", false)).isTrue();
  }
}
