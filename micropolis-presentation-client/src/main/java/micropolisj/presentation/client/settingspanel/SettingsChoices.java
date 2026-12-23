package micropolisj.presentation.client.settingspanel;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.UiScale;
import micropolisj.foundation.setting.ZoomLevels;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.BatterySaver;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.MusicStyle;
import micropolisj.presentation.client.setting.WheelMode;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** The values the settings form offers for each option and their texts. */
public final class SettingsChoices {
  /** Language tags; the empty one follows the system. */
  public static final List<String> LANGUAGES =
      List.of("", "en", "de", "es", "fr", "pt-BR", "sv", "ja", "zh-CN", "hi", "bn");

  public static final List<Integer> DIFFICULTIES =
      IntStream.rangeClosed(GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL).boxed().toList();

  public static final List<Integer> ZOOM_LEVELS = Arrays.stream(ZoomLevels.all()).boxed().toList();

  public static final List<Integer> UI_SCALES = UiScale.choices();
  public static final List<InterfaceTheme> THEMES = List.of(InterfaceTheme.values());
  public static final List<WheelMode> WHEEL_MODES = List.of(WheelMode.values());
  public static final List<BatterySaver> BATTERY_SAVERS = List.of(BatterySaver.values());

  public static final List<EffectQuality> EFFECT_QUALITIES = List.of(EffectQuality.values());

  public static final List<GameMode> GAME_MODES = List.of(GameMode.values());

  /** In the order of {@link #GAME_MODES}, whose names they share. */
  public static final List<MusicStyle> MUSIC_STYLES = List.of(MusicStyle.values());

  private SettingsChoices() {}

  /** A language by its own name, the system one by its text. */
  public static String languageName(String languageTag) {
    if (languageTag.isEmpty()) {
      return STRINGS.getString("settings.language.system");
    }
    Locale language = Locale.forLanguageTag(languageTag);
    return language.getDisplayName(language);
  }

  /** The automatic scale by its text, any other as a percentage in the given locale. */
  public static String uiScaleName(int percent, Locale locale) {
    if (percent == UiScale.AUTOMATIC) {
      return STRINGS.getString("settings.ui_scale.automatic");
    }
    return LocalizedNumbers.percent(percent / 100.0, locale);
  }

  public static String themeName(InterfaceTheme theme) {
    return STRINGS.getString("settings.theme." + theme.name());
  }

  public static String wheelName(WheelMode wheel) {
    return STRINGS.getString("settings.wheel." + wheel.name());
  }

  public static String batterySaverName(BatterySaver saver) {
    return STRINGS.getString("settings.battery_saver." + saver.name());
  }

  public static String effectQualityName(EffectQuality quality) {
    return STRINGS.getString("settings.effect_quality." + quality.name());
  }

  public static String gameModeName(GameMode mode) {
    return STRINGS.getString("menu.options.mode." + mode.name().toLowerCase(Locale.ROOT));
  }

  public static String musicStyleName(MusicStyle style) {
    return STRINGS.getString("settings.music_style." + style.name());
  }

  public static String difficultyName(int level) {
    return STRINGS.getString("menu.difficulty." + level);
  }
}
