package micropolisj.presentation.client.settingspanel;

import static com.google.common.base.Preconditions.checkNotNull;

import lombok.Getter;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.BatterySaver;
import micropolisj.presentation.client.setting.EffectQuality;
import micropolisj.presentation.client.setting.EffectSwitch;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MusicStyle;
import micropolisj.presentation.client.setting.WheelMode;

/**
 * The options the settings form shows and takes. Nothing leaves the model until the front end reads
 * {@link #getOptions()} after the player confirmed; values are normalized by {@link GameOptions}.
 */
public final class SettingsModel {
  /** The options as the player left them. */
  @Getter private GameOptions options;

  public SettingsModel(GameOptions current) {
    options = checkNotNull(current, "current");
  }

  /** Shows the defaults again; the player still has to confirm. */
  public void reset() {
    options = GameOptions.defaults();
  }

  public boolean isSmoothScaling() {
    return options.interpolation() == InterpolationMode.BILINEAR;
  }

  public void setSmoothScaling(boolean smooth) {
    options =
        options.withInterpolation(
            smooth ? InterpolationMode.BILINEAR : InterpolationMode.NEAREST_NEIGHBOR);
  }

  public void setPieMenu(boolean on) {
    options = options.withPieMenu(on);
  }

  public void setSound(boolean on) {
    options = options.withSound(on);
  }

  public void setEffectsVolume(int percent) {
    options = options.withEffectsVolume(percent);
  }

  public void setAmbience(boolean on) {
    options = options.withAmbience(on);
  }

  public void setAmbienceVolume(int percent) {
    options = options.withAmbienceVolume(percent);
  }

  public void setOnlineScores(boolean on) {
    options = options.withOnlineScores(on);
  }

  public void setMusic(boolean on) {
    options = options.withMusic(on);
  }

  public void setMusicVolume(int percent) {
    options = options.withMusicVolume(percent);
  }

  public void setClassicModeMusic(boolean on) {
    options = options.withClassicModeMusic(on);
  }

  /** Chooses the music of the modern mode. */
  public void setMusicStyle(MusicStyle style) {
    options = options.withMusicStyle(style);
  }

  public void setUpdateCheck(boolean on) {
    options = options.withUpdateCheck(on);
  }

  public void setCityClassProgress(boolean on) {
    options = options.withCityClassProgress(on);
  }

  public void setMiniMapVehicles(boolean on) {
    options = options.withMiniMapVehicles(on);
  }

  public void setCompareWithBestCity(boolean on) {
    options = options.withCompareWithBestCity(on);
  }

  public void setToolSounds(boolean on) {
    options = options.withToolSounds(on);
  }

  public void setInterfaceSounds(boolean on) {
    options = options.withInterfaceSounds(on);
  }

  public void setReducedMotion(boolean on) {
    options = options.withReducedMotion(on);
  }

  public void setAutosave(boolean on) {
    options = options.withAutosave(on);
  }

  public void setCheckpoint(boolean on) {
    options = options.withCheckpoint(on);
  }

  public void setPauseInBackground(boolean on) {
    options = options.withPauseInBackground(on);
  }

  public void setBatterySaver(BatterySaver saver) {
    options = options.withBatterySaver(saver);
  }

  public void setResumeLastCity(boolean on) {
    options = options.withResumeLastCity(on);
  }

  public void setPraise(boolean on) {
    options = options.withPraise(on);
  }

  public void setExplanations(boolean on) {
    options = options.withExplanations(on);
  }

  public void setHints(boolean on) {
    options = options.withHints(on);
  }

  public void setUndo(boolean on) {
    options = options.withUndo(on);
  }

  public void setDifficulty(int level) {
    options = options.withDifficulty(level);
  }

  public void setLanguage(String languageTag) {
    options = options.withLanguage(languageTag);
  }

  public void setZoom(int size) {
    options = options.withZoom(size);
  }

  public void setUiScale(int percent) {
    options = options.withUiScale(percent);
  }

  public void setTheme(InterfaceTheme theme) {
    options = options.withTheme(theme);
  }

  public void setNewCityMode(GameMode mode) {
    options = options.withNewCityMode(mode);
  }

  public void setWheel(WheelMode wheel) {
    options = options.withWheel(wheel);
  }

  /** Chooses how much of the effects of the map is on: a preset or the single switches. */
  public void setEffectQuality(EffectQuality quality) {
    options = options.withQuality(quality);
  }

  /** Switches an effect of the map on or off. */
  public void setEffect(EffectSwitch effect, boolean on) {
    options = options.withEffect(effect, on);
  }
}
