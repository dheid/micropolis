package micropolisj.presentation.client.setting;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;

/** The changes the player makes to the preferences of the game. */
@RequiredArgsConstructor
public final class SettingsActions {
  private final UserSettings settings;
  private final SettingsSurface surface;
  private final Runnable optionsChanged;

  public void toggleAnnounceScenario() {
    settings.setOptions(
        settings.getOptions().withAnnounceScenario(!settings.getOptions().announceScenario()));
    settings.store();
    optionsChanged.run();
  }

  public void togglePieMenu() {
    settings.setOptions(settings.getOptions().withPieMenu(!settings.getOptions().pieMenu()));
    settings.store();
    optionsChanged.run();
  }

  /** Switches what the player hears on that channel the other way round. */
  public void toggle(AudioChannel channel) {
    GameOptions options = settings.getOptions();
    settings.setOptions(
        switch (channel) {
          case SOUND -> options.withSound(!options.sound());
          case MUSIC -> options.withMusic(!options.music());
          case CLASSIC_MODE_MUSIC -> options.withClassicModeMusic(!options.classicModeMusic());
        });
    settings.store();
    optionsChanged.run();
  }

  public void toggle(DisplaySwitch part) {
    settings.setOptions(settings.getOptions().flipped(part));
    settings.store();
    optionsChanged.run();
  }

  public void setSmoothScaling(boolean smooth) {
    InterpolationMode mode =
        smooth ? InterpolationMode.BILINEAR : InterpolationMode.NEAREST_NEIGHBOR;
    settings.setOptions(settings.getOptions().withInterpolation(mode));
    settings.store();
    surface.showInterpolation(mode);
    optionsChanged.run();
  }

  public void chooseLight(MapLight light) {
    settings.setOptions(light.appliedTo(settings.getOptions()));
    settings.store();
    surface.showLightChosen();
    optionsChanged.run();
  }

  /** The options in effect now; a loaded city brings its own difficulty. */
  public GameOptions currentOptions() {
    return settings.getOptions().withDifficultyAndZoom(surface.difficulty(), surface.zoom());
  }

  /** The theme in effect now. */
  public InterfaceTheme currentTheme() {
    return settings.getOptions().theme();
  }

  /** Takes over what the player saved in the settings. */
  public void apply(SettingsChoice choice) {
    if (choice.showHintsAgain()) {
      settings.forgetHints();
    }
    apply(choice.options());
  }

  public void apply(GameOptions options) {
    settings.setOptions(options);
    settings.store();
    // before the listener, which formats the texts of the interface anew
    settings.applyLanguage();
    surface.showDifficulty(options.difficulty());
    surface.showZoom(options.zoom());
    surface.showInterpolation(options.interpolation());
    surface.showReducedMotion(options.reducedMotion());
    surface.showEffectsChosen();
    optionsChanged.run();
  }
}
