package micropolisj.presentation.client.setting;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.setting.GameMode;

/** How the {@link GameOptions} are written to and read from the preferences. */
public final class StoredOptions {
  private static final String ZOOM_KEY = "zoom";
  private static final String DIFFICULTY_KEY = "difficulty";
  private static final String SOUND_KEY = "sound";
  // written by versions up to 2.x, still read so that muted players stay muted
  private static final String LEGACY_SOUND_KEY = "enable_sounds";
  private static final String TOOL_SOUNDS_KEY = "tool_sounds";
  private static final String INTERFACE_SOUNDS_KEY = "interface_sounds";
  private static final String EFFECTS_VOLUME_KEY = "effects_volume";
  private static final String AMBIENCE_KEY = "ambience";
  private static final String AMBIENCE_VOLUME_KEY = "ambience_volume";
  private static final String MUSIC_KEY = "music";
  private static final String MUSIC_VOLUME_KEY = "music_volume";
  private static final String CLASSIC_MODE_MUSIC_KEY = "classic_mode_music";
  private static final String MUSIC_STYLE_KEY = "music_style";
  private static final String LANGUAGE_KEY = "language";
  private static final String INTERPOLATION_KEY = "interpolation_mode";
  private static final String REDUCED_MOTION_KEY = "reduced_motion";
  private static final String UI_SCALE_KEY = "ui_scale";
  private static final String AUTOSAVE_KEY = "autosave";
  private static final String CHECKPOINT_KEY = "checkpoint";
  private static final String PAUSE_IN_BACKGROUND_KEY = "pause_in_background";
  private static final String BATTERY_SAVER_KEY = "battery_saver";
  private static final String THEME_KEY = "theme";
  private static final String WHEEL_KEY = "wheel";

  private static final String RESUME_KEY = "resume_last_city";

  private static final String ONLINE_SCORES_KEY = "online_scores";

  private static final String PRAISE_KEY = "praise";

  private static final String EXPLANATIONS_KEY = "explanations";
  private static final String HINTS_KEY = "hints";
  private static final String ANNOUNCE_SCENARIO_KEY = "announceScenario";

  private static final String UNDO_KEY = "undo";
  private static final String PIE_MENU_KEY = "pie_menu";
  private static final String TOOL_PREVIEW_KEY = "tool_preview";
  private static final String UPDATE_CHECK_KEY = "update_check";
  private static final String CITY_CLASS_PROGRESS_KEY = "city_class_progress";
  private static final String MINI_MAP_VEHICLES_KEY = "mini_map_vehicles";
  private static final String COMPARE_BEST_CITY_KEY = "compare_best_city";

  private static final String NEW_CITY_MODE_KEY = "new_city_mode";

  private static final String EFFECT_KEY_PREFIX = "effect_";
  private static final String EFFECT_QUALITY_KEY = "effect_quality";

  private StoredOptions() {}

