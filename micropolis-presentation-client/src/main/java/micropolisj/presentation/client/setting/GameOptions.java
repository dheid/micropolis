package micropolisj.presentation.client.setting;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.With;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.foundation.setting.UiScale;
import micropolisj.foundation.setting.ZoomLevels;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;

/**
 * The options a player can edit in the settings dialog. Out-of-range values are normalized because
 * they may come from a hand-edited preferences file. An empty language follows the system.
 */
public record GameOptions(
    @With boolean sound,
    @With boolean toolSounds,
    @With boolean interfaceSounds,
    @With int effectsVolume,
    @With boolean ambience,
    @With int ambienceVolume,
    @With boolean music,
    @With int musicVolume,
    @With boolean classicModeMusic,
    @With MusicStyle musicStyle,
    @With int difficulty,
    @With String language,
    @With int zoom,
    @With InterpolationMode interpolation,
    @With boolean reducedMotion,
    @With int uiScale,
    @With boolean autosave,
    @With boolean checkpoint,
    @With boolean pauseInBackground,
    @With BatterySaver batterySaver,
    @With InterfaceTheme theme,
    @With WheelMode wheel,
    @With boolean resumeLastCity,
    @With boolean praise,
    @With boolean explanations,
    @With boolean hints,
    @With boolean undo,
    @With boolean announceScenario,
    @With boolean pieMenu,
    @With boolean toolPreview,
    @With boolean updateCheck,
    @With boolean onlineScores,
    @With boolean cityClassProgress,
    @With boolean miniMapVehicles,
    @With boolean compareWithBestCity,
    @With GameMode newCityMode,
    @With Set<DisplaySwitch> switchedOff,
    @With(AccessLevel.PRIVATE) EffectQuality effectQuality,
    @With(AccessLevel.PRIVATE) Set<EffectSwitch> effectsOn) {

  /** The loudest setting of the music; the quietest is 0. */
  public static final int MAX_MUSIC_VOLUME = 100;

  /** The loudest setting of the sound effects; the quietest is 0. */
  public static final int MAX_EFFECTS_VOLUME = 100;

  /** The loudest setting of the ambience; the quietest is 0. */
  public static final int MAX_AMBIENCE_VOLUME = 100;

  private static final int DEFAULT_EFFECTS_VOLUME = 80;
  private static final int DEFAULT_AMBIENCE_VOLUME = 80;
  private static final int DEFAULT_MUSIC_VOLUME = 60;
  private static final int DEFAULT_ZOOM = 16;

  public GameOptions {
    checkNotNull(language, "language");
    checkNotNull(musicStyle, "musicStyle");
    checkNotNull(interpolation, "interpolation");
    checkNotNull(theme, "theme");
    checkNotNull(wheel, "wheel");
    checkNotNull(newCityMode, "newCityMode");
    checkNotNull(effectQuality, "effectQuality");
    effectsVolume = Math.clamp(effectsVolume, 0, MAX_EFFECTS_VOLUME);
    ambienceVolume = Math.clamp(ambienceVolume, 0, MAX_AMBIENCE_VOLUME);
    musicVolume = Math.clamp(musicVolume, 0, MAX_MUSIC_VOLUME);
    difficulty = Math.clamp(difficulty, GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL);
    zoom = ZoomLevels.nearest(zoom);
    uiScale = UiScale.nearest(uiScale);
    switchedOff = Set.copyOf(switchedOff);
    effectsOn = Set.copyOf(withoutNightLookAtDayLight(effectsOn));
  }

  // the two lights exclude each other; old preferences may hold both, and the day light stays
  private static Set<EffectSwitch> withoutNightLookAtDayLight(Set<EffectSwitch> effects) {
    if (effects.contains(MapEffect.DAY_LIGHT) && effects.contains(MapEffect.NIGHT_LOOK)) {
      Set<EffectSwitch> consistent = new LinkedHashSet<>(effects);
      consistent.remove(MapEffect.NIGHT_LOOK);
      return consistent;
    }
    return effects;
  }

  public static GameOptions defaults() {
    return new GameOptions(
        /* sound= */ true,
        /* toolSounds= */ false,
        /* interfaceSounds= */ true,
        DEFAULT_EFFECTS_VOLUME,
        /* ambience= */ true,
        DEFAULT_AMBIENCE_VOLUME,
        /* music= */ true,
        DEFAULT_MUSIC_VOLUME,
        /* classicModeMusic= */ false,
        MusicStyle.MODERN,
        GameLevel.MIN_LEVEL,
        "",
        DEFAULT_ZOOM,
        InterpolationMode.BILINEAR,
        /* reducedMotion= */ false,
        UiScale.AUTOMATIC,
        /* autosave= */ true,
        /* checkpoint= */ true,
        /* pauseInBackground= */ true,
        BatterySaver.ON_BATTERY,
        InterfaceTheme.LIGHT,
        WheelMode.AUTOMATIC,
        /* resumeLastCity= */ false,
        /* praise= */ true,
        /* explanations= */ true,
        /* hints= */ true,
        /* undo= */ false,
        /* announceScenario= */ false,
        /* pieMenu= */ true,
        /* toolPreview= */ false,
        /* updateCheck= */ false,
        /* onlineScores= */ false,
        /* cityClassProgress= */ false,
        /* miniMapVehicles= */ true,
        /* compareWithBestCity= */ true,
        GameMode.DEFAULT,
        /* switchedOff= */ Set.of(),
        EffectQuality.HIGH,
        /* effectsOn= */ EffectPresets.onByDefault());
  }

  public GameOptions withDifficultyAndZoom(int newDifficulty, int newZoom) {
    return new GameOptions(
        sound,
        toolSounds,
        interfaceSounds,
        effectsVolume,
        ambience,
        ambienceVolume,
        music,
        musicVolume,
        classicModeMusic,
        musicStyle,
        newDifficulty,
        language,
        newZoom,
        interpolation,
        reducedMotion,
        uiScale,
        autosave,
        checkpoint,
        pauseInBackground,
        batterySaver,
        theme,
        wheel,
        resumeLastCity,
        praise,
        explanations,
        hints,
        undo,
        announceScenario,
        pieMenu,
        toolPreview,
        updateCheck,
        onlineScores,
        cityClassProgress,
        miniMapVehicles,
        compareWithBestCity,
        newCityMode,
        switchedOff,
        effectQuality,
        effectsOn);
  }

  /** Whether buildings are forecast before they are built, which only the modern mode offers. */
  public boolean isPreviewOn(GameMode mode) {
    return mode == GameMode.MODERN && toolPreview;
  }

  public boolean isOn(DisplaySwitch part) {
    return !switchedOff.contains(part);
  }

  /** These options with that switch the other way round. */
  public GameOptions flipped(DisplaySwitch part) {
    Set<DisplaySwitch> off = EnumSet.noneOf(DisplaySwitch.class);
    off.addAll(switchedOff);
    if (!off.remove(part)) {
      off.add(part);
    }
    return withSwitchedOff(off);
  }

  /**
   * These options with that effect of the map switched on or off. The day light and the night look
   * exclude each other, so switching one on switches the other off.
   */
  public GameOptions withEffect(EffectSwitch effect, boolean on) {
    Set<EffectSwitch> switched = new LinkedHashSet<>(effectsOn);
    if (on) {
      switched.add(effect);
      if (effect == MapEffect.DAY_LIGHT) {
        switched.remove(MapEffect.NIGHT_LOOK);
      } else if (effect == MapEffect.NIGHT_LOOK) {
        switched.remove(MapEffect.DAY_LIGHT);
      }
    } else {
      switched.remove(effect);
    }
    return withEffects(switched);
  }

  /** These options with exactly these effects of the map on; the quality is the one they match. */
  public GameOptions withEffects(Set<EffectSwitch> on) {
    return this.withEffectsOn(on).withEffectQuality(EffectPresets.qualityOf(on));
  }

  /**
   * These options with the quality of the effects chosen: a preset switches its effects on and the
   * others off, except the ones no preset decides on; a custom choice keeps the switches.
   */
  public GameOptions withQuality(EffectQuality quality) {
    if (quality == EffectQuality.CUSTOM) {
      return withEffectQuality(quality);
    }
    return withEffectsOn(EffectPresets.applying(quality, effectsOn)).withEffectQuality(quality);
  }

  /**
   * Whether the player wants to see the message, as praise and explanations can be switched off.
   */
  public boolean shows(MicropolisMessage message) {
    return (praise || !message.isPraise()) && (explanations || !message.isExplanation());
  }
}
