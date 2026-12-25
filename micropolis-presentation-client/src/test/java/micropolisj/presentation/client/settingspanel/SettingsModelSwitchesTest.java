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
    model.setToolSounds(true);

    assertThat(model.getOptions())
        .isEqualTo(
            GameOptions.defaults()
                .withReducedMotion(true)
                .withResumeLastCity(true)
                .withUndo(true)
                .withCityClassProgress(true)
                .withToolSounds(true));
  }

  @Test
  void takesTheSwitchesThatAreOnByDefault() {
    model.setAutosave(false);
    model.setCheckpoint(false);
    model.setPauseInBackground(false);
    model.setMiniMapVehicles(false);
    model.setCompareWithBestCity(false);
    model.setPieMenu(false);
    model.setInterfaceSounds(false);
    model.setUpdateCheck(true);
    model.setZoom(32);

    assertThat(model.getOptions())
        .isEqualTo(
            GameOptions.defaults()
                .withUpdateCheck(true)
                .withAutosave(false)
                .withCheckpoint(false)
                .withPauseInBackground(false)
                .withPieMenu(false)
                .withInterfaceSounds(false)
                .withMiniMapVehicles(false)
                .withCompareWithBestCity(false)
                .withZoom(32));
  }

  @Test
  void takesTheBatterySaver() {
    model.setBatterySaver(BatterySaver.ALWAYS);

    assertThat(model.getOptions())
        .isEqualTo(GameOptions.defaults().withBatterySaver(BatterySaver.ALWAYS));
  }
}