  public static GameOptions read(PreferenceStore preferences) {
    GameOptions defaults = GameOptions.defaults();
    boolean sound =
        preferences.getBoolean(
            SOUND_KEY, preferences.getBoolean(LEGACY_SOUND_KEY, defaults.sound()));
    return new GameOptions(
        sound,
        preferences.getBoolean(TOOL_SOUNDS_KEY, defaults.toolSounds()),
        preferences.getBoolean(INTERFACE_SOUNDS_KEY, defaults.interfaceSounds()),
        preferences.getInt(EFFECTS_VOLUME_KEY, defaults.effectsVolume()),
        // came later than "Sound": a player who switched that off does not suddenly hear it
        preferences.getBoolean(AMBIENCE_KEY, sound && defaults.ambience()),
        preferences.getInt(AMBIENCE_VOLUME_KEY, defaults.ambienceVolume()),
        preferences.getBoolean(MUSIC_KEY, defaults.music()),
        preferences.getInt(MUSIC_VOLUME_KEY, defaults.musicVolume()),
        preferences.getBoolean(CLASSIC_MODE_MUSIC_KEY, defaults.classicModeMusic()),
        readEnum(preferences, MUSIC_STYLE_KEY, MusicStyle.class, defaults.musicStyle()),
        preferences.getInt(DIFFICULTY_KEY, defaults.difficulty()),
        preferences.get(LANGUAGE_KEY, defaults.language()),
        preferences.getInt(ZOOM_KEY, defaults.zoom()),
        readEnum(preferences, INTERPOLATION_KEY, InterpolationMode.class, defaults.interpolation()),
        preferences.getBoolean(REDUCED_MOTION_KEY, defaults.reducedMotion()),
        preferences.getInt(UI_SCALE_KEY, defaults.uiScale()),
        preferences.getBoolean(AUTOSAVE_KEY, defaults.autosave()),
        preferences.getBoolean(CHECKPOINT_KEY, defaults.checkpoint()),
        preferences.getBoolean(PAUSE_IN_BACKGROUND_KEY, defaults.pauseInBackground()),
        readEnum(preferences, BATTERY_SAVER_KEY, BatterySaver.class, defaults.batterySaver()),
        readEnum(preferences, THEME_KEY, InterfaceTheme.class, defaults.theme()),
        readEnum(preferences, WHEEL_KEY, WheelMode.class, defaults.wheel()),
        preferences.getBoolean(RESUME_KEY, defaults.resumeLastCity()),
        preferences.getBoolean(PRAISE_KEY, defaults.praise()),
        preferences.getBoolean(EXPLANATIONS_KEY, defaults.explanations()),
        // a player who has played before knows the game, so the hints stay off until switched on
        preferences.getBoolean(HINTS_KEY, RecentCityList.read(preferences).paths().isEmpty()),
        preferences.getBoolean(UNDO_KEY, defaults.undo()),
        preferences.getBoolean(ANNOUNCE_SCENARIO_KEY, defaults.announceScenario()),
        preferences.getBoolean(PIE_MENU_KEY, defaults.pieMenu()),
        preferences.getBoolean(TOOL_PREVIEW_KEY, defaults.toolPreview()),
        preferences.getBoolean(UPDATE_CHECK_KEY, defaults.updateCheck()),
        preferences.getBoolean(ONLINE_SCORES_KEY, defaults.onlineScores()),
        preferences.getBoolean(CITY_CLASS_PROGRESS_KEY, defaults.cityClassProgress()),
        preferences.getBoolean(MINI_MAP_VEHICLES_KEY, defaults.miniMapVehicles()),
        preferences.getBoolean(COMPARE_BEST_CITY_KEY, defaults.compareWithBestCity()),
        readEnum(preferences, NEW_CITY_MODE_KEY, GameMode.class, defaults.newCityMode()),
        readSwitchedOff(preferences),
        readEffectQuality(preferences),
        readEffectsOn(preferences));
  }

  private static Set<DisplaySwitch> readSwitchedOff(PreferenceStore preferences) {
    return Arrays.stream(DisplaySwitch.values())
        .filter(part -> !preferences.getBoolean(part.getKey(), true))
        .collect(Collectors.toSet());
  }

  // the stored switches, or what the stored quality makes of them: a preset wins over the switches,
  // so that an effect added later joins the preset of a player who chose it
  private static Set<EffectSwitch> readEffectsOn(PreferenceStore preferences) {
    EffectQuality quality = readEffectQuality(preferences);
    Set<EffectSwitch> switches = readEffectSwitches(preferences);
    return quality == EffectQuality.CUSTOM ? switches : EffectPresets.applying(quality, switches);
  }

  // without a stored quality (players of earlier versions), the switches say which one they are
  private static EffectQuality readEffectQuality(PreferenceStore preferences) {
    return readEnum(
        preferences,
        EFFECT_QUALITY_KEY,
        EffectQuality.class,
        EffectPresets.qualityOf(readEffectSwitches(preferences)));
  }

  private static Set<EffectSwitch> readEffectSwitches(PreferenceStore preferences) {
    return EffectSwitch.all().stream()
        .filter(effect ->
            preferences.getBoolean(effectKey(effect), EffectPresets.isOnByDefault(effect)))
        .collect(Collectors.toSet());
  }

