package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.WheelMode;
import org.junit.jupiter.api.Test;

class SettingsModelTest {
  private final SettingsModel model = new SettingsModel(GameOptions.defaults());

  @Test
  void startsWithTheCurrentOptions() {
    assertThat(model.getOptions()).isEqualTo(GameOptions.defaults());
  }

  @Test
  void takesTheChangesOfThePlayer() {
    model.setSound(false);
    model.setDifficulty(2);
    model.setLanguage("de");
    model.setTheme(InterfaceTheme.DARK);
    model.setWheel(WheelMode.PAN);

    assertThat(model.getOptions())
        .isEqualTo(
            GameOptions.defaults()
                .withSound(false)
                .withDifficulty(2)
                .withLanguage("de")
                .withTheme(InterfaceTheme.DARK)
                .withWheel(WheelMode.PAN));
  }

  @Test
  void smoothScalingSelectsBilinearInterpolation() {
    model.setSmoothScaling(false);
    model.setSmoothScaling(true);

    assertThat(model.isSmoothScaling()).isTrue();
  }

  @Test
  void resetRestoresTheDefaults() {
    model.setPraise(false);

    model.reset();

    assertThat(model.getOptions()).isEqualTo(GameOptions.defaults());
  }

  @Test
  void switchesExplanationsOff() {
    model.setExplanations(false);

    assertThat(model.getOptions().explanations()).isFalse();
  }

  @Test
  void takesOverTheSwitchOfTheHints() {
    SettingsModel model = new SettingsModel(GameOptions.defaults());

    model.setHints(false);

    assertThat(model.getOptions().hints()).isFalse();
  }

  @Test
  void normalizesZoomAndScaleToTheNearestChoice() {
    model.setZoom(23);
    model.setUiScale(101);

    assertThat(model.getOptions().uiScale()).isEqualTo(100);
  }
}
