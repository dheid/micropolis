package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.BatterySaver;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;

class SettingsModelSwitchesTest {
  private final SettingsModel model = new SettingsModel(GameOptions.defaults());

  @Test
  void takesTheSwitchesThatAreOffByDefault() {
    model.setReducedMotion(true);
    model.setResumeLastCity(true);
    model.setUndo(true);
    model.setCityClassProgress(true);
    model.setMiniMapVehicles(true);

    assertThat(model.getOptions())
        .isEqualTo(
            GameOptions.defaults()
                .withReducedMotion(true)
                .withResumeLastCity(true)
                .withUndo(true)
                .withCityClassProgress(true)
                .withMiniMapVehicles(true));
  }

  @Test
  void takesTheSwitchesThatAreOnByDefault() {
    model.setAutosave(false);
    model.setCheckpoint(false);
    model.setPauseInBackground(false);
    model.setPieMenu(false);
    model.setToolSounds(false);
    model.setUpdateCheck(true);
    model.setZoom(32);

    assertThat(model.getOptions())
        .isEqualTo(
            GameOptions.defaults()
                .withToolSounds(false)
                .withUpdateCheck(true)
                .withAutosave(false)
                .withCheckpoint(false)
                .withPauseInBackground(false)
                .withPieMenu(false)
                .withZoom(32));
  }

  @Test
  void takesTheBatterySaver() {
    model.setBatterySaver(BatterySaver.ALWAYS);

    assertThat(model.getOptions())
        .isEqualTo(GameOptions.defaults().withBatterySaver(BatterySaver.ALWAYS));
  }
}