  private static String effectKey(EffectSwitch effect) {
    return EFFECT_KEY_PREFIX + effect.getKey();
  }

  private static <E extends Enum<E>> E readEnum(
      PreferenceStore preferences, String key, Class<E> type, E fallback) {
    try {
      return Enum.valueOf(type, preferences.get(key, fallback.name()));
    } catch (IllegalArgumentException e) {
      return fallback;
    }
  }

  public static void write(PreferenceStore preferences, GameOptions options) {
    preferences.storeBoolean(SOUND_KEY, options.sound());
    preferences.storeBoolean(TOOL_SOUNDS_KEY, options.toolSounds());
    preferences.storeBoolean(INTERFACE_SOUNDS_KEY, options.interfaceSounds());
    preferences.storeInt(EFFECTS_VOLUME_KEY, options.effectsVolume());
    preferences.storeBoolean(AMBIENCE_KEY, options.ambience());
    preferences.storeInt(AMBIENCE_VOLUME_KEY, options.ambienceVolume());
    preferences.storeBoolean(MUSIC_KEY, options.music());
    preferences.storeInt(MUSIC_VOLUME_KEY, options.musicVolume());
    preferences.storeBoolean(CLASSIC_MODE_MUSIC_KEY, options.classicModeMusic());
    preferences.store(MUSIC_STYLE_KEY, options.musicStyle().name());
    preferences.storeInt(DIFFICULTY_KEY, options.difficulty());
    preferences.storeInt(ZOOM_KEY, options.zoom());
    preferences.store(INTERPOLATION_KEY, options.interpolation().name());
    preferences.storeBoolean(REDUCED_MOTION_KEY, options.reducedMotion());
    preferences.storeInt(UI_SCALE_KEY, options.uiScale());
    preferences.storeBoolean(AUTOSAVE_KEY, options.autosave());
    preferences.storeBoolean(CHECKPOINT_KEY, options.checkpoint());
    preferences.storeBoolean(PAUSE_IN_BACKGROUND_KEY, options.pauseInBackground());
    preferences.store(BATTERY_SAVER_KEY, options.batterySaver().name());
    preferences.store(THEME_KEY, options.theme().name());
    preferences.store(WHEEL_KEY, options.wheel().name());
    preferences.storeBoolean(RESUME_KEY, options.resumeLastCity());
    preferences.storeBoolean(PRAISE_KEY, options.praise());
    preferences.storeBoolean(EXPLANATIONS_KEY, options.explanations());
    preferences.storeBoolean(HINTS_KEY, options.hints());
    preferences.storeBoolean(UNDO_KEY, options.undo());
    preferences.storeBoolean(ANNOUNCE_SCENARIO_KEY, options.announceScenario());
    preferences.storeBoolean(PIE_MENU_KEY, options.pieMenu());
    preferences.storeBoolean(TOOL_PREVIEW_KEY, options.toolPreview());
    preferences.storeBoolean(UPDATE_CHECK_KEY, options.updateCheck());
    preferences.storeBoolean(ONLINE_SCORES_KEY, options.onlineScores());
    preferences.storeBoolean(CITY_CLASS_PROGRESS_KEY, options.cityClassProgress());
    preferences.storeBoolean(MINI_MAP_VEHICLES_KEY, options.miniMapVehicles());
    preferences.storeBoolean(COMPARE_BEST_CITY_KEY, options.compareWithBestCity());
    preferences.store(NEW_CITY_MODE_KEY, options.newCityMode().name());
    for (DisplaySwitch part : DisplaySwitch.values()) {
      preferences.storeBoolean(part.getKey(), options.isOn(part));
    }
    preferences.store(EFFECT_QUALITY_KEY, options.effectQuality().name());
    for (EffectSwitch effect : EffectSwitch.all()) {
      preferences.storeBoolean(effectKey(effect), options.effectsOn().contains(effect));
    }
    if (options.language().isEmpty()) {
      preferences.forget(LANGUAGE_KEY);
    } else {
      preferences.store(LANGUAGE_KEY, options.language());
    }
  }
}
