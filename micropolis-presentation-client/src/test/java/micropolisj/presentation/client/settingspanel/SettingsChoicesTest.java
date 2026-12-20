package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.client.setting.BatterySaver;
import micropolisj.presentation.client.setting.WheelMode;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;

class SettingsChoicesTest {
  @Test
  void listsTheSystemLanguageFirst() {
    assertThat(SettingsChoices.LANGUAGES).first().isEqualTo("");
  }

  @Test
  void namesTheSystemLanguageByItsText() {
    assertThat(SettingsChoices.languageName(""))
        .isEqualTo(GuiStrings.STRINGS.getString("settings.language.system"));
  }

  @Test
  void namesALanguageInItself() {
    assertThat(SettingsChoices.languageName("de")).isEqualTo("Deutsch");
  }

  @Test
  void namesTheAutomaticScaleByItsText() {
    assertThat(SettingsChoices.uiScaleName(0, Locale.GERMAN))
        .isEqualTo(GuiStrings.STRINGS.getString("settings.ui_scale.automatic"));
  }

  @Test
  void namesAScaleAsPercentInTheLocale() {
    assertThat(SettingsChoices.uiScaleName(150, Locale.GERMAN)).isEqualTo("150 %");
  }

  @Test
  void namesThemesAndWheelModesByTheirTexts() {
    assertThat(SettingsChoices.themeName(InterfaceTheme.DARK))
        .isEqualTo(GuiStrings.STRINGS.getString("settings.theme.DARK"));
  }

  @Test
  void namesWheelModes() {
    assertThat(SettingsChoices.wheelName(WheelMode.PAN))
        .isEqualTo(GuiStrings.STRINGS.getString("settings.wheel.PAN"));
  }

  @Test
  void namesTheChoicesOfTheBatterySaver() {
    assertThat(SettingsChoices.batterySaverName(BatterySaver.ON_BATTERY))
        .isEqualTo(GuiStrings.STRINGS.getString("settings.battery_saver.ON_BATTERY"));
  }

  @Test
  void namesDifficulties() {
    assertThat(SettingsChoices.difficultyName(1))
        .isEqualTo(GuiStrings.STRINGS.getString("menu.difficulty.1"));
  }

  @Test
  void offersTheDifficultyLevels() {
    assertThat(SettingsChoices.DIFFICULTIES).isNotEmpty().isSorted();
  }
}
